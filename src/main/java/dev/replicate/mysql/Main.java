package dev.replicate.mysql;

import com.github.shyiko.mysql.binlog.BinaryLogClient;

import java.io.IOException;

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
        BinaryLogClient.EventListener eventListener = event -> {
            //this is where we will handle the events that we receive from the binary log
            System.out.println("Received event: " + event);
        };
        client.registerEventListener(eventListener);

        client.connect();


    }
}
