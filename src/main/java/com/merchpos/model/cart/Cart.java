package com.merchpos.model.cart;

import com.merchpos.model.product.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


// cart belanja: tambah, hapus, ubah jumlah, dan hitung total.

public class Cart {

    public static final int max_quantity_per_item = 99;

    private final Map<String, CartItem> items = new LinkedHashMap<>();
    private final List<Runnable> listeners = new ArrayList<>();

    public void addProduct(Product product) {
        addProduct(product, 1);
    }

    // buat nambahin produk; jika sudah ada di keranjang, jumlahnya yang nambah
    public void addProduct(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        CartItem existing = items.get(product.getId());
        int newQuantity = (existing == null ? 0 : existing.getQuantity()) + quantity;
        validateMaxQuantity(newQuantity);
        items.put(product.getId(), new CartItem(product, newQuantity));
        notifyListeners();
    }

    // mengubah jumlah produk menjadi nilai tertentu. Kalau jumlahnya 0, maka pakai removeProduct() buat menghapus item dari keranjang
    public void updateQuantity(String productId, int quantity) {
        CartItem existing = requireItem(productId);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0. Gunakan Hapus untuk membuang item.");
        }
        validateMaxQuantity(quantity);
        items.put(productId, new CartItem(existing.getProduct(), quantity));
        notifyListeners();
    }

    public void removeProduct(String productId) {
        requireItem(productId);
        items.remove(productId);
        notifyListeners();
    }

    public void clear() {
        if (items.isEmpty()) {
            return;
        }
        items.clear();
        notifyListeners();
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public double getTotal() {
        return items.values().stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public int getTotalQuantity() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    private CartItem requireItem(String productId) {
        CartItem item = items.get(productId);
        if (item == null) {
            throw new IllegalArgumentException("Produk tidak ada di keranjang.");
        }
        return item;
    }

    private void validateMaxQuantity(int quantity) {
        if (quantity > max_quantity_per_item) {
            throw new IllegalArgumentException(
                    "Jumlah maksimal per produk adalah " + max_quantity_per_item + ".");
        }
    }

    private void notifyListeners() {
        listeners.forEach(Runnable::run);
    }
}