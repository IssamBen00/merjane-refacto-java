package com.nimbleways.springboilerplate.business.strategies;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.enums.ProductType;

public interface ProductStrategy {
    boolean supports(ProductType type);
    void process(Product product);
}
