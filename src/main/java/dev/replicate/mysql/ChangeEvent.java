package dev.replicate.mysql;
import java.util.Map;
import java.util.List;

public class ChangeEvent {
    private final String database;
    private final String table;
    private final String operation;
    //declaring a key value pair datastructure for the data before and after the changes
    private final Map<String,Object> before;
    private final Map<String,Object> after;
    //adding the primary key from the method i did in row formatter
    private final List<String> primaryKeys;


    public ChangeEvent(String database, String table, String operation, Map<String, Object> before, Map<String, Object> after, List<String> primaryKeys) {
        this.database = database;
        this.table = table;
        this.operation = operation;
        this.before = before;
        this.after = after;
        this.primaryKeys = primaryKeys;
    }

    public String getDatabase() {
        return database;
    }
    public String getTable() {
        return table;
    }
    public String getOperation() {
        return operation;
    }
    public Map<String, Object> getBefore() {
        return before;
    }
    public Map<String, Object> getAfter() {
        return after;
    }
    public List<String> getPrimaryKeys(){
        return primaryKeys;
    }
    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();

        sb.append("Database: ").append(database).append(", ");
        sb.append("Table: ").append(table).append(", ");
        sb.append("Operation: ").append(operation).append(", Before: ").append(before).append(", After: ").append(after);
        sb.append(", PK: ").append(primaryKeys);
        return sb.toString();
    }

}