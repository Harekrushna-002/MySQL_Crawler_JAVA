package com.example.mysqlcrawler.config;

public class DbConfig {
    public String url;
    public String username;
    public String password;

    // Optional: for DatabaseMetaData filtering
    public String catalog;
    public String schemaPattern;

    @Override
    public String toString() {
        return "DbConfig{" +
                "url='" + url + '\'' +
                ", username='" + username + '\'' +
                ", catalog='" + catalog + '\'' +
                ", schemaPattern='" + schemaPattern + '\'' +
                '}';
    }
}
