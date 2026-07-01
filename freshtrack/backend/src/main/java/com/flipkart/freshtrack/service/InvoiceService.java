package com.flipkart.freshtrack.service;

import com.flipkart.freshtrack.dto.InvoiceDtos.InvoiceLineResponse;
import com.flipkart.freshtrack.dto.InvoiceDtos.InvoiceSummaryResponse;
import com.flipkart.freshtrack.dto.InvoiceDtos.InvoiceUploadResult;
import com.flipkart.freshtrack.entity.InvoiceLine;
import com.flipkart.freshtrack.entity.UserEntity;
import com.flipkart.freshtrack.entity.Warehouse;
import com.flipkart.freshtrack.exception.BadRequestException;
import com.flipkart.freshtrack.exception.NotFoundException;
import com.flipkart.freshtrack.repository.InvoiceLineRepository;
import com.flipkart.freshtrack.repository.WarehouseRepository;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class InvoiceService {
    private static final List<String> REQUIRED_HEADERS = List.of(
            "Invoice_ID",
            "Vendor_Name",
            "Target_Warehouse_ID",
            "Item_SKU",
            "Item_Name",
            "Expected_Quantity"
    );

    private final InvoiceLineRepository invoiceLineRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseAccessService warehouseAccessService;
    private final CurrentUserService currentUserService;

    public InvoiceService(InvoiceLineRepository invoiceLineRepository,
                          WarehouseRepository warehouseRepository,
                          WarehouseAccessService warehouseAccessService,
                          CurrentUserService currentUserService) {
        this.invoiceLineRepository = invoiceLineRepository;
        this.warehouseRepository = warehouseRepository;
        this.warehouseAccessService = warehouseAccessService;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public InvoiceUploadResult uploadInvoice(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Invoice file is required");
        }
        String filename = Objects.requireNonNullElse(file.getOriginalFilename(), "").toLowerCase(Locale.ROOT);
        List<InvoiceRow> rows;
        try {
            if (filename.endsWith(".csv")) {
                rows = parseCsv(file.getInputStream());
            } else if (filename.endsWith(".xlsx") || filename.endsWith(".xls")) {
                rows = parseExcel(file.getInputStream());
            } else {
                throw new BadRequestException("Unsupported invoice file format. Upload CSV, XLS, or XLSX.");
            }
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException("Could not parse invoice file: " + ex.getMessage());
        }
        if (rows.isEmpty()) {
            throw new BadRequestException("Invoice upload contains no data rows");
        }

        validateRows(rows);

        int inserted = 0;
        int updated = 0;
        List<String> warnings = new ArrayList<>();
        for (InvoiceRow row : rows) {
            Warehouse warehouse = warehouseRepository.findById(row.targetWarehouseId())
                    .orElseThrow(() -> new NotFoundException("Warehouse_ID does not exist: " + row.targetWarehouseId()));
            var existing = invoiceLineRepository.findByInvoiceIdAndItemSkuAndTargetWarehouseWarehouseId(
                    row.invoiceId(), row.itemSku(), row.targetWarehouseId()
            );
            InvoiceLine line = existing.orElseGet(InvoiceLine::new);
            line.setInvoiceId(row.invoiceId());
            line.setVendorName(row.vendorName());
            line.setTargetWarehouse(warehouse);
            line.setItemSku(row.itemSku());
            line.setItemName(row.itemName());
            line.setExpectedQuantity(row.expectedQuantity());
            if (line.getReceivedQuantity() == null) {
                line.setReceivedQuantity(0);
            }
            invoiceLineRepository.save(line);
            if (existing.isPresent()) {
                updated++;
                if (existing.get().getReceivedQuantity() > 0) {
                    warnings.add("Updated expected quantity for already-received line: " + row.invoiceId() + " / " + row.itemSku());
                }
            } else {
                inserted++;
            }
        }
        return new InvoiceUploadResult(rows.size(), inserted, updated, warnings);
    }

    public List<InvoiceSummaryResponse> listInvoiceSummariesForWarehouse(String warehouseId) {
        UserEntity currentUser = currentUserService.getCurrentUser();
        warehouseAccessService.assertUserCanAccess(currentUser, warehouseId);
        List<String> invoiceIds = invoiceLineRepository.findDistinctInvoiceIdsByWarehouse(warehouseId);
        return invoiceIds.stream().map(invoiceId -> {
            List<InvoiceLine> lines = invoiceLineRepository.findByTargetWarehouseWarehouseIdAndInvoiceIdOrderByItemNameAsc(warehouseId, invoiceId);
            int expected = lines.stream().mapToInt(InvoiceLine::getExpectedQuantity).sum();
            int received = lines.stream().mapToInt(InvoiceLine::getReceivedQuantity).sum();
            String vendor = lines.isEmpty() ? null : lines.getFirst().getVendorName();
            return new InvoiceSummaryResponse(invoiceId, vendor, warehouseId, expected, received, lines.size());
        }).toList();
    }

    public List<InvoiceLineResponse> getInvoiceLines(String warehouseId, String invoiceId) {
        UserEntity currentUser = currentUserService.getCurrentUser();
        warehouseAccessService.assertUserCanAccess(currentUser, warehouseId);
        return invoiceLineRepository.findByTargetWarehouseWarehouseIdAndInvoiceIdOrderByItemNameAsc(warehouseId, invoiceId).stream()
                .map(Mapper::toInvoiceLineResponse)
                .toList();
    }

    private List<InvoiceRow> parseCsv(InputStream inputStream) throws Exception {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
             CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setTrim(true).build().parse(reader)) {
            validateHeaders(parser.getHeaderMap().keySet().stream().toList());
            List<InvoiceRow> rows = new ArrayList<>();
            int rowNumber = 1;
            for (CSVRecord record : parser) {
                rowNumber++;
                boolean blank = true;
                for (String value : record) {
                    if (value != null && !value.isBlank()) {
                        blank = false;
                        break;
                    }
                }
                if (record.size() == 0 || blank) {
                    continue;
                }
                rows.add(toInvoiceRow(rowNumber, header -> record.get(header)));
            }
            return rows;
        }
    }

    private List<InvoiceRow> parseExcel(InputStream inputStream) throws Exception {
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                throw new BadRequestException("Excel sheet is empty");
            }
            DataFormatter formatter = new DataFormatter();
            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            Map<String, Integer> headerIndex = new HashMap<>();
            for (Cell cell : headerRow) {
                headerIndex.put(formatter.formatCellValue(cell).trim(), cell.getColumnIndex());
            }
            validateHeaders(headerIndex.keySet().stream().toList());
            List<InvoiceRow> rows = new ArrayList<>();
            for (int i = sheet.getFirstRowNum() + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                int rowNumber = i + 1;
                boolean blank = REQUIRED_HEADERS.stream()
                        .map(header -> row.getCell(headerIndex.get(header)))
                        .allMatch(cell -> cell == null || formatter.formatCellValue(cell).trim().isBlank());
                if (blank) {
                    continue;
                }
                rows.add(toInvoiceRow(rowNumber, header -> {
                    Cell cell = row.getCell(headerIndex.get(header));
                    return cell == null ? "" : formatter.formatCellValue(cell);
                }));
            }
            return rows;
        }
    }

    private InvoiceRow toInvoiceRow(int rowNumber, ValueProvider valueProvider) {
        String invoiceId = required(valueProvider.get("Invoice_ID"), rowNumber, "Invoice_ID");
        String vendorName = required(valueProvider.get("Vendor_Name"), rowNumber, "Vendor_Name");
        String targetWarehouseId = required(valueProvider.get("Target_Warehouse_ID"), rowNumber, "Target_Warehouse_ID");
        String itemSku = required(valueProvider.get("Item_SKU"), rowNumber, "Item_SKU");
        String itemName = required(valueProvider.get("Item_Name"), rowNumber, "Item_Name");
        String expectedValue = required(valueProvider.get("Expected_Quantity"), rowNumber, "Expected_Quantity");
        int expectedQuantity;
        try {
            double parsed = Double.parseDouble(expectedValue.trim());
            if (parsed % 1 != 0) {
                throw new NumberFormatException("Quantity must be an integer");
            }
            expectedQuantity = (int) parsed;
        } catch (NumberFormatException ex) {
            throw new BadRequestException("Row " + rowNumber + ": Expected_Quantity must be a positive integer");
        }
        if (expectedQuantity <= 0) {
            throw new BadRequestException("Row " + rowNumber + ": Expected_Quantity must be positive");
        }
        return new InvoiceRow(invoiceId, vendorName, targetWarehouseId, itemSku, itemName, expectedQuantity, rowNumber);
    }

    private void validateHeaders(List<String> headers) {
        List<String> missing = REQUIRED_HEADERS.stream().filter(header -> !headers.contains(header)).toList();
        if (!missing.isEmpty()) {
            throw new BadRequestException("Missing required invoice headers: " + String.join(", ", missing));
        }
    }

    private void validateRows(List<InvoiceRow> rows) {
        Map<String, Integer> seen = new LinkedHashMap<>();
        for (InvoiceRow row : rows) {
            if (!warehouseRepository.existsById(row.targetWarehouseId())) {
                throw new NotFoundException("Row " + row.rowNumber() + ": Target_Warehouse_ID does not exist: " + row.targetWarehouseId());
            }
            String key = row.invoiceId() + "|" + row.targetWarehouseId() + "|" + row.itemSku();
            if (seen.containsKey(key)) {
                throw new BadRequestException("Duplicate invoice line in upload. Rows " + seen.get(key) + " and " + row.rowNumber()
                        + " have same Invoice_ID, Target_Warehouse_ID and Item_SKU");
            }
            seen.put(key, row.rowNumber());
        }
    }

    private String required(String value, int rowNumber, String field) {
        if (value == null || value.trim().isBlank()) {
            throw new BadRequestException("Row " + rowNumber + ": " + field + " is required");
        }
        return value.trim();
    }

    private record InvoiceRow(String invoiceId, String vendorName, String targetWarehouseId, String itemSku, String itemName, int expectedQuantity, int rowNumber) {}

    @FunctionalInterface
    private interface ValueProvider {
        String get(String header);
    }
}
