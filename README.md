# DataBackupSystem

A Java 17 command-line demonstration for serializing and restoring data snapshots, managing numbered recovery points, exchanging CSV and JSON data, and working with GZIP-compressed files.

## Features

- Java object serialization for snapshot objects.
- Numbered backup versions and recovery point listing, restore, and deletion.
- CSV import/export for scalar map values.
- Gson-backed UTF-8 JSON import/export.
- GZIP compression and decompression.
- File utilities, text file comparison/merge, configuration loading, retention cleanup, and backup statistics.

## Requirements

- JDK 17 or later.
- Apache Maven 3.x.

## Build and run on Windows PowerShell

Run these commands from the project root:

```powershell
mvn clean compile
New-Item -ItemType Directory -Force backups | Out-Null
$gson = "$env:USERPROFILE\.m2\repository\com\google\code\gson\gson\2.11.0\gson-2.11.0.jar"
java -cp "target\classes;$gson" com.backup.Main
```

The demo writes sample files into `backups/` and creates two new numbered snapshots on every run. Use a test checkout or remove any sensitive/generated data from that directory before sharing a project copy. The repository `.gitignore` excludes runtime backup contents.

## Configuration

`config/backup.properties` provides `backup.directory`, `backup.retention.days`, and `backup.compression.enabled` values. Configuration save/load and explicit cleanup helpers are in `BackupMaintenanceUtils`. The demo displays the values but does not automatically schedule backups or run retention cleanup. Versioned backup creation currently uses the fixed relative `backups` directory.

## Documentation and demo evidence

See the [Project Documentation](docs/PROJECT_DOCUMENTATION.md) for setup, package structure, file format specifications, serialization details, recovery procedures, backup strategy, requirement mapping, and limitations. The shareable [PDF documentation](docs/PROJECT_DOCUMENTATION.pdf) includes the demonstration evidence. The [demo output](docs/screenshots/application-demo-output.png) and [Maven build output](docs/screenshots/build-success-output.png) are also available as images. The shorter [Technical Overview](docs/TECHNICAL_OVERVIEW.md) gives the component map.

## Scope

This is an educational file-based demonstration using synthetic in-memory values. It does not connect to a live database, encrypt backups, copy them off-site, or provide a hardened production recovery service.
