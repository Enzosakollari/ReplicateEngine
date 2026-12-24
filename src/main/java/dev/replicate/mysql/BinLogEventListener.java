package dev.replicate.mysql;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import com.github.shyiko.mysql.binlog.event.*;
import com.github.shyiko.mysql.binlog.BinaryLogClient;
//making this class to refactor the code in the main class and make it more simple there just copy pasted the same code i had on main with minimal chages

public class BinLogEventListener implements com.github.shyiko.mysql.binlog.BinaryLogClient.EventListener{
private final Map<Long, TableMapEventData> tableMap = new HashMap<>(); 

// adding a logger to log the events 
private static final Logger log = LoggerFactory.getLogger(BinLogEventListener.class);
// according to this part of the documentation https://dev.mysql.com/doc/refman/8.4/en/replication-features-mysqldb.html the system databases are also kept record of but for these we dont want to replicate:
// 1 there might be sensitive data like password hashes or user privileges 2 mongo db or postgres do not have these tables since these are mysql specific 
private final Set<String> systemDatabases = Set.of("mysql", "performance_schema", "information_schema", "sys");
private final BinaryLogClient client;
//addimng the mongo writer 
private final MongoWriter writer;
    public BinLogEventListener(BinaryLogClient client,MongoWriter writer) {

        this.client = client;
        this.writer=writer;
    }

@Override
    public void onEvent(Event event){
        EventType eventType = event.getHeader().getEventType();

            if(eventType == EventType.TABLE_MAP){
                TableMapEventData tableData = event.getData();
                tableMap.put(tableData.getTableId(), tableData);
            }

            if(EventType.isWrite(eventType) == true){
                handleInsert(event);
            } else if(EventType.isUpdate(eventType) == true){
                handleUpdate(event);
        
            } else if(EventType.isDelete(eventType) == true){
                handleDelete(event);
            }
            else if(eventType == EventType.QUERY){
                handleQuery(event);
            }
            else if (eventType == EventType.XID){
                handleCommit(event);
            }
                //now we can have mixed values for this data so we must use a serializable
            
        
        
    }
    private void handleInsert(Event event){
        WriteRowsEventData data = event.getData();
                List<Serializable[]> rows = data.getRows();
                TableMapEventData table = tableMap.get(data.getTableId());

            for (int i = 0; i < rows.size(); i++) {
                Serializable[] row = rows.get(i);
            
ChangeEvent changeEvent = new ChangeEvent(table.getDatabase(), table.getTable(), "INSERT", null, RowFormatter.rowtomap(table, rows.get(i)), RowFormatter.primaryKeys(table));
            log.info("ChangeEvent: {}", changeEvent);
            writer.write(changeEvent); 
            
            }
        }
    private void handleUpdate(Event event){
        UpdateRowsEventData data = event.getData();
                List<Map.Entry<Serializable[],Serializable[]>> rows = data.getRows();
                                    TableMapEventData table = tableMap.get(data.getTableId());

//reason for using map here is that we are not receiving the same type as in the insert since for update u have to provide the row you want to change and the new values
                for(int i = 0;i<rows.size();i++){
                    Map.Entry<Serializable[],Serializable[]> row = rows.get(i);
                    Serializable[] keyRow = row.getKey();
                    Serializable[] valueRow = row.getValue();
ChangeEvent changeEvent = new ChangeEvent(table.getDatabase(), table.getTable(), "UPDATE", RowFormatter.rowtomap(table, keyRow), RowFormatter.rowtomap(table, valueRow), RowFormatter.primaryKeys(table));
            writer.write(changeEvent); 

log.info("ChangeEvent: {}", changeEvent);                }
            }
    private void handleDelete(Event event){
DeleteRowsEventData data = event.getData();  
                List<Serializable[]> rows = data.getRows();
                TableMapEventData table = tableMap.get(data.getTableId());

            for (int i = 0; i < rows.size(); i++) {
                Serializable[] row = rows.get(i);
            
            ChangeEvent changeEvent = new ChangeEvent(table.getDatabase(), table.getTable(), "DELETE", RowFormatter.rowtomap(table, rows.get(i)), null, RowFormatter.primaryKeys(table));
                            writer.write(changeEvent); 

            log.info("ChangeEvent: {}", changeEvent);
            }  
            }
    private void handleQuery(Event event){
        QueryEventData data =event.getData();
                //check to see if we are encountering a system dataabase that we declared above
                if(systemDatabases.contains(data.getDatabase())){
                    return;
                }
                if (data.getSql().equalsIgnoreCase("BEGIN")){
                    log.debug("Transaction BEGIN detected");
                }else{
                    
                       log.info("DDL {} : {}", data.getDatabase(), data.getSql());
                }
    }

    //here what i am trying to do is get a binlog position when the reader stops it needs to go back to where it left off
    private void handleCommit(Event event) {

        log.debug("Transaction COMMIT detected");
        String name = client.getBinlogFilename();
        //get the event header 
        EventHeaderV4 header = event.getHeader();
        long position = header.getNextPosition();
        Path filepath = Path.of("position.txt");

        String text = name+":"+ position;
try{
            Files.writeString(filepath, text);
}catch(IOException e){
            log.error("Error writing position file", e);
        }
        log.debug("Binlog position: {}:{}", name, position);
    }

}

//needing to refactor since it can get a little too messy with the if statements

