package com.example.mysqlcrawler.model;

import java.util.ArrayList;
import java.util.List;

public class TableModel {
    public String name;
    public List<ColumnModel> columns = new ArrayList<>();
    public List<String> primaryKeys = new ArrayList<>();
    public List<ForeignKeyModel> foreignKeys = new ArrayList<>();
    public List<IndexModel> indexes = new ArrayList<>();

    @Override
    public String toString() {
        return "TableModel{" +
                "name='" + name + '\'' +
                ", columns=" + columns +
                ", primaryKeys=" + primaryKeys +
                ", foreignKeys=" + foreignKeys +
                ", indexes=" + indexes +
                '}';
    }
}
