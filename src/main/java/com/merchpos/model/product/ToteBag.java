package com.merchpos.model.product;

public class ToteBag extends Product{
    private String material;

    public ToteBag(String id, String name, double price, int stock, String material) {
        super(id, name, price, stock);
        this.material = material;
    }

    @Override
    public String getDetailInfo() {
        return "Material: " + material;
    }
}
