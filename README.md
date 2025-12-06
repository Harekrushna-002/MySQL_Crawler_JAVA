# Schema Crawler – Java + Spring Boot (MySQL Metadata Explorer)

A Java 22 + Spring Boot application that **automatically crawls MySQL database schema** using `DatabaseMetaData`, and generates **Java model classes** for every table.  
Includes a clean **web-based UI**, REST API endpoints, table explorer, column viewer, relationships viewer (PK/FK/Indexes), and file download features.

---

## Features

### 🔍 **1. Automatic Schema Crawling**
The application reads metadata from MySQL database:

- Tables
- Columns
- Primary Keys
- Foreign Keys
- Indexes
- Default values
- Auto-increment
- Data types

### **2. REST API Endpoints**

| Purpose | Endpoint |
|--------|----------|
| Get full schema | `/api/schema` |
| List all tables | `/api/schema/tables` |
| Get details for one table | `/api/schema/tables/{table}` |
| Generate Java classes | `/api/schema/models/java` |
| Write generated classes to project | `/api/schema/models/java/write` |
| Download a specific class | `/api/schema/models/java/download/{className}` |
| Download ZIP of all classes | `/api/schema/models/java/download-all` |

---

## **3. Web UI Dashboard**

UI allows:

- Browse all tables
- View columns in styled table format
- View PK / FK / Indexes
- Auto-fill class name
- View generated Java source
- Download class
- Download all as ZIP
- Write files to disk
- View full schema JSON

All functionality is available without typing URLs manually.