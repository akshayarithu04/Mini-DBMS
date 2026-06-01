package com.akshaya.CommandProcessing;

import com.akshaya.Service.DataBaseService;
import com.akshaya.Service.QueryService;
import com.akshaya.Service.TableService;

import java.io.File;
import java.io.IOException;

public class CommandProcessor {
    private static final String DB_PATH = "C:\\MINI DBMS\\MyDB";
    private final DataBaseService databaseService;
    private final TableService tableService;

    public CommandProcessor() {
        databaseService = new DataBaseService(DB_PATH);
        tableService = new TableService();
    }

    public void execute(String input) {
        try {
            String[] parts = input.split("\\s+");
            if (parts.length == 0) {
                return;
            }
            // CREATE DATABASE
            if (parts[0].equalsIgnoreCase("create") && parts[1].equalsIgnoreCase("database")) {
                databaseService.createDatabase(parts[2]);
            }
            // SHOW DATABASE
            else if (parts[0].equalsIgnoreCase("show") && parts[1].equalsIgnoreCase("database")) {
                databaseService.showDatabases();
            }
            // DROP DATABASE
            else if (parts[0].equalsIgnoreCase("drop") && parts[1].equalsIgnoreCase("database")) {
                databaseService.deleteDatabase(parts[2]);
            }
            // USE DATABASE
            else if (parts[0].equalsIgnoreCase("use")) {
                File db = databaseService.getDatabase(parts[1]);
                if (db != null) {
                    tableService.useDatabase(db);
                    System.out.println("Using database: " + parts[1]);
                }
                else {
                    System.out.println("Database not found.");
                }
            }
            // CREATE TABLE
            else if (parts[0].equalsIgnoreCase("create")
                    && parts[1].equalsIgnoreCase("table")) {
                String schema = extractBetweenParentheses(input);
                String tableName = input.substring("create table".length(), input.indexOf("(")).trim();
                tableService.createTable(tableName, schema);
            }
            // SHOW TABLE
            else if (parts[0].equalsIgnoreCase("show") && parts[1].equalsIgnoreCase("table")) {
                tableService.showTables();
            }
            // DROP TABLE
            else if (parts[0].equalsIgnoreCase("drop") && parts[1].equalsIgnoreCase("table")) {
                tableService.deleteTable(parts[2]);
            }
            // INSERT INTO TABLE
            else if (parts[0].equalsIgnoreCase("insert") && parts[1].equalsIgnoreCase("into")){
                String values = extractBetweenParentheses(input);
                String tableName = input.substring("insert into".length(), input.toLowerCase().indexOf("values")).trim();
                tableService.insert(tableName, values);
            }
            //SELECT QUERY
            else if(parts[0].equalsIgnoreCase("select")){
                QueryService queryService = new QueryService(tableService.getCurrentDatabase());
                queryService.select(input);
            }
            else {
                System.out.println("Invalid Command");
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Incomplete command.");
        }
        catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        }
        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    private String extractBetweenParentheses(String input) {
        int start = input.indexOf("(");
        int end = input.lastIndexOf(")");
        if (start == -1 || end == -1) {
            throw new IllegalArgumentException("Missing parentheses.");
        }
        return input.substring(start + 1, end);
    }
}