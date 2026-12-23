package dev.replicate.mysql;

import com.github.shyiko.mysql.binlog.BinaryLogClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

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
        //this is to tell apart the mysql server from the replicas andh also replicas from each other-this property is set in the docker compose file
        client.setServerId(SERVER_ID);
//now we actually need a listener to listen to the events that mysql is sending us without listeners the replica cant see the binary logs
//the listener logic now lives in BinLogEventListener
//-------- adding the writer since the constructor changed
MongoWriter writer = new MongoWriter("mongodb://root:root@localhost:27017", "shop");
        client.registerEventListener(new BinLogEventListener(client,writer));

        //the reader will need to start from the last postion that i have checked in handlecommit method
        //however i have this format to store the position binlogfilename : binlogpostion so we need to read it and parse it 

        Path filepath = Path.of("position.txt");
        if (Files.exists(filepath)) {
            String positionData = Files.readString(filepath);
            String[] parts = positionData.split(":");
            if (parts.length == 2) {
                String binlogFile = parts[0];
                long binlogPosition = Long.parseLong(parts[1]);
                client.setBinlogFilename(binlogFile);
                client.setBinlogPosition(binlogPosition);
                log.info("Resuming from {}:{}", binlogFile, binlogPosition);
            }
        }
        client.connect();
    }
}
