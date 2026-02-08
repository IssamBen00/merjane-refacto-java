package com.nimbleways.springboilerplate.business.services.implementations;

import com.nimbleways.springboilerplate.business.exceptions.ProductOutOfStockException;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class DefaultProductStockServiceTests {

    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private DefaultProductStockService stockService;

    @Test
    void decreaseStock_ShouldDecrementAndSave_WhenStockIsSufficient() {
        // GIVEN
        Product product = new Product();
        product.setAvailable(10);
        int quantity = 3;

        // WHEN
        stockService.decreaseStock(product, quantity);

        // THEN
        assertEquals(7, product.getAvailable());
        verify(productRepository).save(product);
    }

    @Test
    void decreaseStock_ShouldThrowException_WhenStockIsInsufficient() {
        Product product = new Product();
        product.setId(1L);
        product.setAvailable(2);

        assertThrows(ProductOutOfStockException.class,
            () -> stockService.decreaseStock(product, 5));
    }

    @Test
    void setOutOfStock_ShouldSetAvailableToZero() {
        Product product = new Product();
        product.setAvailable(50);

        stockService.setOutOfStock(product);

        assertEquals(0, product.getAvailable());
        verify(productRepository).save(product);
    }
}