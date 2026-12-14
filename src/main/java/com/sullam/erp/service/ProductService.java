package com.sullam.erp.service;

import com.sullam.erp.dto.ProductRequest;
import com.sullam.erp.dto.ProductResponse;
import com.sullam.erp.entity.Product;
import com.sullam.erp.exception.DuplicateResourceException;
import com.sullam.erp.exception.ResourceNotFoundException;
import com.sullam.erp.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySku(request.sku())) {
            throw new DuplicateResourceException("رمز المنتج مستخدم مسبقًا: " + request.sku());
        }

        Product product = new Product(
                request.name(),
                request.sku(),
                request.category(),
                request.price(),
                request.costPrice(),
                request.stockQuantity(),
                request.minStockAlert()
        );
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(findProduct(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findLowStock() {
        return productRepository.findLowStockProducts().stream()
                .map(ProductResponse::from)
                .toList();
    }

    public Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("المنتج غير موجود: " + id));
    }
}
