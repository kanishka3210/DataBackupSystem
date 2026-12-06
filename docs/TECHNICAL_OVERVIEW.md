# Technical Overview

## Components

- `com.backup.data.BackupData` stores a snapshot description, timestamp, identifier, and data map. It reads/writes Java serialized binary snapshots.
- `com.backup.io.BackupManager` creates, lists, and restores versioned snapshots. `com.backup.utils.RecoveryPointManager` exposes the recovery-point operations used by the application.
- `com.backup.io.CSVHandler` handles CSV conversion. `com.backup.io.JSONHandler` uses Gson for JSON serialization/parsing and preserves common JSON scalar types when decoding maps.
- `com.backup.compression.CompressionUtils` compresses and decompresses files with GZIP.
- `com.backup.utils.BackupMaintenanceUtils` reads/writes `config/backup.properties` and offers explicit retention cleanup for files named `backup_v<number>.dat`.
- `com.backup.utils.BackupStatistics` summarizes files in the configured backup directory by extension, size, and recent modification date.
- `com.backup.Main` demonstrates the integrated features using `demo_` filenames for sample artifacts. It displays recovery points, restores version 1, loads configuration, and reports statistics. It does not run retention cleanup.

## Build

`pom.xml` declares Gson 2.11.0 and targets Java 17. The project retains its existing `src` layout; Maven writes generated classes under `target/classes`.

## Data handling notes

All project paths are relative to the process working directory. Run from the project root. Recovery point versions are numbered by `VersionManager`; a normal demonstration run creates two additional numbered snapshots. The cleanup method deletes aged versioned `.dat` files only when explicitly called.