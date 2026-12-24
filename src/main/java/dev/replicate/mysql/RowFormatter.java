package dev.replicate.mysql;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.github.shyiko.mysql.binlog.event.TableMapEventData;
import com.github.shyiko.mysql.binlog.event.TableMapEventMetadata;

public class RowFormatter{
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

    //since change event is gonna need a map to store the data in key value pairs we need to parse what the event listener is outputting 
    //we need to parse the row data to get the column names and the rows 
    //we have rows as a serializable array in event listener and tablemap has the column names 
    public static Map<String,Object> rowtomap(TableMapEventData table,Serializable[] row){
        Map<String,Object> rows = new HashMap<>();
        List<String> columns = table.getEventMetadata().getColumnNames();
        for(int i =0;i<row.length;i++){
            rows.put(columns.get(i),row[i]);
        }
        return rows;
    }

    public static List<String> primaryKeys(TableMapEventData table) {
    TableMapEventMetadata metadata = table.getEventMetadata();

    List<String> columnNames = metadata.getColumnNames();          // [id, name, email, ...]
    List<Integer> pkPositions = metadata.getSimplePrimaryKeys();   // [0]

    List<String> keys = new ArrayList<>();
    if (pkPositions == null) {
    return keys;
}
    for (int i = 0; i < pkPositions.size(); i++) {
        int position = pkPositions.get(i);        // 0
        keys.add(columnNames.get(position));      // columnNames.get(0) → "id"
    }
    return keys;
}
}