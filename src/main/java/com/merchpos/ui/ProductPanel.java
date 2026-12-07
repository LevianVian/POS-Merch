package com.merchpos.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import com.merchpos.model.cart.Cart;
import com.merchpos.model.product.Product;
import com.merchpos.model.product.ProductCatalog;

public class ProductPanel extends JPanel {

    private ProductCatalog catalog;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> categoryFilter;
    private JSpinner qtySpinner;
    private JButton btnAddToCart;
    private final Cart cart;

    public ProductPanel(ProductCatalog catalog, Cart cart) {
        this.catalog = catalog;
        this.cart = cart;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("Filter Kategori:"));

        String[] categories = {"Semua", "Doll Keychain", "T-Shirt", "Stickers Pack", "Tote Bag", "Tumbler"};
        categoryFilter = new JComboBox<>(categories);
        categoryFilter.addActionListener(e -> refreshTable());
        topPanel.add(categoryFilter);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID Produk", "Nama Merchandise", "Harga (Rp)", "Stok", "Detail Spesifikasi"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(tableModel);
        add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        bottomPanel.add(new JLabel("Jumlah:"));
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        bottomPanel.add(qtySpinner);

        btnAddToCart = new JButton("Tambah ke Keranjang");
        btnAddToCart.addActionListener(e -> handleAddToCart());
        bottomPanel.add(btnAddToCart);

        add(bottomPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        String selectedCat = (String) categoryFilter.getSelectedItem();
        for (Product p : catalog.filterByCategory(selectedCat)) {
            Object[] row = {
                p.getId(),
                p.getName(),
                String.format("%,.0f", p.getPrice()),
                p.getStock(),
                p.getDetailInfo()
            };
            tableModel.addRow(row);
        }
    }

    private void handleAddToCart() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String productId = (String) tableModel.getValueAt(selectedRow, 0);
        Product selectedProduct = catalog.getProductById(productId);
        int qty = (Integer) qtySpinner.getValue();

        if (selectedProduct == null) {
            return;
        }

        int quantityInCart = 0;
        for (var item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                quantityInCart = item.getQuantity();
                break;
            }
        }

        if (quantityInCart + qty > selectedProduct.getStock()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Stok tidak mencukupi!",
                    "Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            cart.addProduct(selectedProduct, qty);
            JOptionPane.showMessageDialog(
                    this,
                    qty + "x " + selectedProduct.getName() + " dimasukkan ke keranjang!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
