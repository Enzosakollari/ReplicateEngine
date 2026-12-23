package dev.replicate.mysql;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;


public class MongoWriter {
    private static final Logger log = LoggerFactory.getLogger(MongoWriter.class);
    private final MongoClient client;
    private final MongoDatabase database;

    public MongoWriter(String uri,String databasename){
        this.client = MongoClients.create(uri);
        this.database = client.getDatabase(databasename);
    }    
//for the mongo writer we need to pass the chnge event that i initialized in the earlier commit since that contains the info

    public void write(ChangeEvent event){
MongoCollection<Document> collection = database.getCollection(event.getTable());

if (event.getOperation().equals("INSERT")) {
Document doc = new Document(event.getAfter());
doc.put("_id", doc.get("id"));
collection.insertOne(doc);
        log.info("Inserted to {}",event.getTable());
        log.info("Values inserted : {}",event.getAfter());
    
}
else if(event.getOperation().equals("UPDATE")){
Document doc = new Document(event.getAfter());
doc.put("_id", doc.get("id"));
Object oldId = event.getBefore().get("id");
collection.replaceOne(Filters.eq("_id", oldId), doc, new ReplaceOptions().upsert(true));
log.info("Updated {} in {}", oldId, event.getTable());    
}
else if(event.getOperation().equals("DELETE")){
    Object id = event.getBefore().get("id");
    collection.deleteOne(Filters.eq("_id",id));
    log.info("DELETED {} from {}",id,event.getTable());
}
    }
    

}
