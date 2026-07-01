package com.flipkart.freshtrack.controller;

import com.flipkart.freshtrack.dto.ReportDto;
import com.flipkart.freshtrack.exception.BadRequestException;
import com.flipkart.freshtrack.service.ReportService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reconciliation")
    public List<ReportDto> reconciliation(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String vendorName
    ) {
        return reportService.reconciliation(fromDate, toDate, warehouseId, vendorName);
    }

    @GetMapping("/reconciliation/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String vendorName
    ) {
        String normalizedFormat = format.trim().toLowerCase();
        byte[] content;
        MediaType mediaType;
        String filename;
        if (normalizedFormat.equals("csv")) {
            content = reportService.reconciliationCsv(fromDate, toDate, warehouseId, vendorName);
            mediaType = MediaType.parseMediaType("text/csv");
            filename = "reconciliation-report.csv";
        } else if (normalizedFormat.equals("xlsx") || normalizedFormat.equals("excel")) {
            content = reportService.reconciliationExcel(fromDate, toDate, warehouseId, vendorName);
            mediaType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            filename = "reconciliation-report.xlsx";
        } else {
            throw new BadRequestException("format must be csv or xlsx");
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .body(content);
    }
}
