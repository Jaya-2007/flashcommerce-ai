package com.commerce.service;

import com.commerce.model.CustomerOrder;
import com.commerce.model.Product;
import com.commerce.repository.OrderRepository;
import com.commerce.repository.ProductRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class CheckoutService {

    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;
    private final WarehouseRouterService routerService;
    private final TransactionTemplate txTemplate;

    public CheckoutService(ProductRepository productRepo, OrderRepository orderRepo,
                           WarehouseRouterService routerService, PlatformTransactionManager txManager) {
        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
        this.routerService = routerService;
        this.txTemplate = new TransactionTemplate(txManager);
    }

    public CustomerOrder processCheckout(Long userId, Long productId, int quantity, String city) {
        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                return txTemplate.execute(status -> attemptSingleDeduction(userId, productId, quantity, city));
            } catch (ObjectOptimisticLockingFailureException ex) {
                if (attempt == maxRetries) {
                    throw new IllegalStateException("High flash-sale traffic! Please try again.");
                }
            }
        }
        throw new IllegalStateException("Checkout failed.");
    }

    private CustomerOrder attemptSingleDeduction(Long userId, Long productId, int quantity, String city) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        if (product.getStock() < quantity) {
            throw new IllegalStateException("Out of stock! Remaining units: " + product.getStock());
        }

        product.setStock(product.getStock() - quantity);
        productRepo.saveAndFlush(product); // Triggers @Version check immediately

        var route = routerService.findNearestWarehouse(city);
        double total = product.getPrice() * quantity;

        CustomerOrder order = new CustomerOrder(
                userId, productId, quantity, total,
                city, route.warehouse(), route.deliveryDays(), "CONFIRMED"
        );
        return orderRepo.save(order);
    }
}
