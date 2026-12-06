# DataBackupSystem

A Java 17 command-line project for creating, restoring, and inspecting database backup snapshots.

## Features

- Java binary serialization for backup snapshots and numbered versions.
- Recovery point listing and restore through `RecoveryPointManager`.
- CSV import/export and Gson-backed JSON import/export.
- GZIP compression, file utilities, backup configuration, retention cleanup, and storage statistics.

## Build and run

The Maven configuration declares Gson 2.11.0 and compiles the existing `src` tree:

```powershell
mvn compile
$gson = "$env:USERPROFILE\.m2\repository\com\google\code\gson\gson\2.11.0\gson-2.11.0.jar"
java -cp "target\classes;$gson" com.backup.Main
```

`Main` is a demonstration run. It writes demo files under the relative `backups` directory and creates two new numbered recovery points. It reads `config/backup.properties` and displays statistics. Retention cleanup is available through `BackupMaintenanceUtils.cleanupOldBackups(...)` and is not run automatically.

Run the application from the project directory so its relative `backups` and `config` paths resolve as expected.

## Configuration

`config/backup.properties` stores `backup.directory`, `backup.retention.days`, and `backup.compression.enabled`. `BackupMaintenanceUtils` can save/load this configuration and clean old numbered `.dat` snapshots based on a retention period.

See [docs/TECHNICAL_OVERVIEW.md](docs/TECHNICAL_OVERVIEW.md) for the component map and operational notes.