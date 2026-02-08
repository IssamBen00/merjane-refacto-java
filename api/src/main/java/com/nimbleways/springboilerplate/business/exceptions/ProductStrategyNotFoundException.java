package com.nimbleways.springboilerplate.business.exceptions;


import com.nimbleways.springboilerplate.entities.enums.ProductType;

public class ProductStrategyNotFoundException extends RuntimeException {
    public ProductStrategyNotFoundException(ProductType productType) {
        super("No product handler found for the product type: " + productType);
    }
}