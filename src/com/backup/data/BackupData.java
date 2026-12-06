
package com.backup.data;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BackupData implements Serializable {

    private static final long serialVersionUID = 1L;

    private String backupId;
    private Date backupTime;
    private Map<String, Object> data;
    private String description;

    // Constructor
    public BackupData(String description, Map<String, Object> data) {

        this.backupId = UUID.randomUUID().toString();
        this.backupTime = new Date();
        this.description = description;
        this.data = new HashMap<>(data);
    }

    // Save object into binary file
    public void saveToBinaryFile(String filePath) throws IOException {

        try (ObjectOutputStream oos =
                new ObjectOutputStream(new FileOutputStream(filePath))) {

            oos.writeObject(this);

            System.out.println("Backup saved successfully!");
        }
    }

    
   
    // Restore object from binary file with validation
    public static BackupData restoreFromBinaryFile(String filePath)
            throws IOException, ClassNotFoundException {

        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IOException("Backup file path cannot be empty.");
        }

        try (ObjectInputStream ois =
                new ObjectInputStream(new FileInputStream(filePath))) {

            Object restoredObject = ois.readObject();

            if (!(restoredObject instanceof BackupData)) {
                throw new IOException(
                        "Invalid backup file: unexpected object type.");
            }

            BackupData backup = (BackupData) restoredObject;

            if (backup.backupId == null
                    || backup.backupTime == null
                    || backup.data == null) {

                throw new IOException(
                        "Invalid backup file: required data is missing.");
            }

            return backup;

        } catch (java.io.EOFException e) {
            throw new IOException(
                    "Backup file is incomplete or corrupted.", e);
        } catch (java.io.InvalidClassException e) {
            throw new IOException(
                    "Backup file is incompatible with this application.", e);
        }
    }


    // Getters
    public String getBackupId() {
        return backupId;
    }

    public Date getBackupTime() {
        return new Date(backupTime.getTime());
    }

    public String getDescription() {
        return description;
    }

    public Map<String, Object> getData() {
        return new HashMap<>(data);
    }

    // Display backup information
    @Override
    public String toString() {

        return "Backup ID: " + backupId +
                "\nBackup Time: " + backupTime +
                "\nDescription: " + description +
                "\nData Items: " + data.size();
    }
}
