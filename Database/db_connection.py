"""
Database Connection Utility for NEXUS & Naukri Jobs Database.
Manages connection pooling and connection retrieval using mysql-connector-python.
Loads credentials securely from environment variables or .env file.
"""

import os
from pathlib import Path
from typing import Optional, Dict, Any
import mysql.connector
from mysql.connector import Error as MySQLError
from dotenv import load_dotenv

# Search for .env in current directory or project root
current_dir = Path(__file__).resolve().parent
project_root = current_dir.parent

env_loaded = False
for candidate in [project_root / ".env", current_dir / ".env", Path(".env")]:
    if candidate.exists():
        load_dotenv(dotenv_path=candidate, override=True)
        env_loaded = True
        break

if not env_loaded:
    load_dotenv()


def get_db_config() -> Dict[str, Any]:
    """
    Returns database configuration dictionary parsed from environment variables.
    """
    return {
        "host": os.getenv("DB_HOST", "localhost"),
        "port": int(os.getenv("DB_PORT", "3306")),
        "user": os.getenv("DB_USER", "root"),
        "password": os.getenv("DB_PASSWORD", ""),
        "database": os.getenv("DB_NAME", "naukri_jobs"),
        "charset": "utf8mb4",
        "collation": "utf8mb4_0900_ai_ci",
        "use_unicode": True,
        "connect_timeout": 10
    }


def get_connection(database: Optional[str] = None, autocommit: bool = False) -> mysql.connector.MySQLConnection:
    """
    Establishes and returns a connection to MySQL server.
    
    :param database: Optional database name override.
    :param autocommit: Whether to enable autocommit (default False for transaction safety).
    :return: Connected MySQLConnection instance.
    """
    config = get_db_config()
    if database:
        config["database"] = database
        
    try:
        conn = mysql.connector.connect(**config)
        conn.autocommit = autocommit
        return conn
    except MySQLError as e:
        safe_info = f"host={config['host']}:{config['port']}, user={config['user']}, db={config['database']}"
        raise ConnectionError(f"Failed to connect to MySQL database ({safe_info}): {e.msg} (Error Code: {e.errno})") from e


def test_connection() -> bool:
    """
    Tests database connectivity and prints verification details.
    """
    try:
        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute("SELECT VERSION(), DATABASE(), USER()")
        version, current_db, current_user = cursor.fetchone()
        print(f"[OK] Connected successfully to MySQL!")
        print(f"     MySQL Version : {version}")
        print(f"     Active Database: {current_db}")
        print(f"     Connected User : {current_user}")
        cursor.close()
        conn.close()
        return True
    except Exception as e:
        print(f"[FAIL] Database connection test failed: {e}")
        return False


if __name__ == "__main__":
    test_connection()
