package com.merchpos.model.product;

public class StickersPack extends Product{
    private int pieceCount;

    public StickersPack(String id, String name, double price, int stock, int pieceCount) {
        super(id, name, price, stock);
        this.pieceCount = pieceCount;
    }

    @Override
    public String getDetailInfo() {
        return "Quantity: " + pieceCount + " pcs stiker";
    }    
}
