package com.example.mysqlcrawler.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class DbConfigLoader {
    private final DbConfig dbConfig;

    public DbConfigLoader() {
        this.dbConfig = loadConfig();
    }

    private DbConfig loadConfig() {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("db-config.json")) {
            if (is == null) {
                throw new RuntimeException("db-config.json not found in classpath (src/main/resources)");
            }
            return mapper.readValue(is, DbConfig.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read db-config.json", e);
        }
    }

    public DbConfig getDbConfig() {
        return dbConfig;
    }
}
