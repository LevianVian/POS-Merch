package com.merchpos.model.transaction;

import com.merchpos.model.cart.Cart;
import com.merchpos.model.cart.CartItem;

public class TransactionService {

    private final TransactionHistory history;

    public TransactionService(TransactionHistory history) {
        if (history == null) {
            throw new IllegalArgumentException("TransactionHistory cannot be null.");
        }
        this.history = history;
    }

    public Transaction completeTransaction(Cart cart, long amountPaid) {
        Transaction transaction = new Transaction(cart, amountPaid);

        for (CartItem item : cart.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }

        history.addTransaction(transaction);
        cart.clear();
        return transaction;
    }

    public TransactionHistory getHistory() {
        return history;
    }
}