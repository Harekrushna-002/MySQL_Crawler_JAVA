package com.example.mysqlcrawler.model;

public class IndexModel {
    public String indexName;
    public boolean nonUnique;
    public String columnName;

    @Override
    public String toString() {
        return "IndexModel{" +
                "indexName='" + indexName + '\'' +
                ", nonUnique=" + nonUnique +
                ", columnName='" + columnName + '\'' +
                '}';
    }
}
