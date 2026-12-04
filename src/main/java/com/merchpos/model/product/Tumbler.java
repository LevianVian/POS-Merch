package com.merchpos.model.product;

public class Tumbler extends Product{
    private int capacityMl;

    public Tumbler(String id, String name, double price, int stock, int capacityMl) {
        super(id, name, price, stock);
        this.capacityMl = capacityMl;
    }

    @Override
    public String getDetailInfo() {
        return "Capacity: " + capacityMl + " ml";
    }
}
