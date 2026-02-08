package com.nimbleways.springboilerplate.business.strategies.implementations;

import com.nimbleways.springboilerplate.business.services.ProductStockService;
import com.nimbleways.springboilerplate.business.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.enums.ProductType;

import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class SeasonalProductStrategy extends AbstractProductStrategy {

    public SeasonalProductStrategy(ProductStockService ps, NotificationService ns) {
        super(ps, ns);
    }

    @Override
    public boolean supports(ProductType type) { return type == ProductType.SEASONAL; }

    @Override
    protected boolean checkAvailability(Product product) {
        return product.getAvailable() > 0 && isDateInSeason(product, LocalDate.now());
    }

    @Override
    protected void handleUnavailable(Product product) {
        LocalDate today = LocalDate.now();
        LocalDate restockDate = today.plusDays(product.getLeadTime());

        boolean isBeforeSeason = today.isBefore(product.getSeasonStartDate());
        boolean willBeOutOfSeason = !isDateInSeason(product, restockDate);

        if (isBeforeSeason || (product.getAvailable() <= 0 && willBeOutOfSeason)) {
            notificationService.sendOutOfStockNotification(product.getName());
            productStockService.setOutOfStock(product);
        } else {
            super.handleUnavailable(product);
        }
    }

    private boolean isDateInSeason(Product product, LocalDate date) {
        return !date.isBefore(product.getSeasonStartDate()) && !date.isAfter(product.getSeasonEndDate());
    }
}