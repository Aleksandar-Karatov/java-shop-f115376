package org.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class StoreTest {
    private Store store;
    private Cashier cashier;
    private Product product;

    @BeforeEach
    void setUp() {
        store = new Store("Test Shop", 20, 10, 5, 10);
        cashier = new Cashier(1, "Test Cashier", 1000);
        product = new Product(1, "Test Product", 10.0, ProductCategory.FOOD, LocalDate.now().plusDays(10), 10);
        store.addCashier(cashier);
        store.addProductWithCost(product);
    }

    @Test
    void testSellProductSuccess() throws InsufficientQuantityException, IOException, InsufficientFundsException {
        Receipt receipt = store.sellProducts(cashier, Collections.singletonList(product), Collections.singletonList(1), 100.0);
        assertNotNull(receipt);
        assertEquals(1, receipt.getItems().size());
        assertEquals(9, product.getQuantity());
    }

    @Test
    void testSellProductInsufficientQuantity() {
        assertThrows(InsufficientQuantityException.class, () -> {
            store.sellProducts(cashier, Collections.singletonList(product), Collections.singletonList(11), 100.0);
        });
    }

    @Test
    void testCalculateSellingPriceWithMarkup() {
        // Markup 20% for FOOD
        double expectedPrice = 10.0 * 1.20;
        assertEquals(expectedPrice, store.calculateSellingPrice(product), 0.01);
    }

    @Test
    void testCalculateSellingPriceWithDiscount() {
        // Product expiring in 2 days (threshold is 5)
        Product expiringProduct = new Product(2, "Expiring", 10.0, ProductCategory.FOOD, LocalDate.now().plusDays(2), 10);
        // Markup 20% -> 12.0
        // Discount 10% -> 12.0 * 0.9 = 10.8
        assertEquals(10.8, store.calculateSellingPrice(expiringProduct), 0.01);
    }
}
