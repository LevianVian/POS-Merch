package com.merchpos.ui;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.LongConsumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.merchpos.model.cart.Cart;
import com.merchpos.model.cart.CartItem;

public class PaymentPanel extends JPanel {

    private final Cart cart;
    private final JLabel totalLabel;
    private final JTextField paymentField;
    private final JLabel changeLabel;
    private LongConsumer onPaymentSuccess;

    public PaymentPanel(Cart cart) {
        this.cart = cart;

        totalLabel = new JLabel();
        paymentField = new JTextField(18);
        changeLabel = new JLabel("Rp0");

        buildLayout();

        cart.addListener(this::refreshTotal);
        refreshTotal();
    }

    public void setOnPaymentSuccess(LongConsumer onPaymentSuccess) {
        this.onPaymentSuccess = onPaymentSuccess;
    }

    private void buildLayout() {
        setLayout(new GridBagLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Pembayaran Tunai"));
        form.setPreferredSize(new Dimension(480, 230));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Total belanja:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(totalLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Uang diterima (Rp):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(paymentField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(new JLabel("Masukkan angka tanpa titik atau koma."), gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Kembalian:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(changeLabel, gbc);

        JButton payButton = new JButton("Bayar");
        payButton.addActionListener(e -> processPayment());

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        form.add(payButton, gbc);

        add(form);
    }

    private void refreshTotal() {
        totalLabel.setText(createCurrencyFormat().format(cart.getTotal()));
    }

    private void processPayment() {
        if (cart.isEmpty()) {
            showWarning("Keranjang masih kosong.");
            return;
        }

        String input = paymentField.getText().trim();

        if (!input.matches("\\d+")) {
            showWarning("Masukkan nominal berupa angka saja, tanpa titik atau koma.");
            return;
        }

        long paid;
        try {
            paid = Long.parseLong(input);
        } catch (NumberFormatException ex) {
            showWarning("Nominal terlalu besar.");
            return;
        }

        long total = Math.round(cart.getTotal());

        if (paid < total) {
            showWarning("Uang yang diterima masih kurang.");
            return;
        }

        long change = paid - total;
        NumberFormat currency = createCurrencyFormat();

        changeLabel.setText(currency.format(change));

        StringBuilder receipt = new StringBuilder("PEMBAYARAN BERHASIL\n\n");

        for (CartItem item : cart.getItems()) {
            receipt.append(item.getProduct().getName())
                    .append(" x")
                    .append(item.getQuantity())
                    .append(" = ")
                    .append(currency.format(item.getSubtotal()))
                    .append("\n");
        }

        receipt.append("\nTotal: ").append(currency.format(total))
                .append("\nDibayar: ").append(currency.format(paid))
                .append("\nKembalian: ").append(currency.format(change));

        JOptionPane.showMessageDialog(
                this,
                receipt.toString(),
                "Struk Pembayaran",
                JOptionPane.INFORMATION_MESSAGE
        );

        if (onPaymentSuccess != null) {
            onPaymentSuccess.accept(paid);
        }

        cart.clear();
        paymentField.setText("");
        changeLabel.setText("Rp0");
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private NumberFormat createCurrencyFormat() {
        NumberFormat format =
                NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        format.setMaximumFractionDigits(0);
        return format;
    }
}