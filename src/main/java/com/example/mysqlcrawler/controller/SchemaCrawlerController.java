package com.example.mysqlcrawler.controller;

import com.example.mysqlcrawler.model.GeneratedClassModel;
import com.example.mysqlcrawler.model.TableModel;
import com.example.mysqlcrawler.service.SchemaCrawlerService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/api/schema")

public class SchemaCrawlerController {
    private final SchemaCrawlerService schemaCrawlerService;

    public SchemaCrawlerController(SchemaCrawlerService schemaCrawlerService) {
        this.schemaCrawlerService = schemaCrawlerService;
    }

    @GetMapping
    public ResponseEntity<?> getFullSchema() {
        try {
            Map<String, TableModel> schema = schemaCrawlerService.crawlSchema();
            return ResponseEntity.ok(schema);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to crawl schema", "message", ex.getMessage()));
        }
    }

    @GetMapping("/tables")
    public ResponseEntity<?> getTableNames() {
        try {
            Set<String> names = schemaCrawlerService.crawlSchema().keySet();
            return ResponseEntity.ok(names);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to list tables", "message", ex.getMessage()));
        }
    }

    @GetMapping("/tables/{tableName}")
    public ResponseEntity<?> getTable(@PathVariable String tableName) {
        try {
            var schema = schemaCrawlerService.crawlSchema();
            TableModel table = schema.get(tableName);
            if (table == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Table not found", "table", tableName));
            }
            return ResponseEntity.ok(table);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to get table", "table", tableName, "message", ex.getMessage()));
        }
    }

    @GetMapping("/models/java")
    public ResponseEntity<?> getGeneratedModels() {
        try {
            List<GeneratedClassModel> models = schemaCrawlerService.generateModelClasses();
            return ResponseEntity.ok(models);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to generate models", "message", ex.getMessage()));
        }
    }

    // write all generated .java files to disk
    @GetMapping("/models/java/write")
    public ResponseEntity<?> writeGeneratedToDisk() {
        try {
            List<String> files = schemaCrawlerService.writeAllGeneratedClassesToDisk();
            return ResponseEntity.ok(Map.of("writtenFiles", files));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", ex.getMessage()));
        }
    }

    // download one generated class by className
    @GetMapping("/models/java/download/{className}")
    public ResponseEntity<?> downloadGeneratedClass(@PathVariable String className) {
        try {
            List<GeneratedClassModel> models = schemaCrawlerService.generateModelClasses();
            GeneratedClassModel found = null;
            for (GeneratedClassModel m : models) {
                if (m.className.equals(className)) {
                    found = m;
                    break;
                }
            }
            if (found == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Class not found", "className", className));
            }
            byte[] content = found.javaSource.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + found.className + ".java\"")
                    .contentLength(content.length)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(content);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", ex.getMessage()));
        }
    }

    // add this method inside SchemaCrawlerController class
    @GetMapping("/models/java/download-all")
    public ResponseEntity<?> downloadAllGeneratedAsZip() {
        try {
            List<GeneratedClassModel> models = schemaCrawlerService.generateModelClasses();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ZipOutputStream zos = new ZipOutputStream(baos)) {
                for (GeneratedClassModel model : models) {
                    String fileName = model.className + ".java";
                    ZipEntry entry = new ZipEntry(fileName);
                    zos.putNextEntry(entry);
                    byte[] bytes = model.javaSource.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                    zos.write(bytes);
                    zos.closeEntry();
                }
                zos.finish();
            } catch (IOException e) {
                return ResponseEntity.internalServerError().body(Map.of("error", "Failed to build zip: " + e.getMessage()));
            }
            byte[] zipBytes = baos.toByteArray();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"schema-models.zip\"")
                    .contentLength(zipBytes.length)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(zipBytes);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", ex.getMessage()));
        }
    }
}
