# VERDANTIA — MySQL 8 Backup & Restore Runbook

Maintained by **Thavimathi JP** (`@thavimathijp12-png`).

> **Security Rule:** Never hardcode MySQL passwords in scripts or commit `.sql` dump files containing user data to Git.

## 1. Create a Consistent Backup (`mysqldump`)
Use `--single-transaction` and `--routines` for InnoDB consistency without locking reads:

```powershell
$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe" `
  -u root -p `
  --single-transaction --routines --triggers `
  --databases verdantia_db > "verdantia_db_backup_$timestamp.sql"
```

## 2. Restore into a Test or Target Database
First verify the target database name before restoring so existing data is not overwritten unexpectedly:

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < "verdantia_db_backup_YYYYMMDD_HHMMSS.sql"
```

## 3. Post-Restore Verification
Run `database/queries/verification_queries.sql` and `database/queries/fk_integrity_audit.sql` to confirm row counts and foreign-key integrity.
