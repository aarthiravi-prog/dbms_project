/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package banksystem;

/**
 *
 * @author aarth
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class BankSystem extends JFrame implements ActionListener {

    Connection con;

    JTextField accField, nameField, balanceField;
    JTable customerTable;
    DefaultTableModel customerModel;

    JTextField txnAccField, amountField;
    JComboBox<String> typeBox;
    JTable txnTable;
    DefaultTableModel txnModel;

    JButton addBtn, updateBtn, deleteBtn, viewBtn;
    JButton depositBtn, withdrawBtn, balanceBtn, txnBtn;

    public BankSystem() {
        setTitle("Bank Management System");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        connectDB();

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Customers", customerPanel());
        tabs.add("Transactions", transactionPanel());

        add(tabs);
        setVisible(true);
    }

    // ================= DB =================
    void connectDB() {
        try {
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/bankdb",
                    "root",
                    "dbms"
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ================= CUSTOMER PANEL =================
    JPanel customerPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Customer Details"));

        accField = new JTextField();
        nameField = new JTextField();
        balanceField = new JTextField();

        form.add(new JLabel("Account No:"));
        form.add(accField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Balance:"));
        form.add(balanceField);

        panel.add(form, BorderLayout.NORTH);

        customerModel = new DefaultTableModel(
                new String[]{"Account No", "Name", "Balance"}, 0);

        customerTable = new JTable(customerModel);
        customerTable.setRowHeight(25);

        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        btnPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

        addBtn = new JButton("Add");
        updateBtn = new JButton("Update");
        deleteBtn = new JButton("Delete");
        viewBtn = new JButton("View All");

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(viewBtn);

        panel.add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        viewBtn.addActionListener(this);

        return panel;
    }

    // ================= TRANSACTION PANEL =================
    JPanel transactionPanel() {

    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // ========= TOP FORM =========
    JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
    form.setBorder(BorderFactory.createTitledBorder("Transaction Details"));

    txnAccField = new JTextField();
    amountField = new JTextField();
    typeBox = new JComboBox<>(new String[]{"Deposit", "Withdraw"});

    form.add(new JLabel("Account No:"));
    form.add(txnAccField);
    form.add(new JLabel("Amount:"));
    form.add(amountField);
    form.add(new JLabel("Type:"));
    form.add(typeBox);

    // ========= TABLE =========
    txnModel = new DefaultTableModel(
            new String[]{"TID", "Account No", "Amount", "Type"}, 0);

    txnTable = new JTable(txnModel);
    txnTable.setRowHeight(25);

    JScrollPane scrollPane = new JScrollPane(txnTable);
    scrollPane.setBorder(BorderFactory.createTitledBorder("Transaction Records"));

    // 🔥 VERY IMPORTANT FIX (prevents overlap)
    scrollPane.setPreferredSize(new Dimension(800, 300));

    // ========= BUTTONS =========
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
    btnPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

    depositBtn = new JButton("Deposit");
    withdrawBtn = new JButton("Withdraw");
    balanceBtn = new JButton("Check Balance");
    txnBtn = new JButton("View Transactions");

    btnPanel.add(depositBtn);
    btnPanel.add(withdrawBtn);
    btnPanel.add(balanceBtn);
    btnPanel.add(txnBtn);

    // ========= ADD LISTENERS =========
    depositBtn.addActionListener(this);
    withdrawBtn.addActionListener(this);
    balanceBtn.addActionListener(this);
    txnBtn.addActionListener(this);

    // ========= ADD TO MAIN PANEL =========
    panel.add(form, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);
    panel.add(btnPanel, BorderLayout.SOUTH);

    return panel;
}

    // ================= ACTIONS =================
    public void actionPerformed(ActionEvent e) {

        try {

            if (e.getSource() == addBtn) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO customers VALUES (?, ?, ?)");
                ps.setInt(1, Integer.parseInt(accField.getText()));
                ps.setString(2, nameField.getText());
                ps.setDouble(3, Double.parseDouble(balanceField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Customer Added");
            }

            if (e.getSource() == updateBtn) {
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE customers SET name=?, balance=? WHERE account_no=?");
                ps.setString(1, nameField.getText());
                ps.setDouble(2, Double.parseDouble(balanceField.getText()));
                ps.setInt(3, Integer.parseInt(accField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Updated");
            }

            if (e.getSource() == deleteBtn) {
                PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM customers WHERE account_no=?");
                ps.setInt(1, Integer.parseInt(accField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Deleted");
            }

            if (e.getSource() == viewBtn) {
                customerModel.setRowCount(0);
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM customers");

                while (rs.next()) {
                    customerModel.addRow(new Object[]{
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getDouble(3)
                    });
                }
            }

            if (e.getSource() == depositBtn) {
                int acc = Integer.parseInt(txnAccField.getText());
                double amt = Double.parseDouble(amountField.getText());

                con.createStatement().executeUpdate(
                        "UPDATE customers SET balance = balance + " + amt + " WHERE account_no=" + acc);

                con.createStatement().executeUpdate(
                        "INSERT INTO transactions(account_no, amount, type) VALUES(" + acc + "," + amt + ",'Deposit')");

                JOptionPane.showMessageDialog(this, "Deposited");
            }

            if (e.getSource() == withdrawBtn) {
                int acc = Integer.parseInt(txnAccField.getText());
                double amt = Double.parseDouble(amountField.getText());

                ResultSet rs = con.createStatement().executeQuery(
                        "SELECT balance FROM customers WHERE account_no=" + acc);

                if (rs.next()) {
                    double bal = rs.getDouble(1);
                    if (bal >= amt) {

                        con.createStatement().executeUpdate(
                                "UPDATE customers SET balance = balance - " + amt + " WHERE account_no=" + acc);

                        con.createStatement().executeUpdate(
                                "INSERT INTO transactions(account_no, amount, type) VALUES(" + acc + "," + amt + ",'Withdraw')");

                        JOptionPane.showMessageDialog(this, "Withdraw Successful");
                    } else {
                        JOptionPane.showMessageDialog(this, "Insufficient Balance");
                    }
                }
            }

            if (e.getSource() == balanceBtn) {
                int acc = Integer.parseInt(txnAccField.getText());

                ResultSet rs = con.createStatement().executeQuery(
                        "SELECT balance FROM customers WHERE account_no=" + acc);

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Balance: " + rs.getDouble(1));
                }
            }

            if (e.getSource() == txnBtn) {
                txnModel.setRowCount(0);

                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM transactions");

                while (rs.next()) {
                    txnModel.addRow(new Object[]{
                            rs.getInt(1),
                            rs.getInt(2),
                            rs.getDouble(3),
                            rs.getString(4)
                    });
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new BankSystem();
    }
}
