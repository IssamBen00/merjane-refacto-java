package com.nimbleways.springboilerplate.business.strategies.implementations;


import com.nimbleways.springboilerplate.business.services.ProductStockService;
import com.nimbleways.springboilerplate.business.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.business.strategies.ProductStrategy;
import com.nimbleways.springboilerplate.entities.Product;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractProductStrategy implements ProductStrategy {
    protected final ProductStockService productStockService;
    protected final NotificationService notificationService;

    protected AbstractProductStrategy(ProductStockService productStockService, NotificationService notificationService) {
        this.productStockService = productStockService;
        this.notificationService = notificationService;
    }

    @Override
    public final void process(Product product) {
        log.info("Traitement du produit : {} ({})", product.getId(), product.getType());
        if (checkAvailability(product)) {
            productStockService.decreaseStock(product, 1);
        } else {
            handleUnavailable(product);
        }
    }

    protected abstract boolean checkAvailability(Product product);

    protected void handleUnavailable(Product product) {
        if (product.getLeadTime() > 0) {
            notificationService.sendDelayNotification(product.getLeadTime(), product.getName());
        }
    }
}
