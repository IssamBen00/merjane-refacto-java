package com.nimbleways.springboilerplate.business.services.implementations;

import com.nimbleways.springboilerplate.business.exceptions.ProductOutOfStockException;
import com.nimbleways.springboilerplate.business.services.ProductStockService;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static java.util.Objects.requireNonNull;

@Service
@Transactional
public class DefaultProductStockService implements ProductStockService {

    private final ProductRepository productRepository;

    public DefaultProductStockService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void decreaseStock(Product product, int quantity) {
        validateProduct(product);
        validateQuantity(quantity);
        validateSufficientStock(product, quantity);
        product.setAvailable(product.getAvailable() - quantity);
        productRepository.save(product);
    }

    @Override
    public void setOutOfStock(Product product) {
        product.setAvailable(0);
        productRepository.save(product);
    }

    private void validateProduct(Product product) {
        requireNonNull(product, "Product cannot be null");
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }

    private void validateSufficientStock(Product product, int quantity) {
        if (product.getAvailable() < quantity) {
            throw new ProductOutOfStockException(product.getId());
        }
    }

}