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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NormalProductStrategyTests {
    @Mock
    private ProductStockService stockService;
    @Mock private NotificationService notificationService;
    @InjectMocks
    private NormalProductStrategy strategy;

    @Test
    void process_ShouldDecreaseStock_WhenAvailable() {
        // GIVEN
        Product p = new Product();
        p.setAvailable(10);
        p.setType(ProductType.NORMAL);

        // WHEN
        strategy.process(p);

        // THEN
        verify(stockService).decreaseStock(p, 1);
        verifyNoInteractions(notificationService);
    }

    @Test
    void process_ShouldNotifyDelay_WhenOutOfStock() {
        // GIVEN
        Product p = new Product();
        p.setAvailable(0);
        p.setLeadTime(5);
        p.setName("USB");
        p.setType(ProductType.NORMAL);

        // WHEN
        strategy.process(p);

        // THEN
        verify(notificationService).sendDelayNotification(5, "USB");
        verify(stockService, never()).decreaseStock(any(), anyInt());
    }
}