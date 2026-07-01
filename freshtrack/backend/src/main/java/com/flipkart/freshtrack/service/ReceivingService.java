package com.flipkart.freshtrack.service;

import com.flipkart.freshtrack.dto.InvoiceDtos.InvoiceLineResponse;
import com.flipkart.freshtrack.dto.ReceivingDtos.ManualAdjustRequest;
import com.flipkart.freshtrack.dto.ReceivingDtos.OverrideRequest;
import com.flipkart.freshtrack.dto.ReceivingDtos.ScanRequest;
import com.flipkart.freshtrack.entity.AuditAction;
import com.flipkart.freshtrack.entity.InvoiceLine;
import com.flipkart.freshtrack.entity.ScanAudit;
import com.flipkart.freshtrack.entity.UserEntity;
import com.flipkart.freshtrack.exception.BadRequestException;
import com.flipkart.freshtrack.exception.NotFoundException;
import com.flipkart.freshtrack.repository.InvoiceLineRepository;
import com.flipkart.freshtrack.repository.ScanAuditRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReceivingService {
    private final InvoiceLineRepository invoiceLineRepository;
    private final ScanAuditRepository scanAuditRepository;
    private final CurrentUserService currentUserService;
    private final WarehouseAccessService warehouseAccessService;

    public ReceivingService(InvoiceLineRepository invoiceLineRepository,
                            ScanAuditRepository scanAuditRepository,
                            CurrentUserService currentUserService,
                            WarehouseAccessService warehouseAccessService) {
        this.invoiceLineRepository = invoiceLineRepository;
        this.scanAuditRepository = scanAuditRepository;
        this.currentUserService = currentUserService;
        this.warehouseAccessService = warehouseAccessService;
    }

    @Transactional
    public InvoiceLineResponse scan(ScanRequest request) {
        UserEntity user = currentUserService.getCurrentUser();
        warehouseAccessService.assertUserCanAccess(user, request.warehouseId());
        InvoiceLine line = getLineForUpdate(request.warehouseId(), request.invoiceId(), request.itemSku());
        return changeQuantity(line, user, 1, AuditAction.BARCODE_SCAN, "Barcode scan");
    }

    @Transactional
    public InvoiceLineResponse adjust(ManualAdjustRequest request) {
        UserEntity user = currentUserService.getCurrentUser();
        warehouseAccessService.assertUserCanAccess(user, request.warehouseId());
        if (request.delta() == null || request.delta() == 0) {
            throw new BadRequestException("delta must be a non-zero integer");
        }
        InvoiceLine line = getLineForUpdate(request.warehouseId(), request.invoiceId(), request.itemSku());
        return changeQuantity(line, user, request.delta(), AuditAction.MANUAL_INCREMENT, request.reason());
    }

    @Transactional
    public InvoiceLineResponse override(OverrideRequest request) {
        UserEntity user = currentUserService.getCurrentUser();
        warehouseAccessService.assertUserCanAccess(user, request.warehouseId());
        InvoiceLine line = getLineForUpdate(request.warehouseId(), request.invoiceId(), request.itemSku());
        int before = line.getReceivedQuantity();
        int after = request.newQuantity();
        int delta = after - before;
        line.setReceivedQuantity(after);
        invoiceLineRepository.save(line);
        saveAudit(line, user, delta, AuditAction.MANUAL_OVERRIDE, before, after, request.reason());
        return Mapper.toInvoiceLineResponse(line);
    }

    private InvoiceLine getLineForUpdate(String warehouseId, String invoiceId, String itemSku) {
        return invoiceLineRepository.findForUpdate(invoiceId.trim(), itemSku.trim(), warehouseId.trim())
                .orElseThrow(() -> new NotFoundException("No invoice line found for Invoice_ID=" + invoiceId + ", Item_SKU=" + itemSku + ", Warehouse_ID=" + warehouseId));
    }

    private InvoiceLineResponse changeQuantity(InvoiceLine line, UserEntity user, int delta, AuditAction action, String notes) {
        int before = line.getReceivedQuantity();
        int after = before + delta;
        if (after < 0) {
            throw new BadRequestException("Received quantity cannot become negative");
        }
        line.setReceivedQuantity(after);
        invoiceLineRepository.save(line);
        saveAudit(line, user, delta, action, before, after, notes);
        return Mapper.toInvoiceLineResponse(line);
    }

    private void saveAudit(InvoiceLine line, UserEntity user, int delta, AuditAction action, int before, int after, String notes) {
        ScanAudit audit = new ScanAudit();
        audit.setInvoiceId(line.getInvoiceId());
        audit.setItemSku(line.getItemSku());
        audit.setUserId(user.getId());
        audit.setWarehouseId(line.getTargetWarehouse().getWarehouseId());
        audit.setAction(action);
        audit.setDelta(delta);
        audit.setBeforeQuantity(before);
        audit.setAfterQuantity(after);
        audit.setNotes(notes);
        scanAuditRepository.save(audit);
    }
}
