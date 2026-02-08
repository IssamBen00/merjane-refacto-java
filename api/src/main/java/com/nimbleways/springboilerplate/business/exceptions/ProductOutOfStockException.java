package com.nimbleways.springboilerplate.business.exceptions;

public class ProductOutOfStockException extends RuntimeException {
    public ProductOutOfStockException(Long productId) {
        super("Product with id " + productId + " is out of stock");
    }
}
