package com.merchpos;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.merchpos.model.cart.Cart;
import com.merchpos.model.cart.CartItem;
import com.merchpos.model.product.ProductCatalog;
import com.merchpos.model.transaction.Transaction;
import com.merchpos.model.transaction.TransactionHistory;
import com.merchpos.ui.CartPanel;
import com.merchpos.ui.PaymentPanel;
import com.merchpos.ui.ProductPanel;
import com.merchpos.ui.TransactionPanel;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Cart cart = new Cart();
            ProductCatalog catalog = new ProductCatalog();
            TransactionHistory transactionHistory = new TransactionHistory();

            ProductPanel productPanel = new ProductPanel(catalog, cart);
            CartPanel cartPanel = new CartPanel(cart);
            PaymentPanel paymentPanel = new PaymentPanel(cart);
            TransactionPanel transactionPanel = new TransactionPanel(transactionHistory);

            CardLayout cardLayout = new CardLayout();
            JPanel screens = new JPanel(cardLayout);

            final List<CartItem> snapshotItems = new ArrayList<>();
            final double[] snapshotTotal = {0.0};
            final long[] lastPaid = {0L};
            final boolean[] inPaymentScreen = {false};

            paymentPanel.setOnPaymentSuccess(paid -> lastPaid[0] = paid);

            cart.addListener(() -> {
                if (!cart.isEmpty()) {
                    snapshotItems.clear();
                    snapshotItems.addAll(cart.getItems());
                    snapshotTotal[0] = cart.getTotal();
                } else if (inPaymentScreen[0] && !snapshotItems.isEmpty()) {
                    long totalRounded = Math.round(snapshotTotal[0]);
                    long paidAmount = lastPaid[0] > 0 ? lastPaid[0] : totalRounded;

                    Cart tempCart = new Cart();
                    for (CartItem item : snapshotItems) {
                        item.getProduct().reduceStock(item.getQuantity());
                        tempCart.addProduct(item.getProduct(), item.getQuantity());
                    }

                    Transaction transaction = new Transaction(tempCart, paidAmount);
                    transactionHistory.addTransaction(transaction);
                    productPanel.refreshTable();

                    snapshotItems.clear();
                    snapshotTotal[0] = 0.0;
                    lastPaid[0] = 0L;
                } else {
                    snapshotItems.clear();
                    snapshotTotal[0] = 0.0;
                    lastPaid[0] = 0L;
                }
            });

            JPanel shopScreen = new JPanel(new BorderLayout(8, 8));
            JPanel shopTopBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
            JButton openTransactionsButton = new JButton("Transactions");
            openTransactionsButton.addActionListener(e -> {
                inPaymentScreen[0] = false;
                cardLayout.show(screens, "transactions");
            });
            shopTopBar.add(openTransactionsButton);

            JPanel shopContent = new JPanel(new GridLayout(1, 2, 8, 8));
            shopContent.add(productPanel);
            shopContent.add(cartPanel);

            shopScreen.add(shopTopBar, BorderLayout.NORTH);
            shopScreen.add(shopContent, BorderLayout.CENTER);

            JPanel paymentScreen = new JPanel(new BorderLayout(8, 8));
            JPanel paymentTopBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            JButton backButton = new JButton("Back to Cart");
            backButton.addActionListener(e -> {
                inPaymentScreen[0] = false;
                cardLayout.show(screens, "shop");
            });
            JButton paymentToTransactionsButton = new JButton("Transactions");
            paymentToTransactionsButton.addActionListener(e -> {
                inPaymentScreen[0] = false;
                cardLayout.show(screens, "transactions");
            });
            paymentTopBar.add(backButton);
            paymentTopBar.add(paymentToTransactionsButton);

            paymentScreen.add(paymentTopBar, BorderLayout.NORTH);
            paymentScreen.add(paymentPanel, BorderLayout.CENTER);

            JPanel transactionScreen = new JPanel(new BorderLayout(8, 8));
            JPanel transactionTopBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            JButton backToShopButton = new JButton("Back to Shop");
            backToShopButton.addActionListener(e -> {
                inPaymentScreen[0] = false;
                cardLayout.show(screens, "shop");
            });
            transactionTopBar.add(backToShopButton);

            transactionScreen.add(transactionTopBar, BorderLayout.NORTH);
            transactionScreen.add(transactionPanel, BorderLayout.CENTER);

            screens.add(shopScreen, "shop");
            screens.add(paymentScreen, "payment");
            screens.add(transactionScreen, "transactions");

            cartPanel.setOnCheckout(() -> {
                inPaymentScreen[0] = true;
                cardLayout.show(screens, "payment");
            });

            cardLayout.show(screens, "shop");

            JFrame frame = new JFrame("POS Merchandise");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(screens);
            frame.setSize(1100, 650);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}