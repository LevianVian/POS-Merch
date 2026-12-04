package com.merchpos.model.product;

public class TShirt extends Product{
    private String size;

    public TShirt(String id, String name, double price, int stock, String size) {
        super(id, name, price, stock);
        this.size = size;
    }

    @Override
    public String getDetailInfo() {
        return "Size: " + size;
    }
}
