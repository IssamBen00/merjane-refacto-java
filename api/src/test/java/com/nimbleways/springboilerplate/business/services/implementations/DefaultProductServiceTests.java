package com.nimbleways.springboilerplate.business.services.implementations;

import com.nimbleways.springboilerplate.business.exceptions.ProductStrategyNotFoundException;
import com.nimbleways.springboilerplate.business.strategies.ProductStrategy;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.enums.ProductType;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultProductServiceTests {

    @Mock private ProductRepository productRepository;
    @Mock private NotificationService notificationService;
    @Mock
    private ProductStrategy strategy1;
    @Mock private ProductStrategy strategy2;

    private DefaultProductService productService;

    @BeforeEach
    void setUp() {
        productService = new DefaultProductService(List.of(strategy1, strategy2));
    }

    @Test
    void handleProduct_ShouldCallCorrectStrategy() {
        // GIVEN
        Product product = new Product();
        product.setType(ProductType.NORMAL);

        when(strategy1.supports(ProductType.NORMAL)).thenReturn(true);

        // WHEN
        productService.handleProduct(product);

        // THEN
        verify(strategy1).process(product);
        verify(strategy2, never()).process(any());
    }

    @Test
    void handleProduct_ShouldThrowException_WhenNoStrategyFound() {
        Product product = new Product();
        product.setType(ProductType.NORMAL);
        
        when(strategy1.supports(any())).thenReturn(false);
        when(strategy2.supports(any())).thenReturn(false);

        assertThrows(ProductStrategyNotFoundException.class, () -> productService.handleProduct(product));
    }
}