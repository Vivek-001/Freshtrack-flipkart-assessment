package com.flipkart.freshtrack.controller;

import com.flipkart.freshtrack.dto.InvoiceDtos.InvoiceLineResponse;
import com.flipkart.freshtrack.dto.InvoiceDtos.InvoiceSummaryResponse;
import com.flipkart.freshtrack.dto.InvoiceDtos.InvoiceUploadResult;
import com.flipkart.freshtrack.service.InvoiceService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class InvoiceController {
    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping(value = "/admin/invoices/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public InvoiceUploadResult upload(@RequestPart("file") MultipartFile file) {
        return invoiceService.uploadInvoice(file);
    }

    @GetMapping("/hub/invoices")
    public List<InvoiceSummaryResponse> invoicesForWarehouse(@RequestParam String warehouseId) {
        return invoiceService.listInvoiceSummariesForWarehouse(warehouseId);
    }

    @GetMapping("/hub/invoices/{invoiceId}")
    public List<InvoiceLineResponse> invoiceLines(@PathVariable String invoiceId, @RequestParam String warehouseId) {
        return invoiceService.getInvoiceLines(warehouseId, invoiceId);
    }
}
