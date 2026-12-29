package com.sliit.ecommerce.strategy;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.sliit.ecommerce.strategy.PaymentStrategy;

/**
 * Factory to retrieve the appropriate payment strategy based on the payment method name.
 */
@Component
public class PaymentStrategyFactory {

    private final Map<String, PaymentStrategy> strategies = new HashMap<>();

    public PaymentStrategyFactory(List<PaymentStrategy> strategyList) {
        for (PaymentStrategy strategy : strategyList) {
            strategies.put(strategy.getMethodName().toLowerCase(), strategy);
        }
    }

    public PaymentStrategy getStrategy(String methodName) {
        if (methodName == null) {
            return strategies.get("default");
        }
        
        String normalized = methodName.toLowerCase();
        if (normalized.equals("cash on delivery") || normalized.equals("cod")) {
            return strategies.get("cod");
        }
        
        return strategies.getOrDefault(normalized, strategies.get("default"));
    }
}
