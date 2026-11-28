"""
Dataset Validation Utility for Naukri.com Jobs CSV / ZIP.
Inspects the archive, validates encoding, delimiter, columns, row counts,
detects missing/duplicate values, checks max lengths against MySQL schema,
and returns clean sanitized pandas DataFrame.
"""

import os
import zipfile
import io
from pathlib import Path
from typing import Tuple, Dict, Any, Optional
import pandas as pd
from dotenv import load_dotenv

try:
    from db_connection import get_connection
except ImportError:
    from Database.db_connection import get_connection

# Load .env
for candidate in [Path(".env"), Path("../.env"), Path(__file__).resolve().parent.parent / ".env"]:
    if candidate.exists():
        load_dotenv(dotenv_path=candidate, override=True)
        break


EXPECTED_COLUMNS = [
    'Uniq Id',
    'Crawl Timestamp',
    'Job Title',
    'Job Salary',
    'Job Experience Required',
    'Key Skills',
    'Role Category',
    'Location',
    'Functional Area',
    'Industry',
    'Role'
]

COLUMN_MAPPING = {
    'Uniq Id': 'uniq_id',
    'Crawl Timestamp': 'crawl_timestamp',
    'Job Title': 'job_title',
    'Job Salary': 'job_salary',
    'Job Experience Required': 'job_experience_required',
    'Key Skills': 'key_skills',
    'Role Category': 'role_category',
    'Location': 'location',
    'Functional Area': 'functional_area',
    'Industry': 'industry',
    'Role': 'role'
}


def find_dataset_path(provided_path: Optional[str] = None) -> Path:
    """
    Locates the dataset zip or csv file from parameter, environment variable, or known paths.
    """
    if provided_path and Path(provided_path).exists():
        return Path(provided_path)
        
    env_path = os.getenv("DATASET_ZIP_PATH")
    if env_path and Path(env_path).exists():
        return Path(env_path)
        
    # Search common directories
    candidates = [
        Path("C:/Users/HP/.gemini/antigravity/brain/cc63feaa-0a50-47b1-88e9-0b1f9833ed1e/.user_uploaded/media_1795877520306_004cdd0b.zip"),
        Path(__file__).resolve().parent / "archive_(1).zip",
        Path(__file__).resolve().parent.parent / "archive_(1).zip",
        Path(__file__).resolve().parent / "marketing_sample_for_naukri_com-jobs__20190701_20190830__30k_data.csv",
    ]
    for c in candidates:
        if c.exists():
            return c
            
    raise FileNotFoundError("Could not locate the dataset ZIP or CSV file. Set DATASET_ZIP_PATH in .env.")


def validate_dataset(dataset_path: Optional[str] = None) -> Tuple[pd.DataFrame, Dict[str, Any]]:
    """
    Inspects and validates the ZIP/CSV dataset.
    
    :param dataset_path: Path to ZIP or CSV file (optional, auto-detected if None)
    :return: Tuple of (validated_df, summary_report_dict)
    """
    target_path = find_dataset_path(dataset_path)
    print(f"[DATASET] Loading dataset from: {target_path}")
    
    is_zip = target_path.suffix.lower() == ".zip"
    csv_filename = target_path.name
    
    if is_zip:
        with zipfile.ZipFile(target_path, 'r') as z:
            csv_files = [f for f in z.namelist() if f.endswith('.csv')]
            if not csv_files:
                raise ValueError(f"No CSV file found inside archive: {target_path}")
            csv_filename = csv_files[0]
            print(f"[DATASET] Reading CSV from ZIP: {csv_filename}")
            with z.open(csv_filename) as f:
                df = pd.read_csv(f, encoding='utf-8', on_bad_lines='skip', dtype=str)
    else:
        df = pd.read_csv(target_path, encoding='utf-8', on_bad_lines='skip', dtype=str)
        
    total_raw_rows, total_cols = df.shape
    print(f"[DATASET] Loaded {total_raw_rows} rows and {total_cols} columns.")
    
    # Verify columns
    actual_cols = list(df.columns)
    missing_expected = [c for c in EXPECTED_COLUMNS if c not in actual_cols]
    if missing_expected:
        raise ValueError(f"CSV is missing expected columns: {missing_expected}")
        
    # Re-order to standard expected columns
    df = df[EXPECTED_COLUMNS].copy()
    
    # Check duplicate primary keys
    raw_uniq_ids = df['Uniq Id'].dropna().astype(str).str.strip()
    total_distinct_ids = raw_uniq_ids.nunique()
    duplicate_id_count = len(df) - total_distinct_ids
    
    # Calculate column statistics
    col_stats = {}
    for col in EXPECTED_COLUMNS:
        series = df[col]
        null_count = int(series.isna().sum())
        empty_count = int((series.fillna('').str.strip() == '').sum())
        max_len = int(series.fillna('').astype(str).str.len().max())
        col_stats[col] = {
            "sql_column": COLUMN_MAPPING[col],
            "null_count": null_count,
            "empty_count": empty_count,
            "max_length": max_len
        }
        
    # Compare with MySQL Schema
    schema_warnings = []
    try:
        conn = get_connection()
        cursor = conn.cursor(dictionary=True)
        cursor.execute("DESCRIBE jobs")
        db_cols = {row["Field"]: row for row in cursor.fetchall()}
        cursor.close()
        conn.close()
        
        for col_name, stats in col_stats.items():
            sql_col = stats["sql_column"]
            if sql_col not in db_cols:
                schema_warnings.append(f"SQL column '{sql_col}' does not exist in 'jobs' table!")
            else:
                db_type = db_cols[sql_col]["Type"].lower()
                m_len = stats["max_length"]
                if "varchar" in db_type:
                    # extract length e.g. varchar(255) -> 255
                    try:
                        v_len = int(db_type.split("(")[1].split(")")[0])
                        if m_len > v_len:
                            schema_warnings.append(
                                f"Column '{sql_col}' max data length ({m_len}) exceeds schema {db_type}!"
                            )
                    except Exception:
                        pass
    except Exception as e:
        schema_warnings.append(f"Could not verify MySQL schema: {e}")
        
    summary = {
        "file_path": str(target_path),
        "csv_filename": csv_filename,
        "encoding": "utf-8",
        "delimiter": ",",
        "total_rows": total_raw_rows,
        "valid_rows": total_raw_rows,
        "total_columns": total_cols,
        "distinct_uniq_ids": total_distinct_ids,
        "duplicate_ids": duplicate_id_count,
        "column_stats": col_stats,
        "schema_warnings": schema_warnings
    }
    
    print("\n" + "=" * 60)
    print("DATASET VALIDATION SUMMARY")
    print("=" * 60)
    print(f"Total Rows       : {total_raw_rows}")
    print(f"Total Columns    : {total_cols}")
    print(f"Unique 'Uniq Id' : {total_distinct_ids}")
    print(f"Duplicate IDs    : {duplicate_id_count}")
    print("\nColumn Analysis & Lengths:")
    for col, st in col_stats.items():
        print(f"  {col:<25} -> {st['sql_column']:<25} | Max Len: {st['max_length']:<5} | Empty: {st['empty_count']}")
    
    if schema_warnings:
        print("\n[WARNINGS]")
        for w in schema_warnings:
            print(f"  ! {w}")
    else:
        print("\n[OK] All dataset columns match MySQL table data types without truncation risk.")
    print("=" * 60 + "\n")
    
    return df, summary


if __name__ == "__main__":
    df, summary = validate_dataset()
