package com.example.mysqlcrawler.service;

import com.example.mysqlcrawler.config.DbConfig;
import com.example.mysqlcrawler.config.DbConfigLoader;
import com.example.mysqlcrawler.model.*;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.*;

@Service
public class SchemaCrawlerService {
    private final DbConfig dbConfig;

    public SchemaCrawlerService(DbConfigLoader loader) {
        this.dbConfig = loader.getDbConfig();
    }


    // Opens a JDBC connection using the JSON config.
    private Connection openConnection() throws SQLException {
        try {
            // Ensure MySQL driver is loaded
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found on classpath", e);
        }

        // Now open the connection
        return DriverManager.getConnection(
                dbConfig.url,
                dbConfig.username,
                dbConfig.password
        );
    }


    // Crawl database metadata and return all tables and their details.
    public Map<String, TableModel> crawlSchema() {
        Map<String, TableModel> tables = new LinkedHashMap<>();

        try (Connection conn = openConnection()) {
            DatabaseMetaData meta = conn.getMetaData();

            String catalog = dbConfig.catalog;
            String schemaPattern = dbConfig.schemaPattern;
            String tableNamePattern = "%";
            String[] types = {"TABLE"};

            try (ResultSet rsTables = meta.getTables(catalog, schemaPattern, tableNamePattern, types)) {
                while (rsTables.next()) {
                    String tableName = rsTables.getString("TABLE_NAME");
                    TableModel table = new TableModel();
                    table.name = tableName;
                    tables.put(tableName, table);
                }
            }

            // For each table, get columns, PKs, FKs, indexes
            for (TableModel table : tables.values()) {
                loadColumns(meta, table, catalog, schemaPattern);
                loadPrimaryKeys(meta, table, catalog, schemaPattern);
                loadForeignKeys(meta, table, catalog, schemaPattern);
                loadIndexes(meta, table, catalog, schemaPattern);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to crawl schema: " + e.getMessage(), e);
        }

        return tables;
    }

    private void loadColumns(DatabaseMetaData meta,
                             TableModel table,
                             String catalog,
                             String schemaPattern) throws SQLException {

        try (ResultSet rs = meta.getColumns(catalog, schemaPattern, table.name, "%")) {
            while (rs.next()) {
                ColumnModel col = new ColumnModel();
                col.name = rs.getString("COLUMN_NAME");
                col.typeName = rs.getString("TYPE_NAME");
                col.size = rs.getInt("COLUMN_SIZE");
                col.nullable = "YES".equalsIgnoreCase(rs.getString("IS_NULLABLE"));
                col.autoIncrement = "YES".equalsIgnoreCase(rs.getString("IS_AUTOINCREMENT"));
                col.defaultValue = rs.getString("COLUMN_DEF");
                table.columns.add(col);
            }
        }
    }

    private void loadPrimaryKeys(DatabaseMetaData meta,
                                 TableModel table,
                                 String catalog,
                                 String schemaPattern) throws SQLException {

        try (ResultSet rs = meta.getPrimaryKeys(catalog, schemaPattern, table.name)) {
            while (rs.next()) {
                String colName = rs.getString("COLUMN_NAME");
                table.primaryKeys.add(colName);
            }
        }
    }

    private void loadForeignKeys(DatabaseMetaData meta,
                                 TableModel table,
                                 String catalog,
                                 String schemaPattern) throws SQLException {

        try (ResultSet rs = meta.getImportedKeys(catalog, schemaPattern, table.name)) {
            while (rs.next()) {
                ForeignKeyModel fk = new ForeignKeyModel();
                fk.name = rs.getString("FK_NAME");
                fk.pkTableName = rs.getString("PKTABLE_NAME");
                fk.pkColumnName = rs.getString("PKCOLUMN_NAME");
                fk.fkTableName = rs.getString("FKTABLE_NAME");
                fk.fkColumnName = rs.getString("FKCOLUMN_NAME");
                table.foreignKeys.add(fk);
            }
        }
    }

    private void loadIndexes(DatabaseMetaData meta,
                             TableModel table,
                             String catalog,
                             String schemaPattern) throws SQLException {

        boolean unique = false; // false -> get all
        boolean approx = false;

        try (ResultSet rs = meta.getIndexInfo(catalog, schemaPattern, table.name, unique, approx)) {
            while (rs.next()) {
                String indexName = rs.getString("INDEX_NAME");
                if (indexName == null) continue;
                IndexModel idx = new IndexModel();
                idx.indexName = indexName;
                idx.nonUnique = rs.getBoolean("NON_UNIQUE");
                idx.columnName = rs.getString("COLUMN_NAME");
                table.indexes.add(idx);
            }
        }
    }

    /*
     * Generate Java model classes (Java source code) at runtime,
     * based on the crawled schema.
     */
    public List<GeneratedClassModel> generateModelClasses() {
        Map<String, TableModel> schema = crawlSchema();
        List<GeneratedClassModel> result = new ArrayList<>();

        for (TableModel table : schema.values()) {
            GeneratedClassModel gc = new GeneratedClassModel();
            gc.tableName = table.name;
            gc.className = toClassName(table.name);
            gc.javaSource = generateJavaSourceForTable(table, gc.className);
            result.add(gc);
        }

        return result;
    }

    /*
     * Convert snake_case or lower case table name to PascalCase class name.
     */
    private String toClassName(String tableName) {
        String[] parts = tableName.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) {
                sb.append(p.substring(1));
            }
        }
        return sb.toString();
    }

    /*
     * Map SQL type names to Java type names (simple strategy).
     */
    private String mapSqlTypeToJavaType(String sqlTypeName) {
        if (sqlTypeName == null) return "String";
        String t = sqlTypeName.toUpperCase(Locale.ROOT);

        if (t.contains("INT")) return "Integer";
        if (t.equals("BIGINT")) return "Long";
        if (t.equals("FLOAT") || t.equals("DOUBLE") || t.contains("DECIMAL")) return "Double";
        if (t.contains("CHAR") || t.contains("TEXT") || t.contains("CLOB")) return "String";
        if (t.equals("DATE")) return "java.sql.Date";
        if (t.contains("TIME")) return "java.sql.Timestamp";
        if (t.equals("BIT") || t.equals("BOOLEAN")) return "Boolean";

        // Default
        return "String";
    }

    /*
     * Generate Java source code for a single table.
     * Here we only generate fields + getters/setters for columns.
     * You could add @OneToMany or @ManyToOne manually in interview discussion.
     */
    private String generateJavaSourceForTable(TableModel table, String className) {
        String packageName = "com.example.mysqlcrawler.generated";

        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(packageName).append(";\n\n");
        sb.append("public class ").append(className).append(" {\n\n");

        // Fields
        for (ColumnModel col : table.columns) {
            String javaType = mapSqlTypeToJavaType(col.typeName);
            String fieldName = toFieldName(col.name);
            sb.append("    private ").append(javaType).append(" ").append(fieldName).append(";\n");
        }
        sb.append("\n");

        // Getters / setters
        for (ColumnModel col : table.columns) {
            String javaType = mapSqlTypeToJavaType(col.typeName);
            String fieldName = toFieldName(col.name);
            String methodSuffix = Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);

            // getter
            sb.append("    public ").append(javaType).append(" get").append(methodSuffix).append("() {\n")
                    .append("        return ").append(fieldName).append(";\n")
                    .append("    }\n\n");

            // setter
            sb.append("    public void set").append(methodSuffix)
                    .append("(").append(javaType).append(" ").append(fieldName).append(") {\n")
                    .append("        this.").append(fieldName).append(" = ").append(fieldName).append(";\n")
                    .append("    }\n\n");
        }

        sb.append("}\n");
        return sb.toString();
    }

    private String toFieldName(String columnName) {
        String[] parts = columnName.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i];
            if (p.isEmpty()) continue;
            if (i == 0) {
                sb.append(p);
            } else {
                sb.append(Character.toUpperCase(p.charAt(0)));
                if (p.length() > 1) {
                    sb.append(p.substring(1));
                }
            }
        }
        return sb.toString();
    }

    /**
     * Write all generated classes to disk under src/main/java/com/example/mysqlcrawler/generated
     * Returns the list of file paths written.
     */
    public List<String> writeAllGeneratedClassesToDisk() {
        List<GeneratedClassModel> models = generateModelClasses();
        List<String> written = new ArrayList<>();
        String baseDir = "src/main/java/com/example/mysqlcrawler/generated";
        java.io.File dir = new java.io.File(baseDir);
        if (!dir.exists()) {
            boolean ok = dir.mkdirs();
            if (!ok) {
                throw new RuntimeException("Failed to create directory: " + baseDir);
            }
        }
        for (GeneratedClassModel model : models) {
            String fileName = model.className + ".java";
            java.io.File file = new java.io.File(dir, fileName);
            try (java.io.FileWriter fw = new java.io.FileWriter(file, false)) {
                fw.write(model.javaSource);
                fw.flush();
                written.add(file.getAbsolutePath());
            } catch (java.io.IOException e) {
                throw new RuntimeException("Failed to write file " + file.getAbsolutePath(), e);
            }
        }
        return written;
    }
}