package dev.replicate.mysql;

import java.io.Serializable;
import java.util.List;

import com.github.shyiko.mysql.binlog.event.TableMapEventData;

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
}