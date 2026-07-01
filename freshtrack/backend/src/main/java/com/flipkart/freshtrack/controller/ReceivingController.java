package com.flipkart.freshtrack.controller;

import com.flipkart.freshtrack.dto.InvoiceDtos.InvoiceLineResponse;
import com.flipkart.freshtrack.dto.ReceivingDtos.ManualAdjustRequest;
import com.flipkart.freshtrack.dto.ReceivingDtos.OverrideRequest;
import com.flipkart.freshtrack.dto.ReceivingDtos.ScanRequest;
import com.flipkart.freshtrack.service.ReceivingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hub/receive")
public class ReceivingController {
    private final ReceivingService receivingService;

    public ReceivingController(ReceivingService receivingService) {
        this.receivingService = receivingService;
    }

    @PostMapping("/scan")
    public InvoiceLineResponse scan(@Valid @RequestBody ScanRequest request) {
        return receivingService.scan(request);
    }

    @PostMapping("/adjust")
    public InvoiceLineResponse adjust(@Valid @RequestBody ManualAdjustRequest request) {
        return receivingService.adjust(request);
    }

    @PostMapping("/override")
    public InvoiceLineResponse override(@Valid @RequestBody OverrideRequest request) {
        return receivingService.override(request);
    }
}
