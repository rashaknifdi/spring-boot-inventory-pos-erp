package com.sullam.erp.config;

import com.sullam.erp.entity.Invoice;
import com.sullam.erp.entity.InvoiceItem;
import com.sullam.erp.entity.Party;
import com.sullam.erp.entity.PartyType;
import com.sullam.erp.entity.PaymentMethod;
import com.sullam.erp.entity.Product;
import com.sullam.erp.repository.InvoiceRepository;
import com.sullam.erp.repository.PartyRepository;
import com.sullam.erp.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final PartyRepository partyRepository;
    private final InvoiceRepository invoiceRepository;

    public DataSeeder(ProductRepository productRepository,
                      PartyRepository partyRepository,
                      InvoiceRepository invoiceRepository) {
        this.productRepository = productRepository;
        this.partyRepository = partyRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (productRepository.count() > 0
                || partyRepository.count() > 0
                || invoiceRepository.count() > 0) {
            return;
        }

        List<Product> products = productRepository.saveAll(List.of(
                product("آيفون 15 برو", "PH-1001", "هواتف",
                        "4650", "3900", 18, 5),
                product("لابتوب ديل Inspiron", "LP-2040", "حاسوب",
                        "3400", "2800", 8, 5),
                product("سماعة لاسلكية برو", "AC-3012", "ملحقات",
                        "289", "190", 4, 5),
                product("راوتر واي فاي 6", "NT-5015", "شبكات",
                        "480", "320", 12, 5),
                product("سامسونج جلاكسي S24", "PH-1008", "هواتف",
                        "3299", "2700", 0, 5),
                product("لوحة مفاتيح ميكانيكية", "AC-3020", "ملحقات",
                        "350", "240", 22, 5),
                product("ماك بوك Air M2", "LP-2055", "حاسوب",
                        "4899", "4100", 3, 5),
                product("سويتش شبكة 16 منفذ", "NT-5020", "شبكات",
                        "620", "450", 6, 5)
        ));

        Map<String, Product> productsBySku = products.stream()
                .collect(Collectors.toMap(Product::getSku, Function.identity()));

        List<Party> parties = partyRepository.saveAll(List.of(
                new Party("شركة الأفق للتجارة", PartyType.CUSTOMER,
                        "050 234 8812", new BigDecimal("12450")),
                new Party("مؤسسة النور", PartyType.CUSTOMER,
                        "055 778 1023", new BigDecimal("4800")),
                new Party("محمد خالد", PartyType.CUSTOMER,
                        "050 901 4421", BigDecimal.ZERO),
                new Party("المتحدون للمستلزمات", PartyType.SUPPLIER,
                        "053 129 4201", new BigDecimal("18200"))
        ));

        Map<String, Party> partiesByName = parties.stream()
                .collect(Collectors.toMap(Party::getName, Function.identity()));

        Invoice invoiceOne = new Invoice(
                "INV-1048",
                new BigDecimal("4650"),
                PaymentMethod.CASH,
                partiesByName.get("شركة الأفق للتجارة")
        );
        invoiceOne.addItem(new InvoiceItem(
                productsBySku.get("PH-1001"), 1, new BigDecimal("4650")
        ));

        Invoice invoiceTwo = new Invoice(
                "INV-1047",
                new BigDecimal("1156"),
                PaymentMethod.CASH,
                null
        );
        invoiceTwo.addItem(new InvoiceItem(
                productsBySku.get("AC-3012"), 4, new BigDecimal("289")
        ));

        Invoice invoiceThree = new Invoice(
                "INV-1046",
                new BigDecimal("7630"),
                PaymentMethod.CREDIT,
                partiesByName.get("مؤسسة النور")
        );
        invoiceThree.addItem(new InvoiceItem(
                productsBySku.get("LP-2040"), 2, new BigDecimal("3400")
        ));
        invoiceThree.addItem(new InvoiceItem(
                productsBySku.get("NT-5015"), 1, new BigDecimal("480")
        ));
        invoiceThree.addItem(new InvoiceItem(
                productsBySku.get("AC-3020"), 1, new BigDecimal("350")
        ));

        invoiceRepository.saveAll(List.of(invoiceOne, invoiceTwo, invoiceThree));
    }

    private Product product(String name, String sku, String category,
                            String price, String costPrice,
                            int stockQuantity, int minStockAlert) {
        return new Product(
                name,
                sku,
                category,
                new BigDecimal(price),
                new BigDecimal(costPrice),
                stockQuantity,
                minStockAlert
        );
    }
}
