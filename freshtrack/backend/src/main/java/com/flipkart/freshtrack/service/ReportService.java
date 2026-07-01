package com.flipkart.freshtrack.service;

import com.flipkart.freshtrack.dto.ReportDto;
import com.flipkart.freshtrack.entity.InvoiceLine;
import com.flipkart.freshtrack.repository.InvoiceLineRepository;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
    private final InvoiceLineRepository invoiceLineRepository;
    private final WarehouseAccessService warehouseAccessService;

    public ReportService(InvoiceLineRepository invoiceLineRepository, WarehouseAccessService warehouseAccessService) {
        this.invoiceLineRepository = invoiceLineRepository;
        this.warehouseAccessService = warehouseAccessService;
    }

    public List<ReportDto> reconciliation(LocalDate fromDate, LocalDate toDate, String warehouseId, String vendorName) {
        Instant from = fromDate == null ? null : fromDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant to = toDate == null ? null : toDate.plusDays(1).atStartOfDay().minusNanos(1).toInstant(ZoneOffset.UTC);
        String normalizedWarehouse = blankToNull(warehouseId);
        String normalizedVendor = blankToNull(vendorName);
        if (normalizedWarehouse != null) {
            warehouseAccessService.assertWarehouseExists(normalizedWarehouse);
        }
        return invoiceLineRepository.searchForReport(from, to, normalizedWarehouse, normalizedVendor).stream()
                .map(Mapper::toReportDto)
                .toList();
    }

    public byte[] reconciliationCsv(LocalDate fromDate, LocalDate toDate, String warehouseId, String vendorName) {
        List<ReportDto> report = reconciliation(fromDate, toDate, warehouseId, vendorName);
        StringBuilder builder = new StringBuilder();
        builder.append("Invoice_ID,Vendor_Name,Warehouse_ID,Item_SKU,Item_Name,Expected_Quantity,Received_Quantity,Variance\n");
        for (ReportDto row : report) {
            builder.append(csv(row.invoiceId())).append(',')
                    .append(csv(row.vendorName())).append(',')
                    .append(csv(row.warehouseId())).append(',')
                    .append(csv(row.itemSku())).append(',')
                    .append(csv(row.itemName())).append(',')
                    .append(row.expectedQuantity()).append(',')
                    .append(row.receivedQuantity()).append(',')
                    .append(row.variance()).append('\n');
        }
        return builder.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] reconciliationExcel(LocalDate fromDate, LocalDate toDate, String warehouseId, String vendorName) {
        List<ReportDto> report = reconciliation(fromDate, toDate, warehouseId, vendorName);
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Reconciliation");
            String[] headers = {"Invoice_ID", "Vendor_Name", "Warehouse_ID", "Item_SKU", "Item_Name", "Expected_Quantity", "Received_Quantity", "Variance"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }
            int rowIndex = 1;
            for (ReportDto dto : report) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(dto.invoiceId());
                row.createCell(1).setCellValue(dto.vendorName());
                row.createCell(2).setCellValue(dto.warehouseId());
                row.createCell(3).setCellValue(dto.itemSku());
                row.createCell(4).setCellValue(dto.itemName());
                row.createCell(5).setCellValue(dto.expectedQuantity());
                row.createCell(6).setCellValue(dto.receivedQuantity());
                row.createCell(7).setCellValue(dto.variance());
            }
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Could not generate Excel report", ex);
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private String blankToNull(String value) {
        return value == null || value.trim().isBlank() ? null : value.trim();
    }
}
