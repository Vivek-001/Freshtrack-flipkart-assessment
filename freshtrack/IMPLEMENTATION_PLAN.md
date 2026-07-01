# FreshTrack Implementation Plan

## 1. Requirement Interpretation
FreshTrack is implemented as a production-style inbound receiving system for fruits and vegetables. The application covers:

- Central Admin authentication and global access.
- Hub User authentication with warehouse-level data isolation.
- User-to-warehouse mapping.
- CSV/XLS/XLSX invoice ingestion with strict required headers.
- Validation that `Target_Warehouse_ID` exists before upload commit.
- Hub receiving by selecting active `Warehouse_ID` and `Invoice_ID`.
- Hardware-scanner-friendly scan input that increments `Received_Quantity` by +1 for a scanned `Item_SKU`.
- Optional camera scanning where browser support exists.
- Real-time progress display against `Expected_Quantity`.
- Manual increment and override actions.
- Audit trail for barcode scan, manual increment, and manual override.
- Admin reconciliation report with CSV/XLSX export.

## 2. Architecture

### Backend
- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security + JWT session token
- Bean Validation
- MySQL
- Maven
- Apache POI for Excel upload/export
- Apache Commons CSV for CSV upload

Layering:

- `controller`: REST API endpoints.
- `service`: business logic, RBAC/data isolation, transactional scan handling.
- `repository`: Spring Data JPA access.
- `entity`: JPA entities and relationships.
- `dto`: request/response DTOs.
- `exception`: global error response handling.
- `security/config`: JWT authentication, authorization, CORS.

### Frontend
- React functional components.
- Vite build.
- Responsive dark warehouse-optimized UI.
- Form validation and API error handling.
- Loading/success/error states.
- Role-aware navigation.

## 3. Database Design
The BRD gives exact invoice/report fields but does not provide complete SQL DDL. The schema therefore preserves the required BRD field names as columns:

- `invoice_id`
- `vendor_name`
- `target_warehouse_id`
- `item_sku`
- `item_name`
- `expected_quantity`
- `received_quantity`

Additional operational tables are added for authentication, warehouse master, user mapping, and audit trail.

A single invoice can contain multiple item lines, so uniqueness is enforced on:

`invoice_id + item_sku + target_warehouse_id`

This preserves operational correctness for multi-line invoices while keeping the BRD's required fields intact.

## 4. Business Rules Implemented

1. Only Central Admin can manage warehouses, users, mappings, invoice uploads, and global reports.
2. Hub Users can only access warehouses mapped to them.
3. Invoice upload fails if any required column is missing.
4. Invoice upload fails if `Target_Warehouse_ID` does not exist.
5. `Expected_Quantity` must be a positive integer.
6. Duplicate invoice lines inside the same upload are rejected.
7. Scanning a valid `Item_SKU` increments received quantity by exactly +1.
8. Received quantity cannot become negative.
9. Every scan/manual action creates a `scan_audit` row.
10. Reconciliation variance is calculated as:

`Expected_Quantity - Received_Quantity`

## 5. Performance Considerations
- Scan updates are wrapped in transactions.
- The backend uses pessimistic row locking for scan increments to avoid missed counts during rapid-fire scanner input.
- The frontend keeps scanner input focused to support hardware scanners.
- The receiving table updates only the changed line after each scan instead of reloading the entire invoice.

## 6. Deliverables
- Backend source code.
- Frontend source code.
- MySQL schema and sample data.
- CSV upload template.
- Docker Compose for MySQL.
- README with setup and API notes.
