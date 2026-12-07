package com.merchpos.model.product;

import java.util.ArrayList;
import java.util.List;

public class ProductCatalog {
    private List<Product> productList;

    public ProductCatalog() {
        this.productList = new ArrayList<>();
        loadInitialProducts();
    }

    private void loadInitialProducts() {
        productList.add(new DollKeychain("PRD-001", "Mascot Keychain", 35000, 20, "Cat Plush"));
        productList.add(new TShirt("PRD-002", "Oversize T-Shirt", 120000, 15, "XL"));
        productList.add(new StickersPack("PRD-003", "Aesthetic Sticker Pack", 25000, 50, 10));
        productList.add(new ToteBag("PRD-004", "Vintage Canvas Tote Bag", 65000, 30, "Premium Canvas"));
        productList.add(new Tumbler("PRD-005", "Stainless Steel Tumbler", 95000, 12, 500));
    }

    public List<Product> getAllProducts() {
        return productList;
    }

    public Product getProductById(String id) {
        for (Product p : productList) {
            if (p.getId().equalsIgnoreCase(id)) return p;
        }
        return null;
    }

    public List<Product> filterByCategory(String category) {
        if (category.equals("All") || category.equals("Semua")) return productList;
        List<Product> filtered = new ArrayList<>();
        for (Product p : productList) {
            if (category.equals("Doll Keychain") && p instanceof DollKeychain) filtered.add(p);
            else if (category.equals("T-Shirt") && p instanceof TShirt) filtered.add(p);
            else if (category.equals("Stickers Pack") && p instanceof StickersPack) filtered.add(p);
            else if (category.equals("Tote Bag") && p instanceof ToteBag) filtered.add(p);
            else if (category.equals("Tumbler") && p instanceof Tumbler) filtered.add(p);
        }
        return filtered;
    }
}
