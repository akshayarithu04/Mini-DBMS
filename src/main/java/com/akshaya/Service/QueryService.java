package com.akshaya.Service;

import java.io.*;
import java.util.*;
//select * from student
//
//select name from student
//
//select id,name from student
//
//select * from student where age=21
//
//select name,age from student where id=1
//
//select count(*) from student
public class QueryService {

    private final File currentDatabase;
    public QueryService(File currentDatabase) {
        this.currentDatabase = currentDatabase;
    }

    public void select(String query) throws IOException {
        query = query.trim();
        if (query.toLowerCase().startsWith("select count(*)")) {
            handleCount(query);
        } else if (query.toLowerCase().contains(" where ")) {
            handleWhere(query);
        } else {
            handleNormalSelect(query);
        }
    }

    private void handleCount(String query) throws IOException {
        String[] parts = query.split("\\s+");
        String tableName = parts[3];
        File dataFile = new File(currentDatabase, tableName + ".txt");
        if (!dataFile.exists()) {
            System.out.println("Table not found");
            return;
        }
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(dataFile))) {
            while (br.readLine() != null) {
                count++;
            }
        }
        System.out.println("COUNT(*)");
        System.out.println("--------");
        System.out.println(count);
    }

    private void handleNormalSelect(String query) throws IOException {
        int fromIndex = query.toLowerCase().indexOf(" from ");
        String columnPart = query.substring(6, fromIndex).trim();
        String tableName = query.substring(fromIndex + 6).trim();
        File metaFile = new File(currentDatabase, tableName + ".meta");
        File dataFile = new File(currentDatabase, tableName + ".txt");
        if (!metaFile.exists() || !dataFile.exists()) {
            System.out.println("Table not found");
            return;
        }
        Map<String, Integer> columnMap = getColumnMap(metaFile);
        List<Integer> selectedIndexes = new ArrayList<>();
        List<String> selectedColumns = new ArrayList<>();
        if (columnPart.equals("*")) {
            for (Map.Entry<String,Integer> entry : columnMap.entrySet()) {
                selectedColumns.add(entry.getKey());
                selectedIndexes.add(entry.getValue());
            }
        } else {
            String[] columns = columnPart.split(",");
            for (String column : columns) {
                column = column.trim().toLowerCase();
                if (!columnMap.containsKey(column)) {
                    System.out.println("Column " + column + " not found");
                    return;
                }
                selectedColumns.add(column);
                selectedIndexes.add(columnMap.get(column));
            }
        }
        printHeader(selectedColumns);
        try (BufferedReader br = new BufferedReader(new FileReader(dataFile))) {
            String row;
            while ((row = br.readLine()) != null) {
                String[] values = row.split(",");
                for (int index : selectedIndexes) {
                    System.out.printf("%-15s", values[index].replace("\"", "").trim());
                }
                System.out.println();
            }
        }
    }

    private void handleWhere(String query) throws IOException {
        String[] whereSplit = query.split("(?i)where");
        String selectPart = whereSplit[0].trim();
        String condition = whereSplit[1].trim();
        int fromIndex = selectPart.toLowerCase().indexOf(" from ");
        String columnPart = selectPart.substring(6, fromIndex).trim();
        String tableName = selectPart.substring(fromIndex + 6).trim();
        String[] conditionParts = condition.split("=");
        String conditionColumn = conditionParts[0].trim().toLowerCase();
        String conditionValue = conditionParts[1].trim().replace("\"", "");
        File metaFile = new File(currentDatabase, tableName + ".meta");
        File dataFile = new File(currentDatabase, tableName + ".txt");
        Map<String,Integer> columnMap = getColumnMap(metaFile);
        if (!columnMap.containsKey(conditionColumn)) {
            System.out.println("Column not found");
            return;
        }
        int whereIndex = columnMap.get(conditionColumn);
        List<Integer> selectedIndexes = new ArrayList<>();
        List<String> selectedColumns = new ArrayList<>();
        if (columnPart.equals("*")) {
            for (Map.Entry<String,Integer> entry : columnMap.entrySet()) {
                selectedColumns.add(entry.getKey());
                selectedIndexes.add(entry.getValue());
            }
        } else {
            String[] columns = columnPart.split(",");
            for (String column : columns) {
                column = column.trim().toLowerCase();
                selectedColumns.add(column);
                selectedIndexes.add(columnMap.get(column));
            }
        }
        printHeader(selectedColumns);
        try (BufferedReader br = new BufferedReader(new FileReader(dataFile))) {
            String row;
            while ((row = br.readLine()) != null) {
                String[] values = row.split(",");
                String actualValue = values[whereIndex].replace("\"", "").trim();
                if (actualValue.equals(conditionValue)) {
                    for (int index : selectedIndexes) {
                        System.out.printf("%-15s", values[index].replace("\"", "").trim());
                    }
                    System.out.println();
                }
            }
        }
    }

    private Map<String,Integer> getColumnMap(File metaFile) throws IOException {
        Map<String,Integer> map = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(metaFile))) {
            String schema = br.readLine();
            String[] columns = schema.split(",");
            for (int i = 0; i < columns.length; i++) {
                String columnName = columns[i].split(":")[0].trim().toLowerCase();
                map.put(columnName, i);
            }
        }
        return map;
    }

    private void printHeader(List<String> columns) {
        for (String column : columns) {
            System.out.printf("%-15s", column);
        }
        System.out.println();
        for (int i = 0; i < columns.size() * 15; i++) {
            System.out.print("-");
        }
        System.out.println();
    }
}