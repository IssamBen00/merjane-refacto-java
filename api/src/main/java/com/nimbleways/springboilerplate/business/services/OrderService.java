package com.nimbleways.springboilerplate.business.services;

import com.nimbleways.springboilerplate.entities.Order;

public interface OrderService {
    Order processOrder(Long orderId);
}
