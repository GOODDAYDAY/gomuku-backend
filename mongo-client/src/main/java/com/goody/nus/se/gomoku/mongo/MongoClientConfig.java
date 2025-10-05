package com.goody.nus.se.gomoku.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

docker run
name redis -d --
e REDIS_PASSWORD = your_strong_password -p 6379:6379-

/**
 * MongoDB Configuration
 * Connects to MongoDB Atlas cluster with TLS support
 */
@Configuration
@EnableMongoRepositories(basePackages = "com.goody.nus.se.gomoku.mongo.repository")
@ConfigurationProperties(prefix = "spring.data.mongodb")
@Data
public class MongoClientConfig extends AbstractMongoClientConfiguration {

    private String uri;
    private String database;

    @Override
    protected String getDatabaseName() {
        return database;
    }

    @Override
    public MongoClient mongoClient() {
        ConnectionString connectionString = new ConnectionString(uri);
        MongoClientSettings mongoClientSettings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .build();
        return MongoClients.create(mongoClientSettings);
    }

    @Bean
    public MongoClient mongo() {
        return mongoClient();
    }

    @Bean
    public MongoTemplate mongoTemplate() {
        return new MongoTemplate(mongoClient(), getDatabaseName());
    }
}
redis:8.0.4redis-server --requirepass "${REDIS_PASSWORD}"
