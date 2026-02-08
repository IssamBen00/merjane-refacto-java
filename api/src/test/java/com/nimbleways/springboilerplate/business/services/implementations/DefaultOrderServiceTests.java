package com.nimbleways.springboilerplate.business.services.implementations;

import com.nimbleways.springboilerplate.business.exceptions.OrderNotFoundException;
import com.nimbleways.springboilerplate.business.services.ProductService;
import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultOrderServiceTests {

    @Mock
    private OrderRepository orderRepository;
    @Mock private ProductService productService;
    @InjectMocks
    private DefaultOrderService orderService;

    @Test
    void processOrder_ShouldHandleAllItemsInOrder() {
        // GIVEN
        Long orderId = 1L;
        Product p1 = new Product(); p1.setName("P1");
        Product p2 = new Product(); p2.setName("P2");
        
        Order order = new Order();
        order.setItems(new HashSet<>(List.of(p1, p2)));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        // WHEN
        orderService.processOrder(orderId);

        // THEN
        verify(productService).handleProduct(p1);
        verify(productService).handleProduct(p2);
    }

    @Test
    void processOrder_ShouldThrowException_WhenOrderNotFound() {
        when(orderRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.processOrder(999L));
    }
}