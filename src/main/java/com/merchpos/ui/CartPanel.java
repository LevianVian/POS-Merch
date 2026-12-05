package com.merchpos.ui;

import com.merchpos.model.cart.Cart;
import com.merchpos.model.cart.CartItem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

//  Tampilan keranjang, yang fungsinya nampilin isi dari item dan meneruskan
//  aksi pengguna ke Cart
public class CartPanel extends JPanel {

    private static final String[] COLUMNS = {"Produk", "Harga", "Qty", "Subtotal"};

    private final Cart cart;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel totalLabel = new JLabel("Total: Rp0", SwingConstants.RIGHT);
    private final NumberFormat currency = createCurrencyFormat();

    private Runnable onCheckout = () -> { };

    public CartPanel(Cart cart) {
        this.cart = cart;
        this.tableModel = createTableModel();
        this.table = createTable();

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        cart.addListener(this::refresh);
        refresh();
    }

    public void setOnCheckout(Runnable onCheckout) {
        this.onCheckout = onCheckout;
    }

    //buat komponen tabel dan modelnya
    private DefaultTableModel createTableModel() {
        return new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable() {
        JTable newTable = new JTable(tableModel);
        newTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        newTable.setRowHeight(26);
        newTable.getTableHeader().setReorderingAllowed(false);
        return newTable;
    }

    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(8, 8));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.add(createButton("+", e -> changeSelectedQuantity(1)));
        actions.add(createButton("-", e -> changeSelectedQuantity(-1)));
        actions.add(createButton("Hapus", e -> removeSelected()));
        actions.add(createButton("Kosongkan", e -> cart.clear()));

        JPanel checkout = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        checkout.add(totalLabel);
        checkout.add(createButton("Checkout", e -> checkout()));

        bottom.add(actions, BorderLayout.WEST);
        bottom.add(checkout, BorderLayout.EAST);
        return bottom;
    }

    private JButton createButton(String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        return button;
    }

    //user action untuk ngubah jumlah produk di keranjang. Kalau jumlahnya 0, maka item dihapus dari keranjang
    private void changeSelectedQuantity(int delta) {
        CartItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        try {
            int newQuantity = item.getQuantity() + delta;
            if (newQuantity <= 0) {
                cart.removeProduct(item.getProduct().getId());
            } else {
                cart.updateQuantity(item.getProduct().getId(), newQuantity);
            }
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        }
    }

    private void removeSelected() {
        CartItem item = getSelectedItem();
        if (item != null) {
            cart.removeProduct(item.getProduct().getId());
        }
    }

    private void checkout() {
        if (cart.isEmpty()) {
            showWarning("Keranjang masih kosong.");
            return;
        }
        onCheckout.run();
    }

    private CartItem getSelectedItem() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showWarning("Pilih item di tabel terlebih dahulu.");
            return null;
        }
        return cart.getItems().get(row);
    }


    private void refresh() {
        int selectedRow = table.getSelectedRow();
        tableModel.setRowCount(0);

        List<CartItem> items = cart.getItems();
        for (CartItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getProduct().getName(),
                    currency.format(item.getProduct().getPrice()),
                    item.getQuantity(),
                    currency.format(item.getSubtotal())
            });
        }
        totalLabel.setText("Total: " + currency.format(cart.getTotal()));

        if (selectedRow >= 0 && selectedRow < items.size()) {
            table.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private static NumberFormat createCurrencyFormat() {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        format.setMaximumFractionDigits(0);
        return format;
    }
}