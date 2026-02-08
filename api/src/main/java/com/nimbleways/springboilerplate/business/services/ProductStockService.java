package com.nimbleways.springboilerplate.business.services;

import com.nimbleways.springboilerplate.entities.Product;

public interface ProductStockService { ;
    void decreaseStock(Product product, int quantity);
    void setOutOfStock(Product product);
}
