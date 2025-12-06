package com.example.mysqlcrawler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class MysqlCrawlerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MysqlCrawlerApplication.class, args);
    }
}