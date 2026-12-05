package com.merchpos.model.cart;

import com.merchpos.model.product.Product;

public final class CartItem {

    private final Product product;
    private final int quantity;

    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    // harga satuan dikali jumlah barangnya
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}