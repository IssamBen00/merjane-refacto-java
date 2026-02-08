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
class SeasonalProductStrategyTests {
    @Mock
    private ProductStockService stockService;
    @Mock private NotificationService notificationService;
    @InjectMocks
    private SeasonalProductStrategy strategy;

    @Test
    void process_ShouldDecreaseStock_WhenProductIsAvailableAndInSeason() {
        // GIVEN
        Product product = new Product();
        product.setId(1L);
        product.setName("Summer Melon");
        product.setType(ProductType.SEASONAL);
        product.setAvailable(10);
        product.setSeasonStartDate(LocalDate.now().minusDays(5));
        product.setSeasonEndDate(LocalDate.now().plusDays(5));

        // WHEN
        strategy.process(product);

        // THEN
        verify(stockService).decreaseStock(product, 1);
        verify(notificationService, never()).sendOutOfStockNotification(any());
        verify(notificationService, never()).sendDelayNotification(anyInt(), any());
    }

    @Test
    void process_ShouldNotifyOutOfStock_WhenRestockDateExceedsSeasonEnd() {
        // GIVEN
        // Rupture de stock (0) avec un délai de 30 jours, mais la saison finit dans 10 jours
        Product product = new Product();
        product.setId(2L);
        product.setName("Winter Grapes");
        product.setType(ProductType.SEASONAL);
        product.setAvailable(0);
        product.setLeadTime(30);
        product.setSeasonStartDate(LocalDate.now().minusDays(10));
        product.setSeasonEndDate(LocalDate.now().plusDays(10));

        // WHEN
        strategy.process(product);

        // THEN
        // La date de réapprovisionnement (today + 30j) est hors saison
        verify(notificationService).sendOutOfStockNotification("Winter Grapes");
        verify(stockService).setOutOfStock(product);
        verify(stockService, never()).decreaseStock(any(), anyInt());
    }

    @Test
    void process_ShouldNotifyDelay_WhenOutOfStockButRestockIsStillWithinSeason() {
        // GIVEN
        // Rupture de stock (0) avec un délai court (2j), la saison finit dans 10 jours
        Product product = new Product();
        product.setId(3L);
        product.setName("Early Grapes");
        product.setType(ProductType.SEASONAL);
        product.setAvailable(0);
        product.setLeadTime(2);
        product.setSeasonStartDate(LocalDate.now().minusDays(5));
        product.setSeasonEndDate(LocalDate.now().plusDays(10));

        // WHEN
        strategy.process(product);

        // THEN
        // On peut encore se réapprovisionner avant la fin de la saison
        verify(notificationService).sendDelayNotification(2, "Early Grapes");
        verify(stockService, never()).setOutOfStock(any());
        verify(stockService, never()).decreaseStock(any(), anyInt());
    }

    @Test
    void process_ShouldNotifyOutOfStock_WhenCurrentlyOutOfSeasonEvenIfInStock() {
        // GIVEN
        // Le produit est en stock mais nous sommes avant le début de la saison
        Product product = new Product();
        product.setId(4L);
        product.setName("Spring Cherry");
        product.setType(ProductType.SEASONAL);
        product.setAvailable(0);
        product.setLeadTime(5);
        product.setSeasonStartDate(LocalDate.now().plusDays(10)); // Saison commence dans 10j
        product.setSeasonEndDate(LocalDate.now().plusDays(30));

        // WHEN
        strategy.process(product);

        // THEN
        // checkAvailability doit échouer car hors saison,
        // et comme le délai (today+5j) est aussi hors saison -> OutOfStock
        verify(notificationService).sendOutOfStockNotification("Spring Cherry");
        verify(stockService).setOutOfStock(product);
        verify(stockService, never()).decreaseStock(any(), anyInt());
    }
}