package com.example.mysqlcrawler.model;

public class ForeignKeyModel {
    public String name;
    public String pkTableName;
    public String pkColumnName;
    public String fkTableName;
    public String fkColumnName;

    @Override
    public String toString() {
        return "ForeignKeyModel{" +
                "name='" + name + '\'' +
                ", pkTableName='" + pkTableName + '\'' +
                ", pkColumnName='" + pkColumnName + '\'' +
                ", fkTableName='" + fkTableName + '\'' +
                ", fkColumnName='" + fkColumnName + '\'' +
                '}';
    }
}
