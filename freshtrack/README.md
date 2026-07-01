# FreshTrack – Inbound Fruit & Vegetable Receiving System

FreshTrack is a full-stack implementation of the Flipkart assessment BRD. It digitizes inbound receiving for fresh produce at regional fulfillment hubs.

## Tech Stack

### Backend
- Java 21
- Spring Boot 3.5.x
- Spring Data JPA
- Spring Security + JWT
- MySQL
- Maven
- Bean Validation
- Apache POI
- Apache Commons CSV

### Frontend
- React
- Vite
- Functional components
- Responsive dark warehouse UI

## Project Structure

```text
freshtrack/
  backend/
    pom.xml
    src/main/java/com/flipkart/freshtrack/
    src/main/resources/application.properties
    src/main/resources/schema.sql
    src/main/resources/data.sql
  frontend/
    package.json
    src/
  sample-data/
    invoice-upload-template.csv
  docker-compose.yml
  IMPLEMENTATION_PLAN.md
  README.md
```

## Implemented Requirements Checklist

- Secure login with email/username and password.
- Role-based access control:
  - `CENTRAL_ADMIN`
  - `HUB_USER`
- User-to-warehouse mapping.
- Hub data isolation by assigned warehouse.
- CSV/XLS/XLSX invoice upload.
- Required invoice fields:
  - `Invoice_ID`
  - `Vendor_Name`
  - `Target_Warehouse_ID`
  - `Item_SKU`
  - `Item_Name`
  - `Expected_Quantity`
- Target warehouse validation before upload commit.
- Warehouse entry/selection for Hub User.
- Invoice selection for receiving.
- Scanner-friendly SKU input.
- Optional camera scanner when browser supports `BarcodeDetector`.
- Scan increments `Received_Quantity` by +1.
- Real-time progress against expected quantity.
- Manual +1 and override actions.
- Audit trail for every scan/manual change.
- Reconciliation JSON API.
- Reconciliation CSV/XLSX download.
- Global exception handler.
- DTOs, validation, services, repositories, entities.

## Run Locally

### 1. Start MySQL

```bash
docker compose up -d mysql
```

MySQL will be available on:

```text
jdbc:mysql://localhost:3306/freshtrack
username: root
password: .........
```

### 2. Start Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs on:

```text
http://localhost:8080
```

### 3. Start Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on:

```text
http://localhost:5173
```

## Demo Credentials

All seeded users use password:

```text
password
```

| Role | Email | Password |
|---|---|---|
| Central Admin | admin@freshtrack.com | password |
| Hub User | hub.bangalore@freshtrack.com | password |
| Hub User | hub.delhi@freshtrack.com | password |

## Sample Invoice Upload

A sample CSV is available at:

```text
sample-data/invoice-upload-template.csv
```

Required headers:

```csv
Invoice_ID,Vendor_Name,Target_Warehouse_ID,Item_SKU,Item_Name,Expected_Quantity
```

## Core API Endpoints

### Auth

```http
POST /api/auth/login
GET  /api/auth/me
```

### Warehouses

```http
GET  /api/warehouses/my
GET  /api/admin/warehouses
POST /api/admin/warehouses
```

### Users and Mapping

```http
GET  /api/admin/users
POST /api/admin/users
POST /api/admin/users/{userId}/warehouse-mappings
```

### Invoice Upload

```http
POST /api/admin/invoices/upload
```

Multipart form field:

```text
file
```

### Hub Receiving

```http
GET  /api/hub/invoices?warehouseId=WH-BLR-001
GET  /api/hub/invoices/{invoiceId}?warehouseId=WH-BLR-001
POST /api/hub/receive/scan
POST /api/hub/receive/adjust
POST /api/hub/receive/override
```

Scan request:

```json
{
  "warehouseId": "WH-BLR-001",
  "invoiceId": "INV-BLR-1001",
  "itemSku": "BANANA-ROBUSTA-1KG"
}
```

### Reconciliation Report

```http
GET /api/admin/reports/reconciliation?fromDate=2026-06-01&toDate=2026-06-30&warehouseId=WH-BLR-001&vendorName=Green
GET /api/admin/reports/reconciliation/export?format=csv
GET /api/admin/reports/reconciliation/export?format=xlsx
```

Report columns:

```text
Invoice_ID, Vendor_Name, Warehouse_ID, Item_SKU, Item_Name, Expected_Quantity, Received_Quantity, Variance
```

Variance formula:

```text
Variance = Expected_Quantity - Received_Quantity
```

## Notes

- The BRD specifies invoice line fields but does not provide a complete SQL schema. The implementation preserves the required invoice/report fields and adds operational tables for users, warehouses, mappings, and audit.
- Multi-line invoices are supported by enforcing uniqueness on `invoice_id + item_sku + target_warehouse_id`.
- JWT secret should be changed before production deployment.
