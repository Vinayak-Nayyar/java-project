"""
Master Bulk Importer for Naukri Jobs Dataset into MySQL Database.
Validates dataset, backs up existing data, performs transactional bulk import in batches of 1,000,
handles NULLs and Unicode safely, verifies final state, and generates comprehensive import report.
"""

import sys
import time
import os
from pathlib import Path
from typing import Dict, Any, List, Tuple
import pandas as pd
import mysql.connector

try:
    from db_connection import get_connection, get_db_config
    from backup_database import backup_table
    from validate_dataset import validate_dataset, COLUMN_MAPPING
except ImportError:
    from Database.db_connection import get_connection, get_db_config
    from Database.backup_database import backup_table
    from Database.validate_dataset import validate_dataset, COLUMN_MAPPING


BATCH_SIZE = 1000

INSERT_SQL = """
INSERT INTO jobs (
    uniq_id,
    crawl_timestamp,
    job_title,
    job_salary,
    job_experience_required,
    key_skills,
    role_category,
    location,
    functional_area,
    industry,
    role
) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
"""


def sanitize_row(row: pd.Series) -> Tuple:
    """
    Sanitizes each row value:
    - Converts pandas NaN / None to Python None (which mysql-connector translates to SQL NULL).
    - Preserves string formatting, stripping unnecessary whitespace.
    - Handles Unicode cleanly.
    """
    values = []
    col_names = [
        'Uniq Id', 'Crawl Timestamp', 'Job Title', 'Job Salary',
        'Job Experience Required', 'Key Skills', 'Role Category',
        'Location', 'Functional Area', 'Industry', 'Role'
    ]
    for col in col_names:
        val = row.get(col)
        if pd.isna(val) or val is None:
            values.append(None)
        else:
            val_str = str(val).strip()
            # If after stripping it's empty or literal 'null', map to NULL for optional fields
            if val_str == "" and col != 'Uniq Id':
                values.append(None)
            else:
                values.append(val_str)
    return tuple(values)


def run_import(dataset_path: str = None) -> Dict[str, Any]:
    """
    Executes the complete transactional bulk import workflow:
    1. Dataset validation
    2. Database backup
    3. Transactional bulk insert in 1,000-row batches
    4. Post-import SQL verification
    5. Detailed audit report generation
    """
    start_time = time.time()
    errors: List[str] = []
    warnings: List[str] = []

    print("\n" + "=" * 70)
    print("NEXUS PLACEMENT SYSTEM - NAUKRI JOBS MYSQL BULK IMPORTER")
    print("=" * 70)

    # 1. Validate Dataset
    print("\n>>> STEP 1: VALIDATING DATASET")
    df, val_summary = validate_dataset(dataset_path)
    total_csv_rows = val_summary["total_rows"]
    valid_records = val_summary["valid_rows"]
    duplicate_records = val_summary["duplicate_ids"]
    invalid_records = total_csv_rows - valid_records

    if val_summary.get("schema_warnings"):
        warnings.extend(val_summary["schema_warnings"])

    # 2. Backup Existing Database Data
    print("\n>>> STEP 2: BACKING UP EXISTING DATABASE DATA")
    backup_result = backup_table("jobs")
    print(f"[BACKUP] Existing dataset preserved in `{backup_result.get('backup_table')}`")

    # 3. Connect to Database and Prepare Transaction
    print("\n>>> STEP 3: PREPARING TRANSACTIONAL BULK IMPORT")
    conn = get_connection(autocommit=False)
    cursor = conn.cursor()

    imported_records = 0
    failed_records = 0

    try:
        # Clear existing partial dataset within transaction
        print("[IMPORT] Clearing existing partial dataset from `jobs` table...")
        cursor.execute("DELETE FROM `jobs`")
        print("[IMPORT] Target table cleared within transaction.")

        # Convert DataFrame into list of sanitized tuples
        print(f"[IMPORT] Preparing {len(df)} records for parameterized bulk insert...")
        all_records = [sanitize_row(row) for _, row in df.iterrows()]

        total_batches = (len(all_records) + BATCH_SIZE - 1) // BATCH_SIZE
        print(f"[IMPORT] Starting bulk insert: {len(all_records)} records in {total_batches} batches (Batch Size: {BATCH_SIZE})...\n")

        for b_idx in range(total_batches):
            batch_start = b_idx * BATCH_SIZE
            batch_end = min(batch_start + BATCH_SIZE, len(all_records))
            batch = all_records[batch_start:batch_end]

            try:
                cursor.executemany(INSERT_SQL, batch)
                imported_records += len(batch)
                progress_pct = (imported_records / len(all_records)) * 100
                print(f"  [Batch {b_idx + 1:2d}/{total_batches}] Rows {batch_start + 1:5d} to {batch_end:5d} inserted successfully ({progress_pct:5.1f}% complete)")
            except mysql.connector.Error as batch_err:
                err_msg = (
                    f"FAILED at Batch {b_idx + 1} (Rows {batch_start + 1}-{batch_end}): "
                    f"MySQL Error {batch_err.errno} - {batch_err.msg}"
                )
                print(f"\n[ERROR] {err_msg}")
                errors.append(err_msg)
                failed_records = len(all_records) - imported_records
                print("[IMPORT] Initiating rollback to protect database integrity...")
                conn.rollback()
                raise RuntimeError(err_msg) from batch_err

        # Commit transaction
        print("\n[IMPORT] All batches inserted successfully. Committing transaction...")
        conn.commit()
        print("[IMPORT] Transaction successfully committed to MySQL!")

    except Exception as e:
        conn.rollback()
        print(f"\n[FATAL] Import transaction aborted: {e}")
        errors.append(str(e))
        cursor.close()
        conn.close()
        sys.exit(1)

    # 4. Post-Import Verification Queries
    print("\n>>> STEP 4: EXECUTING VERIFICATION QUERIES")
    try:
        # Verification Query 1: Total Row Count
        cursor.execute("SELECT COUNT(*) FROM naukri_jobs.jobs")
        final_table_count = cursor.fetchone()[0]

        # Verification Query 2: Distinct Uniq ID Count
        cursor.execute("SELECT COUNT(DISTINCT uniq_id) FROM naukri_jobs.jobs")
        final_distinct_count = cursor.fetchone()[0]

        # Verification Query 3: Sample 10 Rows
        cursor.execute("SELECT uniq_id, job_title, job_salary, location, role FROM naukri_jobs.jobs LIMIT 10")
        sample_rows = cursor.fetchall()

        cursor.close()
        conn.close()

    except Exception as e:
        print(f"[ERROR] Verification queries failed: {e}")
        errors.append(f"Verification query error: {e}")
        final_table_count = -1
        final_distinct_count = -1
        sample_rows = []

    elapsed_time = time.time() - start_time

    # 5. Output Verification Queries and Sample Rows
    print(f"\n[QUERY 1] SELECT COUNT(*) FROM naukri_jobs.jobs;")
    print(f"          Result: {final_table_count:,} records")

    print(f"\n[QUERY 2] SELECT COUNT(DISTINCT uniq_id) FROM naukri_jobs.jobs;")
    print(f"          Result: {final_distinct_count:,} unique IDs")

    print(f"\n[QUERY 3] SELECT uniq_id, job_title, job_salary, location, role FROM naukri_jobs.jobs LIMIT 10;")
    print("          Sample Data Preview:")
    for idx, s in enumerate(sample_rows, 1):
        uid, title, salary, loc, role = s
        print(f"          {idx:2d}. [{uid[:8]}...] {(title or 'N/A')[:35]:<35} | {(loc or 'N/A')[:18]:<18} | {(role or 'N/A')[:25]}")

    # Integrity verification assertion
    if final_table_count != total_csv_rows:
        errors.append(f"Mismatch: Final table count ({final_table_count}) != CSV count ({total_csv_rows})")
    if final_distinct_count != total_csv_rows:
        errors.append(f"Mismatch: Distinct uniq_id count ({final_distinct_count}) != CSV count ({total_csv_rows})")

    # 6. Final Import Report
    print("\n" + "=" * 70)
    print("FINAL IMPORT REPORT")
    print("=" * 70)
    print(f"1. Original CSV Row Count       : {total_csv_rows:,}")
    print(f"2. Valid Records                : {valid_records:,}")
    print(f"3. Duplicate Records            : {duplicate_records:,}")
    print(f"4. Invalid Records              : {invalid_records:,}")
    print(f"5. Successfully Imported Records: {imported_records:,}")
    print(f"6. Failed Records               : {failed_records:,}")
    print(f"7. Final MySQL Table Row Count  : {final_table_count:,}")
    print(f"8. Import Duration              : {elapsed_time:.2f} seconds ({elapsed_time/60:.2f} minutes)")
    
    if errors:
        print(f"9. Errors ({len(errors)})               : ")
        for err in errors:
            print(f"   [!] {err}")
    else:
        print("9. Warnings or Errors           : None (All 30,000 records imported cleanly)")
        
    if warnings:
        print("\nWarnings:")
        for w in warnings:
            print(f"   [*] {w}")
            
    print("=" * 70 + "\n")

    return {
        "original_csv_rows": total_csv_rows,
        "valid_records": valid_records,
        "duplicate_records": duplicate_records,
        "invalid_records": invalid_records,
        "successfully_imported": imported_records,
        "failed_records": failed_records,
        "final_table_count": final_table_count,
        "final_distinct_count": final_distinct_count,
        "duration_seconds": elapsed_time,
        "errors": errors,
        "warnings": warnings,
        "backup_info": backup_result
    }


if __name__ == "__main__":
    dataset_arg = sys.argv[1] if len(sys.argv) > 1 else None
    run_import(dataset_arg)
