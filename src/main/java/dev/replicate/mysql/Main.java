package dev.replicate.mysql;

import com.github.shyiko.mysql.binlog.BinaryLogClient;
import com.github.shyiko.mysql.binlog.event.*;

import java.io.IOException;
import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {

    //these are the hardcoded values for my instance of Mysql that i am hosti
    private static final String HOST = "localhost";
    private static final int PORT = 3306;
    private static final String USER = "replicator";
    private static final String PASSWORD = "replicator";
    private static final long SERVER_ID = 1001;

//first thing we need is to declare the binary log client 
//as per the library code we need to pass the above parameters to the constructor
    public static void main(String[] args) throws IOException {
        BinaryLogClient client = new BinaryLogClient(HOST, PORT, USER, PASSWORD);
        //this is to tell apart the mysql server from the replicas and also replicas from each other-this property is set in the docker compose file 
        client.setServerId(SERVER_ID);
//now we actually need a listener to listen to the events that mysql is sending us without listeners the replica cant see the binary logs
//now i need to pass a listener to the client 


//we are getting the table number rather than the table name so we need to map the number to the name
Map<Long,TableMapEventData> tableMap = new HashMap<>();


        BinaryLogClient.EventListener eventListener = event -> {
            //this is where we will handle the events that we receive from the binary log
                                    // System.out.println("Received event: " + event);
            //now we need to check the type of event we are receiving if its a write a delete or update since 
            //mysql binary log doesnt record select statement since they dont change the structure of data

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
                System.out.println("INSERT " +table.getDatabase()+"-" +table.getTable()+" " + rowtotext(table, row));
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

                    System.out.println("UPDATE " +table.getDatabase()+"-" +table.getTable()+" " + rowtotext(table, keyRow) + " -> " + rowtotext(table, valueRow));
                }
                System.out.println("Update event detected");
            } else if(EventType.isDelete(eventType) == true){
                DeleteRowsEventData data = event.getData();  
                List<Serializable[]> rows = data.getRows();
                TableMapEventData table = tableMap.get(data.getTableId());

            for (int i = 0; i < rows.size(); i++) {
                Serializable[] row = rows.get(i);
                System.out.println("DELETE " +table.getDatabase()+"-" +table.getTable()+" " + rowtotext(table, row));}
                System.out.println("Delete event detected");
            }
                //now we can have mixed values for this data so we must use a serializable
            
        };
        client.registerEventListener(eventListener);

        client.connect();


    }


    //this method will be used to get the column also so the output will be something like name=John,age=20 and so on
    public static String rowtotext(TableMapEventData table, Serializable[] row){
        StringBuilder sb = new StringBuilder();
        List<String> columnName=table.getEventMetadata().getColumnNames();
        sb.append("{");
        for(int i = 0; i<row.length;i++){
            sb.append(columnName.get(i)).append("=").append(row[i] == null ? "NULL" : row[i]);
            sb.append(i < row.length - 1 ? ", " : "");
        }
        sb.append("}");
        return sb.toString();
    }
}

