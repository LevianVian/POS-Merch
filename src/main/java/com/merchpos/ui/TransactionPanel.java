package com.merchpos.ui;

import com.merchpos.model.transaction.Transaction;
import com.merchpos.model.transaction.TransactionHistory;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TransactionPanel extends JPanel {

    private static final String[] COLUMNS = {
            "Transaction ID", "Timestamp", "Total Qty", "Total Amount", "Status"
    };

    private final TransactionHistory history;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextArea receiptArea;
    private final JLabel totalRevenueLabel;
    private final NumberFormat currency = createCurrencyFormat();

    public TransactionPanel(TransactionHistory history) {
        this.history = history;
        this.totalRevenueLabel = new JLabel("Total Revenue: Rp0");

        this.tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        this.table = new JTable(tableModel);
        this.table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.table.setRowHeight(24);
        this.table.getTableHeader().setReorderingAllowed(false);

        this.receiptArea = new JTextArea(12, 30);
        this.receiptArea.setEditable(false);
        this.receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(table),
                createReceiptPanel()
        );
        splitPane.setResizeWeight(0.6);

        add(splitPane, BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedReceipt();
            }
        });

        history.addListener(this::refresh);
        refresh();
    }

    private JPanel createReceiptPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Transaction Receipt"));
        panel.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.add(totalRevenueLabel, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton viewReceiptButton = new JButton("View Receipt Popup");
        viewReceiptButton.addActionListener(e -> openReceiptPopup());
        actions.add(viewReceiptButton);

        bottom.add(actions, BorderLayout.EAST);
        return bottom;
    }

    private void showSelectedReceipt() {
        int row = table.getSelectedRow();
        List<Transaction> list = history.getAllTransactions();
        if (row >= 0 && row < list.size()) {
            receiptArea.setText(list.get(row).formatReceipt());
        } else {
            receiptArea.setText("");
        }
    }

    private void openReceiptPopup() {
        int row = table.getSelectedRow();
        List<Transaction> list = history.getAllTransactions();
        if (row < 0 || row >= list.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a transaction row first.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        JOptionPane.showMessageDialog(
                this,
                list.get(row).formatReceipt(),
                "Transaction Receipt",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public void refresh() {
        int selectedRow = table.getSelectedRow();
        tableModel.setRowCount(0);

        List<Transaction> list = history.getAllTransactions();
        for (Transaction trx : list) {
            int totalQty = trx.getItems().stream()
                    .mapToInt(item -> item.getQuantity())
                    .sum();

            tableModel.addRow(new Object[]{
                    trx.getTransactionId(),
                    trx.getFormattedTimestamp(),
                    totalQty,
                    currency.format(trx.getTotalAmount()),
                    trx.getStatus()
            });
        }

        totalRevenueLabel.setText("Total Revenue: " + currency.format(history.getTotalRevenue()));

        if (!list.isEmpty()) {
            int targetRow = (selectedRow >= 0 && selectedRow < list.size())
                    ? selectedRow
                    : list.size() - 1;
            table.setRowSelectionInterval(targetRow, targetRow);
            receiptArea.setText(list.get(targetRow).formatReceipt());
        } else {
            receiptArea.setText("");
        }
    }

    private static NumberFormat createCurrencyFormat() {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        format.setMaximumFractionDigits(0);
        return format;
    }
}