package com.akshaya.Service;

import java.io.*;

public class TableService {

    private File currentDatabase;

    public void useDatabase(File database) {
        this.currentDatabase = database;
    }

    public File getCurrentDatabase() {
        return currentDatabase;
    }

    public void createTable(String tableName, String schema) throws IOException {
        validateDatabase();
        File data = new File(currentDatabase, tableName + ".txt");
        File meta = new File(currentDatabase, tableName + ".meta");
        if (data.exists()) {
            System.out.println("Table already exists");
            return;
        }
        data.createNewFile();
        try (FileWriter fw = new FileWriter(meta)) {
            fw.write(schema);
        }
        System.out.println("Table created");
    }

    public void insert(String tableName, String values) throws IOException {
        validateDatabase();
        File metaFile = new File(currentDatabase, tableName + ".meta");
        File dataFile = new File(currentDatabase, tableName + ".txt");
        if (!metaFile.exists()) {
            System.out.println("Table not found");
            return;
        }
        String schema;
        try (BufferedReader br = new BufferedReader(new FileReader(metaFile))) {
            schema = br.readLine();
        }
        String[] columns = schema.split(",");
        String[] inputValues = values.split(",");
        if (columns.length != inputValues.length) {
            System.out.println("Column count mismatch");
            return;
        }
        for (int i = 0; i < columns.length; i++) {
            String[] parts = columns[i].split(":");
            String columnName = parts[0].trim();
            String dataType = parts[1].trim();
            String value = inputValues[i].trim();
            if (!validateDataType(dataType, value)) {
                System.out.println("Datatype mismatch in column " + columnName);
                return;
            }
        }
        try (FileWriter fw = new FileWriter(dataFile, true)) {
            fw.write(values + "\n");
        }
        System.out.println("Row inserted successfully");
    }

    public void showTables() {
        validateDatabase();
        File[] tables = currentDatabase.listFiles(f -> f.getName().endsWith(".txt"));
        if (tables == null) return;
        for (File table : tables) {
            System.out.println(table.getName().replace(".txt", ""));
        }
    }

    public void deleteTable(String tableName) {
        validateDatabase();
        File data = new File(currentDatabase, tableName + ".txt");
        File meta = new File(currentDatabase, tableName + ".meta");
        data.delete();
        meta.delete();
        System.out.println("Table deleted");
    }

    private void validateDatabase() {
        if (currentDatabase == null) {
            throw new IllegalStateException("No database selected");
        }
    }

    private boolean validateDataType(String type, String value) {
        switch (type.toUpperCase()) {
            case "INT":
                try {
                    Integer.parseInt(value.trim());
                    return true;
                } catch (NumberFormatException e) {
                    return false;
                }
            case "STRING":
                return value.startsWith("\"") && value.endsWith("\"");
            default:
                return false;
        }
    }
}
