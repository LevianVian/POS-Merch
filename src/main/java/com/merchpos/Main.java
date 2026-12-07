package com.merchpos;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.merchpos.model.cart.Cart;
import com.merchpos.model.product.ProductCatalog;
import com.merchpos.ui.CartPanel;
import com.merchpos.ui.PaymentPanel;
import com.merchpos.ui.ProductPanel;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Cart cart = new Cart();
            ProductCatalog catalog = new ProductCatalog();

            ProductPanel productPanel = new ProductPanel(catalog, cart);
            CartPanel cartPanel = new CartPanel(cart);
            PaymentPanel paymentPanel = new PaymentPanel(cart);

            CardLayout cardLayout = new CardLayout();
            JPanel screens = new JPanel(cardLayout);

            JPanel shopScreen = new JPanel(new GridLayout(1, 2, 8, 8));
            shopScreen.add(productPanel);
            shopScreen.add(cartPanel);

            JPanel paymentScreen = new JPanel(new BorderLayout(8, 8));
            JButton backButton = new JButton("Kembali ke keranjang");
            backButton.addActionListener(
                    e -> cardLayout.show(screens, "shop")
            );

            paymentScreen.add(backButton, BorderLayout.NORTH);
            paymentScreen.add(paymentPanel, BorderLayout.CENTER);

            screens.add(shopScreen, "shop");
            screens.add(paymentScreen, "payment");

            cartPanel.setOnCheckout(
                    () -> cardLayout.show(screens, "payment")
            );

            JFrame frame = new JFrame("POS Merchandise");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(screens);
            frame.setSize(1100, 650);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}