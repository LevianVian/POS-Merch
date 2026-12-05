package com.merchpos.model.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product("P1", "Tote Bag", 50_000, 10) {
            @Override
            public String getDetailInfo() {
                return "test";
            }
        };
    }

    @Test
    void gettersReturnConstructorValues() {
        assertEquals("P1", product.getId());
        assertEquals("Tote Bag", product.getName());
        assertEquals(50_000, product.getPrice());
        assertEquals(10, product.getStock());
    }

    @Test
    void settersUpdateValues() {
        product.setName("Tumbler");
        product.setPrice(80_000);
        product.setStock(5);

        assertEquals("Tumbler", product.getName());
        assertEquals(80_000, product.getPrice());
        assertEquals(5, product.getStock());
    }

    @Test
    void reduceStockSucceedsWhenStockIsEnough() {
        assertTrue(product.reduceStock(3));
        assertEquals(7, product.getStock());
    }

    @Test
    void reduceStockCanTakeAllRemainingStock() {
        assertTrue(product.reduceStock(10));
        assertEquals(0, product.getStock());
    }

    @Test
    void reduceStockFailsAndKeepsStockWhenNotEnough() {
        assertFalse(product.reduceStock(11));
        assertEquals(10, product.getStock());
    }

    @Test
    void reduceStockRejectsZeroOrNegativeQuantity() {
        assertFalse(product.reduceStock(-5));
        assertFalse(product.reduceStock(0));
        assertEquals(10, product.getStock());
    }
}