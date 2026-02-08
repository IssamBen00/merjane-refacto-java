package com.nimbleways.springboilerplate.business.strategies.implementations;

import com.nimbleways.springboilerplate.business.services.ProductStockService;
import com.nimbleways.springboilerplate.business.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.enums.ProductType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ExpirableProductStrategy extends AbstractProductStrategy {

    public ExpirableProductStrategy(ProductStockService ps, NotificationService ns) {
        super(ps, ns);
    }

    @Override
    public boolean supports(ProductType type) { return type == ProductType.EXPIRABLE; }

    @Override
    protected boolean checkAvailability(Product product) {
        return product.getAvailable() > 0 && product.getExpiryDate().isAfter(LocalDate.now());
    }

    @Override
    protected void handleUnavailable(Product product) {
        if (product.getExpiryDate().isBefore(LocalDate.now()) || product.getExpiryDate().isEqual(LocalDate.now())) {
            notificationService.sendExpirationNotification(product.getName(), product.getExpiryDate());
            productStockService.setOutOfStock(product);
        } else {
            super.handleUnavailable(product);
        }
    }
}