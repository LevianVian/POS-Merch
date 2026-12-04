package com.merchpos.model.product;

public class DollKeychain extends Product{
    private String characterName;

    public DollKeychain(String id, String name, double price, int stock, String characterName) {
        super(id, name, price, stock);
        this.characterName = characterName;
    }

    @Override
    public String getDetailInfo() {
        return "Character: " + characterName;
    }
}
