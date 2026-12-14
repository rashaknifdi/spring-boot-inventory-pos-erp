package com.sullam.erp.repository;

import com.sullam.erp.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    @Query("""
            select p
            from Product p
            where p.stockQuantity <= p.minStockAlert
            order by p.stockQuantity asc, p.name asc
            """)
    List<Product> findLowStockProducts();

    @Query("""
            select count(p)
            from Product p
            where p.stockQuantity <= p.minStockAlert
            """)
    long countLowStockProducts();

    @Query("""
            select coalesce(sum(p.stockQuantity * p.price), 0)
            from Product p
            """)
    BigDecimal calculateInventoryValue();
}
