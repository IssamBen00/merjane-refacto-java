package com.nimbleways.springboilerplate.business.strategies.implementations;

import com.nimbleways.springboilerplate.business.services.ProductStockService;
import com.nimbleways.springboilerplate.business.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.enums.ProductType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ExpirableProductStrategyTests {
    @Mock
    private ProductStockService stockService;
    @Mock private NotificationService notificationService;
    @InjectMocks
    private ExpirableProductStrategy strategy;

    @Test
    void process_ShouldDecreaseStock_WhenProductIsAvailableAndNotExpired() {
        // GIVEN
        Product product = new Product();
        product.setId(1L);
        product.setName("Milk");
        product.setType(ProductType.EXPIRABLE);
        product.setAvailable(10);
        product.setExpiryDate(LocalDate.now().plusDays(5));

        // WHEN
        strategy.process(product);

        // THEN
        verify(stockService).decreaseStock(product, 1);
        verify(notificationService, never()).sendExpirationNotification(any(), any());
    }

    @Test
    void process_ShouldNotifyExpirationAndSetOutOfStock_WhenProductIsExpired() {
        // GIVEN
        LocalDate expiryDate = LocalDate.now().minusDays(1);
        Product product = new Product();
        product.setId(2L);
        product.setName("Old Butter");
        product.setType(ProductType.EXPIRABLE);
        product.setAvailable(10); // Même s'il y a du stock, l'expiration prime
        product.setExpiryDate(expiryDate);

        // WHEN
        strategy.process(product);

        // THEN
        verify(notificationService).sendExpirationNotification("Old Butter", expiryDate);
        verify(stockService).setOutOfStock(product);
        verify(stockService, never()).decreaseStock(any(), anyInt());
    }

    @Test
    void process_ShouldNotifyDelay_WhenProductNotExpiredButOutOfStock() {
        // GIVEN
        Product product = new Product();
        product.setId(3L);
        product.setName("Yogurt");
        product.setType(ProductType.EXPIRABLE);
        product.setAvailable(0); // Rupture de stock
        product.setLeadTime(7);
        product.setExpiryDate(LocalDate.now().plusDays(10)); // Non expiré

        // WHEN
        strategy.process(product);

        // THEN
        verify(notificationService).sendDelayNotification(7, "Yogurt");
        verify(stockService, never()).decreaseStock(any(), anyInt());
    }
}