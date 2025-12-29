import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;

// Main Application Class
public class ElectricityBillingSystem extends JFrame {
    private JTabbedPane tabbedPane;
    private DatabaseManager dbManager;
    
    public ElectricityBillingSystem() {
        dbManager = new DatabaseManager();
        setTitle("Electricity Billing System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        
        // Add tabs
        tabbedPane.addTab("Dashboard", new DashboardPanel(dbManager));
        tabbedPane.addTab("Customers", new CustomerPanel(dbManager));
        tabbedPane.addTab("Billing", new BillingPanel(dbManager));
        tabbedPane.addTab("Reports", new ReportPanel(dbManager));
        
        add(tabbedPane);
        setVisible(true);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ElectricityBillingSystem());
    }
}

// Database Manager Class
class DatabaseManager {
    private ArrayList<Customer> customers;
    private ArrayList<Bill> bills;
    private int nextCustomerId = 1001;
    private int nextBillId = 1;
    
    public DatabaseManager() {
        customers = new ArrayList<>();
        bills = new ArrayList<>();
        loadSampleData();
    }
    
    private void loadSampleData() {
        addCustomer(new Customer(nextCustomerId++, "John Doe", "123 Main St", "555-0101", "john@email.com"));
        addCustomer(new Customer(nextCustomerId++, "Jane Smith", "456 Oak Ave", "555-0102", "jane@email.com"));
        addCustomer(new Customer(nextCustomerId++, "Bob Johnson", "789 Pine Rd", "555-0103", "bob@email.com"));
    }
    
    public void addCustomer(Customer customer) {
        customers.add(customer);
    }
    
    public void updateCustomer(Customer customer) {
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getId() == customer.getId()) {
                customers.set(i, customer);
                break;
            }
        }
    }
    
    public void deleteCustomer(int customerId) {
        customers.removeIf(c -> c.getId() == customerId);
    }
    
    public ArrayList<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }
    
    public Customer getCustomerById(int id) {
        return customers.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);
    }
    
    public void addBill(Bill bill) {
        bill.setId(nextBillId++);
        bills.add(bill);
    }
    
    public ArrayList<Bill> getAllBills() {
        return new ArrayList<>(bills);
    }
    
    public ArrayList<Bill> getBillsByCustomerId(int customerId) {
        ArrayList<Bill> customerBills = new ArrayList<>();
        for (Bill bill : bills) {
            if (bill.getCustomerId() == customerId) {
                customerBills.add(bill);
            }
        }
        return customerBills;
    }
    
    public int getNextCustomerId() {
        return nextCustomerId++;
    }
}

// Customer Model Class
class Customer {
    private int id;
    private String name;
    private String address;
    private String phone;
    private String email;
    
    public Customer(int id, String name, String address, String phone, String email) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.email = email;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}

// Bill Model Class
class Bill {
    private int id;
    private int customerId;
    private String customerName;
    private Date billDate;
    private int previousReading;
    private int currentReading;
    private int unitsConsumed;
    private double ratePerUnit;
    private double amount;
    private String status;
    
    public Bill(int customerId, String customerName, int previousReading, int currentReading) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.billDate = new Date();
        this.previousReading = previousReading;
        this.currentReading = currentReading;
        this.unitsConsumed = currentReading - previousReading;
        this.ratePerUnit = calculateRate(unitsConsumed);
        this.amount = unitsConsumed * ratePerUnit;
        this.status = "Unpaid";
    }
    
    private double calculateRate(int units) {
        if (units <= 100) return 5.0;
        else if (units <= 300) return 7.5;
        else return 10.0;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public Date getBillDate() { return billDate; }
    public int getPreviousReading() { return previousReading; }
    public int getCurrentReading() { return currentReading; }
    public int getUnitsConsumed() { return unitsConsumed; }
    public double getRatePerUnit() { return ratePerUnit; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

// Dashboard Panel
class DashboardPanel extends JPanel {
    private DatabaseManager dbManager;
    
    public DashboardPanel(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        setLayout(new GridLayout(2, 2, 20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        add(createStatCard("Total Customers", String.valueOf(dbManager.getAllCustomers().size()), new Color(52, 152, 219)));
        add(createStatCard("Total Bills", String.valueOf(dbManager.getAllBills().size()), new Color(46, 204, 113)));
        
        double totalRevenue = dbManager.getAllBills().stream()
                .mapToDouble(Bill::getAmount)
                .sum();
        add(createStatCard("Total Revenue", String.format("₹%.2f", totalRevenue), new Color(155, 89, 182)));
        
        long unpaidBills = dbManager.getAllBills().stream()
                .filter(b -> b.getStatus().equals("Unpaid"))
                .count();
        add(createStatCard("Unpaid Bills", String.valueOf(unpaidBills), new Color(231, 76, 60)));
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(color);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        valueLabel.setForeground(Color.WHITE);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        
        return panel;
    }
}

// Customer Management Panel
class CustomerPanel extends JPanel {
    private DatabaseManager dbManager;
    private JTable customerTable;
    private DefaultTableModel tableModel;
    
    public CustomerPanel(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Table
        String[] columns = {"ID", "Name", "Address", "Phone", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        customerTable = new JTable(tableModel);
        customerTable.setRowHeight(25);
        refreshTable();
        
        JScrollPane scrollPane = new JScrollPane(customerTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton addBtn = new JButton("Add Customer");
        JButton editBtn = new JButton("Edit Customer");
        JButton deleteBtn = new JButton("Delete Customer");
        JButton refreshBtn = new JButton("Refresh");
        
        addBtn.addActionListener(e -> showAddCustomerDialog());
        editBtn.addActionListener(e -> showEditCustomerDialog());
        deleteBtn.addActionListener(e -> deleteSelectedCustomer());
        refreshBtn.addActionListener(e -> refreshTable());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Customer customer : dbManager.getAllCustomers()) {
            tableModel.addRow(new Object[]{
                customer.getId(),
                customer.getName(),
                customer.getAddress(),
                customer.getPhone(),
                customer.getEmail()
            });
        }
    }
    
    private void showAddCustomerDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Customer", true);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JTextField nameField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        
        dialog.add(new JLabel("Name:"));
        dialog.add(nameField);
        dialog.add(new JLabel("Address:"));
        dialog.add(addressField);
        dialog.add(new JLabel("Phone:"));
        dialog.add(phoneField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            Customer customer = new Customer(
                dbManager.getNextCustomerId(),
                nameField.getText(),
                addressField.getText(),
                phoneField.getText(),
                emailField.getText()
            );
            dbManager.addCustomer(customer);
            refreshTable();
            dialog.dispose();
            JOptionPane.showMessageDialog(this, "Customer added successfully!");
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(saveBtn);
        dialog.add(cancelBtn);
        
        dialog.setVisible(true);
    }
    
    private void showEditCustomerDialog() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to edit!");
            return;
        }
        
        int customerId = (int) tableModel.getValueAt(selectedRow, 0);
        Customer customer = dbManager.getCustomerById(customerId);
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Customer", true);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JTextField nameField = new JTextField(customer.getName());
        JTextField addressField = new JTextField(customer.getAddress());
        JTextField phoneField = new JTextField(customer.getPhone());
        JTextField emailField = new JTextField(customer.getEmail());
        
        dialog.add(new JLabel("Name:"));
        dialog.add(nameField);
        dialog.add(new JLabel("Address:"));
        dialog.add(addressField);
        dialog.add(new JLabel("Phone:"));
        dialog.add(phoneField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            customer.setName(nameField.getText());
            customer.setAddress(addressField.getText());
            customer.setPhone(phoneField.getText());
            customer.setEmail(emailField.getText());
            dbManager.updateCustomer(customer);
            refreshTable();
            dialog.dispose();
            JOptionPane.showMessageDialog(this, "Customer updated successfully!");
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(saveBtn);
        dialog.add(cancelBtn);
        
        dialog.setVisible(true);
    }
    
    private void deleteSelectedCustomer() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this customer?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int customerId = (int) tableModel.getValueAt(selectedRow, 0);
            dbManager.deleteCustomer(customerId);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Customer deleted successfully!");
        }
    }
}

// Billing Panel
class BillingPanel extends JPanel {
    private DatabaseManager dbManager;
    private JTable billTable;
    private DefaultTableModel tableModel;
    
    public BillingPanel(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Table
        String[] columns = {"Bill ID", "Customer ID", "Customer Name", "Date", "Units", "Amount", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        billTable = new JTable(tableModel);
        billTable.setRowHeight(25);
        refreshTable();
        
        JScrollPane scrollPane = new JScrollPane(billTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton generateBtn = new JButton("Generate Bill");
        JButton payBtn = new JButton("Mark as Paid");
        JButton viewBtn = new JButton("View Bill");
        JButton refreshBtn = new JButton("Refresh");
        
        generateBtn.addActionListener(e -> showGenerateBillDialog());
        payBtn.addActionListener(e -> markBillAsPaid());
        viewBtn.addActionListener(e -> viewBillDetails());
        refreshBtn.addActionListener(e -> refreshTable());
        
        buttonPanel.add(generateBtn);
        buttonPanel.add(payBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(refreshBtn);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        for (Bill bill : dbManager.getAllBills()) {
            tableModel.addRow(new Object[]{
                bill.getId(),
                bill.getCustomerId(),
                bill.getCustomerName(),
                sdf.format(bill.getBillDate()),
                bill.getUnitsConsumed(),
                String.format("₹%.2f", bill.getAmount()),
                bill.getStatus()
            });
        }
    }
    
    private void showGenerateBillDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Generate Bill", true);
        dialog.setLayout(new GridLayout(4, 2, 10, 10));
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        
        JComboBox<String> customerCombo = new JComboBox<>();
        for (Customer customer : dbManager.getAllCustomers()) {
            customerCombo.addItem(customer.getId() + " - " + customer.getName());
        }
        
        JTextField prevReadingField = new JTextField();
        JTextField currReadingField = new JTextField();
        
        dialog.add(new JLabel("Select Customer:"));
        dialog.add(customerCombo);
        dialog.add(new JLabel("Previous Reading:"));
        dialog.add(prevReadingField);
        dialog.add(new JLabel("Current Reading:"));
        dialog.add(currReadingField);
        
        JButton generateBtn = new JButton("Generate");
        JButton cancelBtn = new JButton("Cancel");
        
        generateBtn.addActionListener(e -> {
            try {
                String selected = (String) customerCombo.getSelectedItem();
                int customerId = Integer.parseInt(selected.split(" - ")[0]);
                Customer customer = dbManager.getCustomerById(customerId);
                
                int prevReading = Integer.parseInt(prevReadingField.getText());
                int currReading = Integer.parseInt(currReadingField.getText());
                
                if (currReading < prevReading) {
                    JOptionPane.showMessageDialog(dialog, "Current reading must be greater than previous reading!");
                    return;
                }
                
                Bill bill = new Bill(customerId, customer.getName(), prevReading, currReading);
                dbManager.addBill(bill);
                refreshTable();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Bill generated successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers!");
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(generateBtn);
        dialog.add(cancelBtn);
        
        dialog.setVisible(true);
    }
    
    private void markBillAsPaid() {
        int selectedRow = billTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bill to mark as paid!");
            return;
        }
        
        int billId = (int) tableModel.getValueAt(selectedRow, 0);
        Bill bill = dbManager.getAllBills().stream()
                .filter(b -> b.getId() == billId)
                .findFirst()
                .orElse(null);
        
        if (bill != null) {
            bill.setStatus("Paid");
            refreshTable();
            JOptionPane.showMessageDialog(this, "Bill marked as paid!");
        }
    }
    
    private void viewBillDetails() {
        int selectedRow = billTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bill to view!");
            return;
        }
        
        int billId = (int) tableModel.getValueAt(selectedRow, 0);
        Bill bill = dbManager.getAllBills().stream()
                .filter(b -> b.getId() == billId)
                .findFirst()
                .orElse(null);
        
        if (bill != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            String details = String.format(
                "Bill ID: %d\n" +
                "Customer ID: %d\n" +
                "Customer Name: %s\n" +
                "Bill Date: %s\n" +
                "Previous Reading: %d\n" +
                "Current Reading: %d\n" +
                "Units Consumed: %d\n" +
                "Rate per Unit: ₹%.2f\n" +
                "Total Amount: ₹%.2f\n" +
                "Status: %s",
                bill.getId(),
                bill.getCustomerId(),
                bill.getCustomerName(),
                sdf.format(bill.getBillDate()),
                bill.getPreviousReading(),
                bill.getCurrentReading(),
                bill.getUnitsConsumed(),
                bill.getRatePerUnit(),
                bill.getAmount(),
                bill.getStatus()
            );
            
            JOptionPane.showMessageDialog(this, details, "Bill Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}

// Report Panel
class ReportPanel extends JPanel {
    private DatabaseManager dbManager;
    
    public ReportPanel(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(reportArea);
        add(scrollPane, BorderLayout.CENTER);
        
        JButton generateBtn = new JButton("Generate Report");
        generateBtn.addActionListener(e -> {
            StringBuilder report = new StringBuilder();
            report.append("=== ELECTRICITY BILLING SYSTEM REPORT ===\n\n");
            
            report.append("CUSTOMER SUMMARY:\n");
            report.append("Total Customers: ").append(dbManager.getAllCustomers().size()).append("\n\n");
            
            report.append("BILLING SUMMARY:\n");
            report.append("Total Bills: ").append(dbManager.getAllBills().size()).append("\n");
            
            long paidBills = dbManager.getAllBills().stream()
                    .filter(b -> b.getStatus().equals("Paid"))
                    .count();
            long unpaidBills = dbManager.getAllBills().stream()
                    .filter(b -> b.getStatus().equals("Unpaid"))
                    .count();
            
            report.append("Paid Bills: ").append(paidBills).append("\n");
            report.append("Unpaid Bills: ").append(unpaidBills).append("\n\n");
            
            double totalRevenue = dbManager.getAllBills().stream()
                    .filter(b -> b.getStatus().equals("Paid"))
                    .mapToDouble(Bill::getAmount)
                    .sum();
            
            double pendingRevenue = dbManager.getAllBills().stream()
                    .filter(b -> b.getStatus().equals("Unpaid"))
                    .mapToDouble(Bill::getAmount)
                    .sum();
            
            report.append("REVENUE SUMMARY:\n");
            report.append(String.format("Total Revenue (Paid): ₹%.2f\n", totalRevenue));
            report.append(String.format("Pending Revenue (Unpaid): ₹%.2f\n", pendingRevenue));
            report.append(String.format("Total Revenue: ₹%.2f\n\n", totalRevenue + pendingRevenue));
            
            report.append("TOP CONSUMERS:\n");
            dbManager.getAllCustomers().stream()
                    .sorted((c1, c2) -> {
                        int units1 = dbManager.getBillsByCustomerId(c1.getId()).stream()
                                .mapToInt(Bill::getUnitsConsumed)
                                .sum();
                        int units2 = dbManager.getBillsByCustomerId(c2.getId()).stream()
                                .mapToInt(Bill::getUnitsConsumed)
                                .sum();
                        return Integer.compare(units2, units1);
                    })
                    .limit(5)
                    .forEach(c -> {
                        int totalUnits = dbManager.getBillsByCustomerId(c.getId()).stream()
                                .mapToInt(Bill::getUnitsConsumed)
                                .sum();
                        report.append(String.format("%s - %d units\n", c.getName(), totalUnits));
                    });
            
            reportArea.setText(report.toString());
        });
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(generateBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}