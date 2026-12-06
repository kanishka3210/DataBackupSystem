# Data Backup System - Project Documentation

## 1. Project overview and objectives

DataBackupSystem is a Java 17 command-line demonstration for creating, storing, listing, and restoring data snapshots. It shows Java object serialization, CSV and JSON interchange, GZIP compression, numbered recovery points, configuration loading, retention cleanup utilities, and basic file and storage reporting.

The project uses an in-memory `Map<String, Object>` as a compact example of application data. Its demonstration values represent a database named `StudentDB`; this project does not connect to or back up a live database.

## 2. Setup and installation

### Prerequisites

- JDK 17 or later (the Maven compiler targets Java release 17).
- Apache Maven 3.x.
- Network access on the first build so Maven can download Gson 2.11.0 and Maven plugins.

### Get the source

```text
https://github.com/kanishka3210/DataBackupSystem
```

Clone the repository and open a terminal in its root directory. The application uses paths relative to the current working directory, so run it from the project root.

### Compile and run (Windows PowerShell)

```powershell
mvn clean compile
New-Item -ItemType Directory -Force backups | Out-Null
$gson = "$env:USERPROFILE\.m2\repository\com\google\code\gson\gson\2.11.0\gson-2.11.0.jar"
java -cp "target\classes;$gson" com.backup.Main
```

The `backups` directory must exist before the demo starts because the first sample file is written before `BackupManager` creates the directory for numbered versions. A normal run writes demonstration artifacts and creates two new `backup_v<number>.dat` files. Run it only in a test checkout or a directory where generated demo files are acceptable.

### Configuration

`config/backup.properties` contains these sample settings:

| Property | Example | Meaning in this implementation |
| --- | --- | --- |
| `backup.directory` | `backups` | Directory displayed by `Main` and passed to statistics; versioned backup creation currently uses the fixed `backups` path. |
| `backup.retention.days` | `7` | Retention value displayed by `Main`; cleanup is a separate explicit utility call. |
| `backup.compression.enabled` | `true` | Stored and displayed configuration; the demo explicitly calls GZIP methods and does not automatically consult this flag. |

`BackupMaintenanceUtils.saveConfiguration` writes these properties. `loadConfiguration` reads them. `cleanupOldBackups(directory, keepDays)` deletes old numbered `.dat` files only when called directly; the demo does not schedule or run cleanup.

## 3. Code structure

```text
src/com/backup/
  Main.java                         Integrated command-line demonstration
  data/BackupData.java              Snapshot model and Java serialization
  io/BackupManager.java             Versioned snapshot create/list/restore
  io/CSVHandler.java                CSV import and export
  io/JSONHandler.java               Gson JSON import and export
  compression/CompressionUtils.java GZIP file compression/decompression
  scheduler/BackupScheduler.java    Optional fixed-interval backup scheduler
  utils/VersionManager.java         Number allocation and version listing
  utils/RecoveryPointManager.java   Recovery point create/list/restore/delete
  utils/BackupMaintenanceUtils.java Configuration and explicit retention cleanup
  utils/BackupStatistics.java       Backup file counts and size statistics
  utils/FileUtils.java              Basic directory and file operations
  utils/FileComparisonUtils.java    Text file comparison and merge
config/backup.properties            Example runtime configuration
docs/TECHNICAL_OVERVIEW.md          Short component overview
docs/PROJECT_DOCUMENTATION.md       This full project and operations guide
```

Maven compiles the existing `src` directory and writes classes to `target/classes`. `pom.xml` declares Gson 2.11.0 and Java release 17.

## 4. File format specifications

### Binary snapshot (`.dat`)

`BackupData` implements `Serializable` with `serialVersionUID = 1L`. A Java `ObjectOutputStream` writes one `BackupData` instance to the file. Its serialized fields are:

| Field | Java type | Purpose |
| --- | --- | --- |
| `backupId` | `String` | Random UUID identifying this snapshot. |
| `backupTime` | `Date` | Creation time recorded in the snapshot. |
| `data` | `Map<String, Object>` | A shallow copy of the supplied key/value data. |
| `description` | `String` | Human-readable snapshot description. |

The format is Java-specific object serialization, not a portable interchange format. Values stored in `data` must themselves be serializable for `ObjectOutputStream` to succeed. Future class changes may affect compatibility; the stable serial version identifier helps with compatible changes but does not replace schema migration. Restore checks the object type and required fields and converts end-of-file and incompatible-class failures into `IOException` messages.

### CSV (`.csv`)

CSV exports a header followed by one row per map entry:

```csv
Key,Value,Type
"users_count","1500",Integer
"database_name","StudentDB",String
```

Keys and values are quoted, and embedded quotes are doubled. The type column is the Java simple class name. Import reconstructs `Integer`, `Double`, and `Boolean`; other types are read as strings. CSV therefore preserves only the supported scalar types reliably. Nested maps, lists, null values, and embedded line breaks are not fully supported by this handler. Files use the platform default text encoding.

### JSON (`.json`)

`JSONHandler` uses Gson 2.11.0. It writes a pretty-printed top-level JSON object in UTF-8. The map keys become object properties; values can be JSON strings, numbers, booleans, nulls, nested objects, or arrays when represented by supported Java values. Import requires a top-level object and recursively decodes objects into maps and arrays into lists. Numbers are decoded as `Integer` when exact and in range, then `Long` when exact and in range, otherwise `Double`.

### GZIP (`.dat.gz`)

`CompressionUtils` wraps the bytes of an existing file in the standard GZIP stream format. In the demo it compresses a `.dat` snapshot to `.dat.gz`; decompression restores the original serialized bytes to another `.dat` file, which can then be opened by `BackupData.restoreFromBinaryFile`.

## 5. Serialization and recovery procedures

### Create and enumerate recovery points

`RecoveryPointManager.createRecoveryPoint(description, data)` delegates to `BackupManager`. The manager creates `backups` if necessary, asks `VersionManager` for the next number, and writes `backups/backup_v<number>.dat`. Version selection is based on the highest parseable existing version plus one; deleted gaps are not reused. Listing recognizes filenames matching `backup_v<number>.dat` and sorts them numerically.

### Restore a selected version

1. Run from the project root so the relative `backups` path resolves as expected.
2. List recovery points with `RecoveryPointManager.listRecoveryPoints()`.
3. Restore the selected positive version with `RecoveryPointManager.restoreRecoveryPoint(version)`.
4. Check the returned `BackupData` description, timestamp, and data map before using the restored values.

The application returns a restored object; it does not overwrite a live database or application dataset. Recovery into a real system would require a separate, reviewed import procedure.

### Delete and retention cleanup

`RecoveryPointManager.deleteRecoveryPoint(version)` deletes one numbered snapshot after checking that the version is positive and the file exists. `BackupMaintenanceUtils.cleanupOldBackups(directory, keepDays)` deletes numbered `.dat` snapshots older than the requested number of days based on filesystem modification time. These operations are destructive. They are not run by `Main`; operators should verify the target directory and preserve an independent copy before calling them.

## 6. Backup strategy

The implemented project demonstrates versioned local snapshots, multiple export formats, compression, manual recovery-point selection, file inspection, and an explicit age-based cleanup utility. It does not implement a production backup schedule by default: `BackupScheduler` is an optional class that a caller must start and stop, and the demo does not start it.

For operational use, a sensible strategy is to create backups at an application-appropriate interval, retain several tested recovery points, keep at least one copy on a separate device or service, and periodically test restores. The common 3-2-1 approach (three copies, two kinds of storage, one off-site) is a recommendation, not functionality provided by this code. The current project does not encrypt snapshots, transfer them off-site, verify checksums, coordinate with a live database, or guarantee atomic writes.

## 7. File management and reporting

- `FileUtils` creates directories, checks file existence, returns file size, deletes files, and displays basic file metadata.
- `FileComparisonUtils` compares two text files character by character and merges text files into a separate output path. It is for text content, not binary comparison.
- `BackupStatistics` reports sizes and counts for `.dat`, `.dat.gz`, `.csv`, and `.json` files in the immediate directory, along with numbered `.dat` modification counts from the last 7 and 30 days. It does not recurse into subdirectories.

## 8. Demonstration evidence

The following image is a formatted excerpt of stdout from a successful run of `com.backup.Main` in an isolated checkout on JDK 17. The UUID and timestamp are elided; the remaining values and results are from the actual run. It demonstrates binary restore, CSV and JSON round trips, GZIP restore, numbered recovery points, a version restore, configuration loading, and storage statistics. The output uses synthetic `StudentDB` values and does not contain a real database backup.

![Captured command-line demonstration output](screenshots/application-demo-output.png)

The Maven build output below confirms that all 13 source files compiled with Java release 17.

![Successful Maven build output](screenshots/build-success-output.png)

## 9. Technical requirements mapping

| Visible requirement | Project implementation |
| --- | --- |
| Serialize complex data structures to files | `BackupData` serializes metadata plus a `Map<String, Object>` with Java object serialization. Serializability of nested values is required. |
| Restore serialized data | `BackupData.restoreFromBinaryFile`; version selection through `BackupManager` and `RecoveryPointManager`. |
| Create and manage versions | `VersionManager`, `BackupManager`, and `RecoveryPointManager` use numbered `backup_v<number>.dat` files. |
| CSV import/export | `CSVHandler`; scalar values and limited type recovery are documented above. |
| JSON serialization using Gson | `JSONHandler` with Gson 2.11.0. |
| Compression | `CompressionUtils` reads/writes GZIP streams. |
| File management utilities | `FileUtils` and `FileComparisonUtils`. |
| Configuration, retention, and statistics | `BackupMaintenanceUtils` and `BackupStatistics`; cleanup is explicitly invoked, not automatic. |
| Java/Maven setup | Java 17 target and Gson dependency are declared in `pom.xml`; build/run instructions are above. |

The assignment prompt also mentions “and 5 more” without listing those additional items. This table maps the requirements visible in the supplied brief; compare against the full rubric if there are more specific criteria.

## 10. Limitations and safe-use notes

- Paths are relative to the current working directory; run from the project root.
- The sample application writes into `backups/`, including two new numbered files per run. Keep this runtime data out of source control; `.gitignore` excludes backup contents.
- Java native deserialization should only be used with trusted files. The current reader does not install an `ObjectInputFilter` allowlist.
- CSV handling is intentionally simple and does not cover all CSV edge cases or arbitrary object graphs.
- The `backup.directory` and `backup.compression.enabled` settings are stored and displayed but are not wired through every operation; the version manager uses the literal `backups` path.
- Retention cleanup deletes files permanently and should be tested against a copy before use.
- This is an educational project demonstration, not a hardened production backup service.
