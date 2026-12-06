
package com.backup.scheduler;

import com.backup.io.BackupManager;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BackupScheduler {

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private boolean started = false;

    // Start automatic backups at a fixed interval
    public synchronized void start(
            long interval,
            TimeUnit unit,
            String description,
            Map<String, Object> data) {

        if (interval <= 0) {
            throw new IllegalArgumentException(
                    "Backup interval must be greater than zero.");
        }

        if (started) {
            throw new IllegalStateException(
                    "Backup scheduler is already running.");
        }

        if (data == null) {
            throw new IllegalArgumentException(
                    "Backup data cannot be null.");
        }

        Map<String, Object> backupData =
                new LinkedHashMap<>(data);

        scheduler.scheduleAtFixedRate(() -> {
            try {
                System.out.println(
                        "\n=== AUTOMATIC BACKUP STARTED ===");

                BackupManager.createVersionedBackup(
                        description, backupData);

                System.out.println(
                        "Automatic backup completed successfully!");

            } catch (IOException e) {
                System.err.println(
                        "Automatic backup failed: "
                                + e.getMessage());
            }

        }, interval, interval, unit);

        started = true;

        System.out.println(
                "Automatic backup scheduler started.");
    }

    // Stop automatic backups safely
    public synchronized void stop() {

        if (!scheduler.isShutdown()) {
            scheduler.shutdownNow();
            started = false;

            System.out.println(
                    "Automatic backup scheduler stopped.");
        }
    }
}
