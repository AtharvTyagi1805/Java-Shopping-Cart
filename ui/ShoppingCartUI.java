package ui;

import model.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class ShoppingCartUI extends JFrame {
    private ShoppingCart cart = new ShoppingCart();
    private DefaultListModel<Product> productListModel = new DefaultListModel<>();
    private JList<Product> productList;
    private JTable cartTable;
    private CartTableModel cartTableModel;
    private JLabel totalLabel;

    public ShoppingCartUI() {
        super("Shopping Cart");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        initLookAndFeel();
        initProducts();
        initComponents();
    }

    private void initLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {}
    }

    private void initProducts() {
        productListModel.addElement(new Product("P001", "Wireless Headphones", 59.99));
        productListModel.addElement(new Product("P002", "Smartphone Stand", 19.49));
        productListModel.addElement(new Product("P003", "Bluetooth Speaker", 29.95));
        productListModel.addElement(new Product("P004", "USB-C Charger", 24.99));
        productListModel.addElement(new Product("P005", "Gaming Mouse", 34.75));
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10,10,10,10));

        productList = new JList<>(productListModel);
        productList.setCellRenderer(new ProductCellRenderer());
        JScrollPane listScroll = new JScrollPane(productList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Products"));
        mainPanel.add(listScroll, BorderLayout.WEST);

        cartTableModel = new CartTableModel(cart);
        cartTable = new JTable(cartTableModel);
        cartTable.setRowHeight(30);
        cartTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(new JTextField()));
        JScrollPane tableScroll = new JScrollPane(cartTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));
        mainPanel.add(tableScroll, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

        JButton addToCartBtn = new JButton("Add to Cart");
        addToCartBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addToCartBtn.addActionListener(e -> {
            Product selected = productList.getSelectedValue();
            if (selected != null) {
                cart.addProduct(selected);
                refreshCart();
            }
        });

        totalLabel = new JLabel("Total: ₹0.00");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton checkoutBtn = new JButton("Checkout");
        checkoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkoutBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Total payment: ₹" + String.format("%.2f", cart.getGrandTotal()),
                    "Checkout", JOptionPane.INFORMATION_MESSAGE);
            cart.clear();
            refreshCart();
        });

        controlPanel.add(addToCartBtn);
        controlPanel.add(Box.createRigidArea(new Dimension(0,20)));
        controlPanel.add(totalLabel);
        controlPanel.add(Box.createRigidArea(new Dimension(0,20)));
        controlPanel.add(checkoutBtn);

        mainPanel.add(controlPanel, BorderLayout.EAST);

        JButton removeBtn = new JButton("Remove Selected");
        removeBtn.addActionListener(e -> {
            int sel = cartTable.getSelectedRow();
            if (sel >= 0) {
                String pid = (String) cartTableModel.getValueAt(sel, 0);
                cart.removeProduct(pid);
                refreshCart();
            }
        });
        mainPanel.add(removeBtn, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void refreshCart() {
        cartTableModel.fireTableDataChanged();
        totalLabel.setText("Total: ₹" + String.format("%.2f", cart.getGrandTotal()));
    }

    private static class ProductCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            Product p = (Product) value;
            JLabel label = (JLabel) super.getListCellRendererComponent(list, p.toString(), index, isSelected, cellHasFocus);
            label.setBorder(new EmptyBorder(5,5,5,5));
            return label;
        }
    }

    private static class CartTableModel extends AbstractTableModel {
        private String[] cols = {"ID","Name","Qty","Unit Price","Total"};
        private ShoppingCart cart;

        public CartTableModel(ShoppingCart cart) { this.cart = cart; }
        public int getRowCount() { return cart.getItems().size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int col) { return cols[col]; }
        public boolean isCellEditable(int row, int col) { return col==2; }

        public Object getValueAt(int row, int col) {
            CartItem item = new ArrayList<>(cart.getItems()).get(row);
            switch(col) {
                case 0: return item.getProduct().getId();
                case 1: return item.getProduct().getName();
                case 2: return item.getQuantity();
                case 3: return String.format("₹%.2f", item.getProduct().getPrice());
                case 4: return String.format("₹%.2f", item.getTotalPrice());
                default: return null;
            }
        }
        public void setValueAt(Object aValue, int row, int col) {
            if (col==2) {
                try {
                    int qty = Integer.parseInt(aValue.toString());
                    CartItem item = new ArrayList<>(cart.getItems()).get(row);
                    cart.updateQuantity(item.getProduct().getId(), qty);
                    fireTableRowsUpdated(row, row);
                } catch (NumberFormatException ex) { }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ShoppingCartUI().setVisible(true));
    }
}

