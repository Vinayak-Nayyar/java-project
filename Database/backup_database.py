"""
Database Backup Utility for NEXUS & Naukri Jobs Database.
Creates automated SQL backup table and JSON export before any destructive or bulk import operation.
"""

import os
import json
from datetime import datetime
from pathlib import Path
from typing import Dict, Any, Optional

try:
    from db_connection import get_connection
except ImportError:
    from Database.db_connection import get_connection


def backup_table(table_name: str = "jobs") -> Dict[str, Any]:
    """
    Creates an automated backup of the specified table:
    1. A backup table inside MySQL: <table_name>_backup_<timestamp>
    2. A structured JSON dump in Database/backups/<table_name>_backup_<timestamp>.json
    
    :param table_name: Table to back up (defaults to 'jobs')
    :return: Dictionary containing backup metadata (status, row_count, backup_table, backup_file)
    """
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    backup_tbl_name = f"{table_name}_backup_{timestamp}"
    
    backups_dir = Path(__file__).resolve().parent / "backups"
    backups_dir.mkdir(parents=True, exist_ok=True)
    backup_file_path = backups_dir / f"{backup_tbl_name}.json"
    
    conn = get_connection(autocommit=False)
    cursor = conn.cursor(dictionary=True)
    
    try:
        # Check if table exists
        cursor.execute("SHOW TABLES LIKE %s", (table_name,))
        if not cursor.fetchone():
            print(f"[WARN] Table '{table_name}' does not exist. Nothing to back up.")
            return {
                "success": False,
                "message": f"Table '{table_name}' does not exist.",
                "row_count": 0
            }
            
        # Get count of existing records
        cursor.execute(f"SELECT COUNT(*) AS total FROM `{table_name}`")
        original_count = cursor.fetchone()["total"]
        print(f"[BACKUP] Existing records in '{table_name}': {original_count}")
        
        if original_count == 0:
            print(f"[INFO] Table '{table_name}' is empty. Backup table creation skipped.")
            return {
                "success": True,
                "message": "Table is empty.",
                "row_count": 0,
                "backup_table": None,
                "backup_file": None
            }
            
        # 1. Create SQL backup table
        print(f"[BACKUP] Creating MySQL backup table `{backup_tbl_name}`...")
        cursor.execute(f"DROP TABLE IF EXISTS `{backup_tbl_name}`")
        cursor.execute(f"CREATE TABLE `{backup_tbl_name}` LIKE `{table_name}`")
        cursor.execute(f"INSERT INTO `{backup_tbl_name}` SELECT * FROM `{table_name}`")
        
        # Verify backup table row count
        cursor.execute(f"SELECT COUNT(*) AS total FROM `{backup_tbl_name}`")
        backup_table_count = cursor.fetchone()["total"]
        
        if backup_table_count != original_count:
            conn.rollback()
            raise RuntimeError(f"Backup verification failed! Expected {original_count} rows but got {backup_table_count}.")
            
        # 2. Dump records to JSON file
        cursor.execute(f"SELECT * FROM `{table_name}`")
        records = cursor.fetchall()
        
        # Convert any non-serializable objects (e.g. timestamps, dates) to string
        serializable_records = []
        for row in records:
            clean_row = {}
            for k, v in row.items():
                if hasattr(v, "isoformat"):
                    clean_row[k] = v.isoformat()
                elif isinstance(v, bytes):
                    clean_row[k] = v.decode("utf-8", errors="replace")
                else:
                    clean_row[k] = v
            serializable_records.append(clean_row)
            
        with open(backup_file_path, "w", encoding="utf-8") as f:
            json.dump({
                "source_table": table_name,
                "timestamp": timestamp,
                "row_count": len(serializable_records),
                "data": serializable_records
            }, f, indent=2, ensure_ascii=False)
            
        conn.commit()
        print(f"[SUCCESS] Table '{table_name}' backed up successfully!")
        print(f"          MySQL Backup Table: `{backup_tbl_name}` ({backup_table_count} rows)")
        print(f"          File Dump         : {backup_file_path}")
        
        return {
            "success": True,
            "row_count": backup_table_count,
            "backup_table": backup_tbl_name,
            "backup_file": str(backup_file_path)
        }
        
    except Exception as e:
        conn.rollback()
        print(f"[ERROR] Backup failed: {e}")
        raise e
    finally:
        cursor.close()
        conn.close()


if __name__ == "__main__":
    result = backup_table("jobs")
    print("\nBackup Result:", json.dumps(result, indent=2))
