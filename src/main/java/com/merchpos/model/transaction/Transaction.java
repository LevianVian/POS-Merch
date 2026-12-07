package com.merchpos.model.transaction;

import com.merchpos.model.cart.Cart;
import com.merchpos.model.cart.CartItem;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public class Transaction {

    private static final AtomicInteger SEQUENCE = new AtomicInteger(1);
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String transactionId;
    private final LocalDateTime timestamp;
    private final List<CartItem> items;
    private final double totalAmount;
    private final long amountPaid;
    private final long changeAmount;
    private final String status;

    public Transaction(Cart cart, long amountPaid) {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty. Cannot process transaction.");
        }

        long roundedTotal = Math.round(cart.getTotal());
        if (amountPaid < roundedTotal) {
            throw new IllegalArgumentException("Amount paid is less than the total amount.");
        }

        this.transactionId = String.format("TRX-%04d", SEQUENCE.getAndIncrement());
        this.timestamp = LocalDateTime.now();
        this.items = Collections.unmodifiableList(new ArrayList<>(cart.getItems()));
        this.totalAmount = cart.getTotal();
        this.amountPaid = amountPaid;
        this.changeAmount = amountPaid - roundedTotal;
        this.status = "PAID";
    }

    public String getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(DATE_TIME_FORMATTER);
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public long getAmountPaid() {
        return amountPaid;
    }

    public long getChangeAmount() {
        return changeAmount;
    }

    public String getStatus() {
        return status;
    }

    public String formatReceipt() {
        NumberFormat currency = createCurrencyFormat();
        StringBuilder receipt = new StringBuilder();
        receipt.append("=== MERCH POS TRANSACTION RECEIPT ===\n");
        receipt.append("Transaction ID : ").append(transactionId).append("\n");
        receipt.append("Date & Time    : ").append(getFormattedTimestamp()).append("\n");
        receipt.append("Status         : ").append(status).append("\n");
        receipt.append("------------------------------------\n");

        for (CartItem item : items) {
            receipt.append(item.getProduct().getName())
                    .append(" x").append(item.getQuantity())
                    .append(" = ").append(currency.format(item.getSubtotal()))
                    .append("\n");
        }

        receipt.append("------------------------------------\n");
        receipt.append("Total          : ").append(currency.format(totalAmount)).append("\n");
        receipt.append("Paid           : ").append(currency.format(amountPaid)).append("\n");
        receipt.append("Change         : ").append(currency.format(changeAmount)).append("\n");
        return receipt.toString();
    }

    private static NumberFormat createCurrencyFormat() {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        format.setMaximumFractionDigits(0);
        return format;
    }
}