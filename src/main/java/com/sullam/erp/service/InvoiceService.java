package com.sullam.erp.service;

import com.sullam.erp.dto.InvoiceRequest;
import com.sullam.erp.dto.InvoiceResponse;
import com.sullam.erp.entity.Invoice;
import com.sullam.erp.entity.InvoiceItem;
import com.sullam.erp.entity.Party;
import com.sullam.erp.entity.PartyType;
import com.sullam.erp.entity.PaymentMethod;
import com.sullam.erp.entity.Product;
import com.sullam.erp.exception.InsufficientStockException;
import com.sullam.erp.exception.ResourceNotFoundException;
import com.sullam.erp.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ProductService productService;
    private final PartyService partyService;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          ProductService productService,
                          PartyService partyService) {
        this.invoiceRepository = invoiceRepository;
        this.productService = productService;
        this.partyService = partyService;
    }

    @Transactional
    public InvoiceResponse createInvoice(InvoiceRequest request) {
        Party party = request.partyId() == null ? null : partyService.findParty(request.partyId());
        Invoice invoice = new Invoice(
                nextInvoiceNumber(),
                BigDecimal.ZERO,
                request.paymentMethod(),
                party
        );

        Map<Long, Integer> requestedQuantities = new HashMap<>();
        for (var itemRequest : request.items()) {
            requestedQuantities.merge(
                    itemRequest.productId(),
                    itemRequest.quantity(),
                    Integer::sum
            );
        }

        for (var entry : requestedQuantities.entrySet()) {
            Product product = productService.findProduct(entry.getKey());
            if (product.getStockQuantity() < entry.getValue()) {
                throw new InsufficientStockException(
                        "الكمية غير متوفرة للمنتج: " + product.getName()
                );
            }
        }

        BigDecimal total = BigDecimal.ZERO;
        for (var itemRequest : request.items()) {
            Product product = productService.findProduct(itemRequest.productId());
            InvoiceItem item = new InvoiceItem(product, itemRequest.quantity(), product.getPrice());
            invoice.addItem(item);
            total = total.add(item.getSubtotal());
            product.decreaseStock(itemRequest.quantity());
        }

        invoice.setTotalAmount(total);
        if (request.paymentMethod() == PaymentMethod.CREDIT
                && party != null
                && party.getType() == PartyType.CUSTOMER) {
            party.setBalance(party.getBalance().add(total));
        }
        return InvoiceResponse.from(invoiceRepository.save(invoice));
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> findAll() {
        return invoiceRepository.findAll().stream().map(InvoiceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public InvoiceResponse findById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("الفاتورة غير موجودة: " + id));
        return InvoiceResponse.from(invoice);
    }

    @Transactional
    public void delete(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("الفاتورة غير موجودة: " + id));
        invoiceRepository.delete(invoice);
    }

    private String nextInvoiceNumber() {
        String invoiceNumber;
        do {
            invoiceNumber = "INV-" + Year.now() + "-"
                    + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (invoiceRepository.findByInvoiceNumber(invoiceNumber).isPresent());
        return invoiceNumber;
    }
}
