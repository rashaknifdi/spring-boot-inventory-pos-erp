package com.sullam.erp.dto;

import com.sullam.erp.entity.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String sku,
        String category,
        BigDecimal price,
        BigDecimal costPrice,
        Integer stockQuantity,
        Integer minStockAlert
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getCategory(),
                product.getPrice(),
                product.getCostPrice(),
                product.getStockQuantity(),
                product.getMinStockAlert()
        );
    }
}
