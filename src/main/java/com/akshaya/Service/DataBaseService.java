package com.akshaya.Service;

import java.io.File;

public class DataBaseService {

    private final File rootFolder;

    public DataBaseService(String path) {
        this.rootFolder = new File(path);
    }

    public void createDatabase(String dbName) {
        File db = new File(rootFolder, dbName);
        if (db.exists()) {
            System.out.println("Database already exists");
            return;
        }
        db.mkdir();
        System.out.println("Database created successfully");
    }

    public void showDatabases() {
        File[] databases = rootFolder.listFiles(File::isDirectory);
        if (databases == null || databases.length == 0) {
            System.out.println("No databases found");
            return;
        }
        for (File db : databases) {
            System.out.println(db.getName());
        }
    }

    public void deleteDatabase(String dbName) {
        File db = new File(rootFolder, dbName);
        if (!db.exists()) {
            System.out.println("Database not found");
            return;
        }
        deleteRecursively(db);
        System.out.println("Database deleted");
    }

    private void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }

    public File getDatabase(String dbName) {
        File db = new File(rootFolder, dbName);
        return db.exists() ? db : null;
    }
}