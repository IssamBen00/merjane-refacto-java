package com.nimbleways.springboilerplate.business.services.implementations;

import com.nimbleways.springboilerplate.business.exceptions.OrderNotFoundException;
import com.nimbleways.springboilerplate.business.services.OrderService;
import com.nimbleways.springboilerplate.business.services.ProductService;
import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DefaultOrderService implements OrderService {
    private final OrderRepository orderRepository;
    private final ProductService productService;

    @Override
    public Order processOrder(Long orderId) {
        log.info("Processing order with id: {}", orderId);
        Order order = getOrderById(orderId);
        order.getItems().forEach(productService::handleProduct);
        return order;
    }

    private Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }
}
