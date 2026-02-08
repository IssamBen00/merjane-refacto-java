package com.nimbleways.springboilerplate.business.strategies.implementations;

import com.nimbleways.springboilerplate.business.services.ProductStockService;
import com.nimbleways.springboilerplate.business.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.enums.ProductType;
import org.springframework.stereotype.Component;

@Component
public class NormalProductStrategy extends AbstractProductStrategy {
    public NormalProductStrategy(ProductStockService ps, NotificationService ns) { super(ps, ns); }

    @Override
    public boolean supports(ProductType type) { return type == ProductType.NORMAL; }

    @Override
    protected boolean checkAvailability(Product product) {
        return product.getAvailable() > 0;
    }
}