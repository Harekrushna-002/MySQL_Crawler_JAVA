package com.example.mysqlcrawler.model;

public class ColumnModel {
    public String name;
    public String typeName;
    public int size;
    public boolean nullable;
    public boolean autoIncrement;
    public String defaultValue;

    @Override
    public String toString() {
        return "ColumnModel{" +
                "name='" + name + '\'' +
                ", typeName='" + typeName + '\'' +
                ", size=" + size +
                ", nullable=" + nullable +
                ", autoIncrement=" + autoIncrement +
                ", defaultValue='" + defaultValue + '\'' +
                '}';
    }
}
