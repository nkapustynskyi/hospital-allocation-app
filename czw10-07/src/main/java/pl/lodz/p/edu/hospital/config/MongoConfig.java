package pl.lodz.p.edu.hospital.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("mongo")
public class MongoConfig {

    private static final Logger log = LoggerFactory.getLogger(MongoConfig.class);

    @Bean(destroyMethod = "close")
    public MongoClient mongoClient(@Value("${app.mongo.uri}") String uri) {
        return MongoClients.create(uri);
    }

    @Bean
    public MongoDatabase mongoDatabase(
            MongoClient client,
            @Value("${app.mongo.database}") String databaseName) {

        MongoDatabase database = client.getDatabase(databaseName);
        database.runCommand(new Document("ping", 1));

        log.info("MongoDB connection verified: {}", databaseName);
        return database;
    }
}