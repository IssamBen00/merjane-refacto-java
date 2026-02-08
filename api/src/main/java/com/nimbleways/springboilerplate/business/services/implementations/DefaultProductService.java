package com.nimbleways.springboilerplate.business.services.implementations;

import com.nimbleways.springboilerplate.business.exceptions.ProductStrategyNotFoundException;
import com.nimbleways.springboilerplate.business.services.ProductService;
import com.nimbleways.springboilerplate.business.strategies.ProductStrategy;
import com.nimbleways.springboilerplate.entities.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DefaultProductService implements ProductService {
    private final List<ProductStrategy> productStrategies;


    public void handleProduct(Product product) {
        ProductStrategy strategy = productStrategies.stream()
                .filter(productStrategy -> productStrategy.supports(product.getType()))
                .findFirst().orElseThrow(() -> new ProductStrategyNotFoundException(product.getType()));
        strategy.process(product);
    }
}