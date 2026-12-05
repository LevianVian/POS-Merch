package com.merchpos.model.cart;

import com.merchpos.model.product.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartTest {

    private Cart cart;
    private Product keychain;
    private Product tshirt;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        keychain = fakeProduct("P1", "Doll Keychain", 25_000, 10);
        tshirt = fakeProduct("P2", "T-Shirt", 100_000, 5);
    }

    @Test
    void addProductTwiceMergesQuantity() {
        cart.addProduct(keychain);
        cart.addProduct(keychain, 2);

        assertEquals(1, cart.getItems().size());
        assertEquals(3, cart.getItems().get(0).getQuantity());
    }

    @Test
    void totalIsSumOfSubtotals() {
        cart.addProduct(keychain, 2);
        cart.addProduct(tshirt);

        assertEquals(150_000, cart.getTotal());
        assertEquals(3, cart.getTotalQuantity());
    }

    @Test
    void updateQuantityChangesSubtotal() {
        cart.addProduct(keychain);
        cart.updateQuantity("P1", 4);

        assertEquals(100_000, cart.getTotal());
    }

    @Test
    void removeAndClearEmptyTheCart() {
        cart.addProduct(keychain);
        cart.addProduct(tshirt);
        cart.removeProduct("P1");
        assertEquals(1, cart.getItems().size());

        cart.clear();
        assertTrue(cart.isEmpty());
    }

    @Test
    void invalidQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> cart.addProduct(keychain, 0));
        assertThrows(IllegalArgumentException.class, () -> cart.addProduct(keychain, -1));
        assertThrows(IllegalArgumentException.class,
                () -> cart.addProduct(keychain, Cart.max_quantity_per_item + 1));
    }

    @Test
    void unknownProductIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> cart.removeProduct("XX"));
        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity("XX", 2));
    }

    @Test
    void listenerIsNotifiedOnChange() {
        int[] calls = {0};
        cart.addListener(() -> calls[0]++);

        cart.addProduct(keychain);
        cart.updateQuantity("P1", 2);
        cart.removeProduct("P1");

        assertEquals(3, calls[0]);
    }

    private static Product fakeProduct(String id, String name, double price, int stock) {
        return new Product(id, name, price, stock) {
            @Override
            public String getDetailInfo() {
                return "test";
            }
        };
}
}