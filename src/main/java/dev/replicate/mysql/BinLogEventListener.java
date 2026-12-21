package dev.replicate.mysql;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.github.shyiko.mysql.binlog.event.*;
//making this class to refactor the code in the main class and make it more simple there just copy pasted the same code i had on main with minimal chages

public class BinLogEventListener implements com.github.shyiko.mysql.binlog.BinaryLogClient.EventListener{
private final Map<Long, TableMapEventData> tableMap = new HashMap<>();  
// according to this part of the documentation https://dev.mysql.com/doc/refman/8.4/en/replication-features-mysqldb.html the system databases are also kept record of but for these we dont want to replicate:
// 1 there might be sensitive data like password hashes or user privileges 2 mongo db or postgres do not have these tables since these are mysql specific 
private final Set<String> systemDatabases = Set.of("mysql", "performance_schema", "information_schema", "sys");
 @Override
    public void onEvent(Event event){
        EventType eventType = event.getHeader().getEventType();

            if(eventType == EventType.TABLE_MAP){
                TableMapEventData tableData = event.getData();
                tableMap.put(tableData.getTableId(), tableData);
            }

            if(EventType.isWrite(eventType) == true){
                WriteRowsEventData data = event.getData();
                List<Serializable[]> rows = data.getRows();
                TableMapEventData table = tableMap.get(data.getTableId());

            for (int i = 0; i < rows.size(); i++) {
                Serializable[] row = rows.get(i);
                System.out.println("INSERT " +table.getDatabase()+"-" +table.getTable()+" " + RowFormatter.rowtotext(table, row));
            }
                System.out.println("Write event detected");
            } else if(EventType.isUpdate(eventType) == true){
                UpdateRowsEventData data = event.getData();
                List<Map.Entry<Serializable[],Serializable[]>> rows = data.getRows();
                                    TableMapEventData table = tableMap.get(data.getTableId());

//reason for using map here is that we are not receiving the same type as in the insert since for update u have to provide the row you want to change and the new values
                for(int i = 0;i<rows.size();i++){
                    Map.Entry<Serializable[],Serializable[]> row = rows.get(i);
                    Serializable[] keyRow = row.getKey();
                    Serializable[] valueRow = row.getValue();

                    System.out.println("UPDATE " +table.getDatabase()+"-" +table.getTable()+" " + RowFormatter.rowtotext(table, keyRow) + " -> " + RowFormatter.rowtotext(table, valueRow));
                }
                System.out.println("Update event detected");
            } else if(EventType.isDelete(eventType) == true){
                DeleteRowsEventData data = event.getData();  
                List<Serializable[]> rows = data.getRows();
                TableMapEventData table = tableMap.get(data.getTableId());

            for (int i = 0; i < rows.size(); i++) {
                Serializable[] row = rows.get(i);
                System.out.println("DELETE " +table.getDatabase()+"-" +table.getTable()+" " + RowFormatter.rowtotext(table, row));}
                System.out.println("Delete event detected");
            }
            else if(eventType == EventType.QUERY){
                QueryEventData data =event.getData();
                //check to see if we are encountering a system dataabase that we declared above
                if(systemDatabases.contains(data.getDatabase())){
                    return;
                }
                if (data.getSql().equalsIgnoreCase("BEGIN")){
                    System.out.println("Transaction BEGIN detected");
                }else{
                    
                       System.out.println("DDL " + data.getDatabase() + " : " + data.getSql());
                }
            }
            else if (eventType == EventType.XID){
                XidEventData data = event.getData();
                System.out.println("Transaction COMMIT detected");}
                //now we can have mixed values for this data so we must use a serializable
            
        
        
    }
}