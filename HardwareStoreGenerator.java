
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HardwareStoreGenerator extends JFrame {

    CardLayout card = new CardLayout();
    JPanel mainPanel = new JPanel(card);

    DefaultTableModel productModel;
    DefaultTableModel cartModel;

    JTable productTable, cartTable, adminTable;
    JLabel totalLabel, stockSummary;

    HardwareStoreGenerator() {
        setTitle("Hardware Store Generator");
        setSize(1150, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        productModel = new DefaultTableModel(
            new String[]{"Product", "Category", "Price", "Stock", "Sold"},
            0
        );

        cartModel = new DefaultTableModel(
            new String[]{"Product", "Price", "Quantity", "Amount"},
            0
        );

        addProducts();

        mainPanel.add(loginPage(), "login");
        mainPanel.add(userPage(), "user");
        mainPanel.add(adminPage(), "admin");

        add(mainPanel);
        card.show(mainPanel, "login");
    }

    void addProducts() {
        productModel.addRow(new Object[]{"Cement Bag", "Cement", 450.0, 100, 0});
        productModel.addRow(new Object[]{"Premium Cement", "Cement", 520.0, 80, 0});
        productModel.addRow(new Object[]{"Steel Rod", "Steel", 750.0, 150, 0});
        productModel.addRow(new Object[]{"TMT Steel Rod", "Steel", 850.0, 90, 0});
        productModel.addRow(new Object[]{"Paint Bucket", "Paint", 850.0, 50, 0});
        productModel.addRow(new Object[]{"Economy Paint", "Paint", 600.0, 70, 0});
        productModel.addRow(new Object[]{"Tiles Box", "Tiles", 650.0, 120, 0});
        productModel.addRow(new Object[]{"Ceramic Tiles", "Tiles", 550.0, 100, 0});
        productModel.addRow(new Object[]{"PVC Pipe", "Pipes", 250.0, 200, 0});
        productModel.addRow(new Object[]{"CPVC Pipe", "Pipes", 350.0, 100, 0});
        productModel.addRow(new Object[]{"Bricks (100)", "Bricks", 900.0, 60, 0});
    }

    JLabel heading(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 24));
        label.setForeground(Color.WHITE);
        label.setBackground(new Color(35, 55, 80));
        label.setOpaque(true);
        label.setPreferredSize(new Dimension(900, 60));
        return label;
    }

    // LOGIN PAGE
    JPanel loginPage() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(30, 45, 65));

        JPanel box = new JPanel(new GridLayout(6, 1, 10, 12));
        box.setPreferredSize(new Dimension(400, 350));
        box.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("HARDWARE STORE", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel("USER / ADMIN LOGIN", JLabel.CENTER);

        JTextField username = new JTextField();
        username.setBorder(BorderFactory.createTitledBorder("Username"));

        JPasswordField password = new JPasswordField();
        password.setBorder(BorderFactory.createTitledBorder("Password"));

        JButton userLogin = new JButton("USER LOGIN");
        JButton adminLogin = new JButton("ADMIN LOGIN");

        box.add(title);
        box.add(subtitle);
        box.add(username);
        box.add(password);
        box.add(userLogin);
        box.add(adminLogin);

        userLogin.addActionListener(e -> {
            if (username.getText().equals("user") &&
                new String(password.getPassword()).equals("1234")) {

                card.show(mainPanel, "user");
                refreshUserTable();

            } else {
                JOptionPane.showMessageDialog(this, "Invalid user login!");
            }
        });

        adminLogin.addActionListener(e -> {
            if (username.getText().equals("admin") &&
                new String(password.getPassword()).equals("admin123")) {

                card.show(mainPanel, "admin");
                updateStockSummary();

            } else {
                JOptionPane.showMessageDialog(this, "Invalid admin login!");
            }
        });

        panel.add(box);
        return panel;
    }

    // USER PAGE
    JPanel userPage() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(heading("USER DASHBOARD - HARDWARE STORE"),
            BorderLayout.NORTH);

        productTable = new JTable(productModel);
        productTable.setRowHeight(28);

        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(28);

        JPanel productPanel = new JPanel(new BorderLayout());
        productPanel.add(new JLabel(" AVAILABLE PRODUCTS AND STOCK"),
            BorderLayout.NORTH);
        productPanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.add(new JLabel(" SHOPPING CART"), BorderLayout.NORTH);
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT, productPanel, cartPanel);
        split.setDividerLocation(550);

        panel.add(split, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout());

        JTextField quantityField = new JTextField("1", 4);

        JButton add = new JButton("Add to Cart");
        JButton edit = new JButton("Edit Quantity");
        JButton remove = new JButton("Remove");
        JButton alternative = new JButton("Alternative Products");
        JButton budget = new JButton("Construction Budget");
        JButton bill = new JButton("Generate Bill");
        JButton clear = new JButton("Clear Cart");
        JButton logout = new JButton("Logout");

        totalLabel = new JLabel("Cart Total: Rs. 0.00");

        bottom.add(new JLabel("Quantity:"));
        bottom.add(quantityField);
        bottom.add(add);
        bottom.add(edit);
        bottom.add(remove);
        bottom.add(alternative);
        bottom.add(budget);
        bottom.add(bill);
        bottom.add(clear);
        bottom.add(totalLabel);
        bottom.add(logout);

        panel.add(bottom, BorderLayout.SOUTH);

        add.addActionListener(e -> {
            int row = productTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a product!");
                return;
            }

            try {
                int qty = Integer.parseInt(quantityField.getText());

                if (qty <= 0) throw new NumberFormatException();

                String name = productModel.getValueAt(row, 0).toString();
                double price = Double.parseDouble(
                    productModel.getValueAt(row, 2).toString());

                int stock = Integer.parseInt(
                    productModel.getValueAt(row, 3).toString());

                int existing = findCartProduct(name);

                int oldQty = existing >= 0
                    ? Integer.parseInt(cartModel.getValueAt(existing, 2).toString())
                    : 0;

                if (qty + oldQty > stock) {
                    JOptionPane.showMessageDialog(this,
                        "Insufficient Stock!\nAvailable Stock: " + stock);
                    return;
                }

                int newQty = qty + oldQty;

                if (existing >= 0) {
                    cartModel.setValueAt(newQty, existing, 2);
                    cartModel.setValueAt(price * newQty, existing, 3);
                } else {
                    cartModel.addRow(new Object[]{
                        name, price, qty, price * qty
                    });
                }

                updateTotal();

                JOptionPane.showMessageDialog(this,
                    "Product added to cart!");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Enter a valid quantity!");
            }
        });

        edit.addActionListener(e -> {
            int row = cartTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                    "Select a cart item!");
                return;
            }

            String input = JOptionPane.showInputDialog(
                this, "Enter new quantity:");

            if (input == null) return;

            try {
                int qty = Integer.parseInt(input);

                if (qty <= 0) throw new NumberFormatException();

                String name = cartModel.getValueAt(row, 0).toString();

                int productRow = findProduct(name);

                int stock = Integer.parseInt(
                    productModel.getValueAt(productRow, 3).toString());

                if (qty > stock) {
                    JOptionPane.showMessageDialog(this,
                        "Available stock: " + stock);
                    return;
                }

                double price = Double.parseDouble(
                    cartModel.getValueAt(row, 1).toString());

                cartModel.setValueAt(qty, row, 2);
                cartModel.setValueAt(price * qty, row, 3);

                updateTotal();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Enter a valid quantity!");
            }
        });

        remove.addActionListener(e -> {
            int row = cartTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                    "Select an item!");
                return;
            }

            cartModel.removeRow(row);
            updateTotal();
        });

        alternative.addActionListener(e -> showAlternatives());

        budget.addActionListener(e -> constructionBudgetPredictor());

        bill.addActionListener(e -> generateBill());

        clear.addActionListener(e -> {
            cartModel.setRowCount(0);
            updateTotal();
        });

        logout.addActionListener(e -> {
            cartModel.setRowCount(0);
            updateTotal();
            card.show(mainPanel, "login");
        });

        return panel;
    }

    int findCartProduct(String name) {
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if (cartModel.getValueAt(i, 0).toString().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    int findProduct(String name) {
        for (int i = 0; i < productModel.getRowCount(); i++) {
            if (productModel.getValueAt(i, 0).toString().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    void refreshUserTable() {
        if (productTable != null) productTable.repaint();
        updateTotal();
    }

    void updateTotal() {
        double total = 0;

        for (int i = 0; i < cartModel.getRowCount(); i++) {
            total += Double.parseDouble(
                cartModel.getValueAt(i, 3).toString());
        }

        totalLabel.setText(String.format(
            "Cart Total: Rs. %.2f", total));
    }

    // ALTERNATIVE PRODUCTS
    void showAlternatives() {
        int row = productTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Select a product first!");
            return;
        }

        String selectedName =
            productModel.getValueAt(row, 0).toString();

        String category =
            productModel.getValueAt(row, 1).toString();

        java.util.ArrayList<String> choices =
            new java.util.ArrayList<>();

        for (int i = 0; i < productModel.getRowCount(); i++) {
            String name = productModel.getValueAt(i, 0).toString();
            String cat = productModel.getValueAt(i, 1).toString();

            if (cat.equals(category) && !name.equals(selectedName)) {
                choices.add(name + " - Rs. " +
                    productModel.getValueAt(i, 2));
            }
        }

        if (choices.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No alternatives available!");
            return;
        }

        String choice = (String) JOptionPane.showInputDialog(
            this,
            "Select an alternative product:",
            "Alternative Products",
            JOptionPane.QUESTION_MESSAGE,
            null,
            choices.toArray(),
            choices.get(0));

        if (choice == null) return;

        String alternativeName = choice.split(" - Rs. ")[0];

        int productRow = findProduct(alternativeName);

        if (productRow >= 0) {
            productTable.setRowSelectionInterval(productRow, productRow);

            int answer = JOptionPane.showConfirmDialog(
                this,
                "Add " + alternativeName + " to cart?",
                "Alternative Product",
                JOptionPane.YES_NO_OPTION);

            if (answer == JOptionPane.YES_OPTION) {
                int stock = Integer.parseInt(
                    productModel.getValueAt(productRow, 3).toString());

                if (stock <= 0) {
                    JOptionPane.showMessageDialog(this,
                        "This alternative is out of stock!");
                    return;
                }

                double price = Double.parseDouble(
                    productModel.getValueAt(productRow, 2).toString());

                int existing = findCartProduct(alternativeName);

                if (existing >= 0) {
                    int oldQty = Integer.parseInt(
                        cartModel.getValueAt(existing, 2).toString());

                    if (oldQty + 1 > stock) {
                        JOptionPane.showMessageDialog(this,
                            "Insufficient stock!");
                        return;
                    }

                    cartModel.setValueAt(oldQty + 1, existing, 2);
                    cartModel.setValueAt(price * (oldQty + 1), existing, 3);

                } else {
                    cartModel.addRow(new Object[]{
                        alternativeName, price, 1, price
                    });
                }

                updateTotal();
            }
        }
    }

    // CONSTRUCTION BUDGET PREDICTOR
    void constructionBudgetPredictor() {
        JTextField areaField = new JTextField();

        String[] floors = {
            "1 Floor", "2 Floors", "3 Floors"
        };

        String[] quality = {
            "Basic - Rs. 1400 / sq.ft",
            "Standard - Rs. 1800 / sq.ft",
            "Premium - Rs. 2500 / sq.ft"
        };

        JComboBox<String> floorBox = new JComboBox<>(floors);
        JComboBox<String> qualityBox = new JComboBox<>(quality);

        Object[] fields = {
            "Construction Area (sq.ft):", areaField,
            "Number of Floors:", floorBox,
            "Construction Quality:", qualityBox
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Construction Budget Predictor",
            JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        try {
            double area = Double.parseDouble(areaField.getText());

            if (area <= 0) throw new NumberFormatException();

            int floorCount = floorBox.getSelectedIndex() + 1;

            double rate = 1400;

            if (qualityBox.getSelectedIndex() == 1) rate = 1800;
            if (qualityBox.getSelectedIndex() == 2) rate = 2500;

            double totalArea = area * floorCount;
            double budget = totalArea * rate;

            JOptionPane.showMessageDialog(this,
                "CONSTRUCTION BUDGET REPORT\n\n"
                + "Area: " + area + " sq.ft\n"
                + "Floors: " + floorCount
                + "\nTotal Area: " + totalArea + " sq.ft"
                + "\nRate: Rs. " + rate
                + "\n\nEstimated Budget: Rs. "
                + String.format("%.2f", budget)
                + "\n\nApproximate demo estimate only.");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid area!");
        }
    }

    // GENERATE SEPARATE BILL AND UPDATE STOCK
    void generateBill() {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                "Your cart is empty!");
            return;
        }

        // Verify stock before billing
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String name = cartModel.getValueAt(i, 0).toString();
            int qty = Integer.parseInt(
                cartModel.getValueAt(i, 2).toString());

            int productRow = findProduct(name);

            if (productRow < 0) {
                JOptionPane.showMessageDialog(this,
                    "Product no longer exists: " + name);
                return;
            }

            int stock = Integer.parseInt(
                productModel.getValueAt(productRow, 3).toString());

            if (qty > stock) {
                JOptionPane.showMessageDialog(this,
                    "Insufficient stock for " + name);
                return;
            }
        }

        double subtotal = 0;

        StringBuilder bill = new StringBuilder();

        bill.append("             HARDWARE STORE\n");
        bill.append("             CUSTOMER INVOICE\n");
        bill.append("------------------------------------------\n");
        bill.append("Date: ").append(
            LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")))
            .append("\n");

        bill.append("------------------------------------------\n");
        bill.append(String.format("%-18s %5s %10s\n",
            "Product", "Qty", "Amount"));
        bill.append("------------------------------------------\n");

        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String name = cartModel.getValueAt(i, 0).toString();

            int qty = Integer.parseInt(
                cartModel.getValueAt(i, 2).toString());

            double amount = Double.parseDouble(
                cartModel.getValueAt(i, 3).toString());

            subtotal += amount;

            bill.append(String.format("%-18s %5d %10.2f\n",
                name, qty, amount));
        }

        double discount = 0;

        if (subtotal >= 10000) discount = subtotal * 0.10;
        else if (subtotal >= 5000) discount = subtotal * 0.07;
        else if (subtotal >= 2000) discount = subtotal * 0.05;

        double afterDiscount = subtotal - discount;
        double gst = afterDiscount * 0.05;
        double finalAmount = afterDiscount + gst;

        bill.append("------------------------------------------\n");
        bill.append(String.format("Subtotal:       Rs. %.2f\n", subtotal));
        bill.append(String.format("Discount:       Rs. %.2f\n", discount));
        bill.append(String.format("GST (5%%):       Rs. %.2f\n", gst));
        bill.append("------------------------------------------\n");
        bill.append(String.format("FINAL AMOUNT:   Rs. %.2f\n", finalAmount));
        bill.append("------------------------------------------\n");
        bill.append("          Thank You!");

        // Save bill to file
        try {
            String filename = "Bill_" +
                LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                + ".txt";

            PrintWriter writer = new PrintWriter(
                new FileWriter(filename));

            writer.print(bill.toString());
            writer.close();

            JOptionPane.showMessageDialog(this,
                "Bill saved successfully!\nFile: " + filename);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Bill file could not be saved.");
        }

        // Reduce stock and increase sold count
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String name = cartModel.getValueAt(i, 0).toString();

            int qty = Integer.parseInt(
                cartModel.getValueAt(i, 2).toString());

            int row = findProduct(name);

            int stock = Integer.parseInt(
                productModel.getValueAt(row, 3).toString());

            int sold = Integer.parseInt(
                productModel.getValueAt(row, 4).toString());

            productModel.setValueAt(stock - qty, row, 3);
            productModel.setValueAt(sold + qty, row, 4);
        }

        JTextArea billArea = new JTextArea(bill.toString());
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        billArea.setEditable(false);

        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(billArea),
            "Customer Invoice",
            JOptionPane.INFORMATION_MESSAGE);

        cartModel.setRowCount(0);
        updateTotal();
        updateStockSummary();
    }

    // ADMIN PAGE
    JPanel adminPage() {
        JPanel panel = new JPanel(new BorderLayout());

        panel.add(heading("ADMIN DASHBOARD - STOCK MANAGEMENT"),
            BorderLayout.NORTH);

        adminTable = new JTable(productModel);
        adminTable.setRowHeight(30);

        JPanel buttons = new JPanel();

        JButton add = new JButton("Add Product");
        JButton edit = new JButton("Edit Product");
        JButton delete = new JButton("Delete Product");
        JButton stock = new JButton("Refresh Stock");
        JButton logout = new JButton("Logout");

        stockSummary = new JLabel("Stock Summary");
        stockSummary.setFont(new Font("Arial", Font.BOLD, 15));

        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(stock);
        buttons.add(logout);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(stockSummary, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);

        add.addActionListener(e -> {
            JTextField name = new JTextField();
            JTextField category = new JTextField();
            JTextField price = new JTextField();
            JTextField quantity = new JTextField();

            Object[] fields = {
                "Product Name:", name,
                "Category:", category,
                "Price:", price,
                "Available Stock:", quantity
            };

            int result = JOptionPane.showConfirmDialog(
                this, fields, "Add New Product",
                JOptionPane.OK_CANCEL_OPTION);

            if (result == JOptionPane.OK_OPTION) {
                try {
                    String n = name.getText().trim();
                    String c = category.getText().trim();
                    double p = Double.parseDouble(price.getText());
                    int q = Integer.parseInt(quantity.getText());

                    if (n.isEmpty() || c.isEmpty() || p <= 0 || q < 0)
                        throw new IllegalArgumentException();

                    productModel.addRow(new Object[]{n, c, p, q, 0});
                    updateStockSummary();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                        "Enter valid product details!");
                }
            }
        });

        edit.addActionListener(e -> {
            int row = adminTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                    "Select a product!");
                return;
            }

            JTextField name = new JTextField(
                productModel.getValueAt(row, 0).toString());

            JTextField category = new JTextField(
                productModel.getValueAt(row, 1).toString());

            JTextField price = new JTextField(
                productModel.getValueAt(row, 2).toString());

            JTextField quantity = new JTextField(
                productModel.getValueAt(row, 3).toString());

            Object[] fields = {
                "Product Name:", name,
                "Category:", category,
                "Price:", price,
                "Available Stock:", quantity
            };

            int result = JOptionPane.showConfirmDialog(
                this, fields, "Edit Product",
                JOptionPane.OK_CANCEL_OPTION);

            if (result == JOptionPane.OK_OPTION) {
                try {
                    String n = name.getText().trim();
                    String c = category.getText().trim();
                    double p = Double.parseDouble(price.getText());
                    int q = Integer.parseInt(quantity.getText());

                    if (n.isEmpty() || c.isEmpty() || p <= 0 || q < 0)
                        throw new IllegalArgumentException();

                    productModel.setValueAt(n, row, 0);
                    productModel.setValueAt(c, row, 1);
                    productModel.setValueAt(p, row, 2);
                    productModel.setValueAt(q, row, 3);

                    updateStockSummary();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                        "Enter valid product details!");
                }
            }
        });

        delete.addActionListener(e -> {
            int row = adminTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                    "Select a product!");
                return;
            }

            productModel.removeRow(row);
            updateStockSummary();
        });

        stock.addActionListener(e -> updateStockSummary());

        logout.addActionListener(e ->
            card.show(mainPanel, "login"));

        panel.add(new JScrollPane(adminTable), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ADMIN STOCK SUMMARY
    void updateStockSummary() {
        int totalStock = 0;
        int totalSold = 0;

        for (int i = 0; i < productModel.getRowCount(); i++) {
            totalStock += Integer.parseInt(
                productModel.getValueAt(i, 3).toString());

            totalSold += Integer.parseInt(
                productModel.getValueAt(i, 4).toString());
        }

        if (stockSummary != null) {
            stockSummary.setText(
                "  Remaining Stock: " + totalStock
                + " units  |  Total Sold: " + totalSold + " units"
                + "  |  Products: " + productModel.getRowCount());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HardwareStoreGenerator().setVisible(true);
        });
    }
}
