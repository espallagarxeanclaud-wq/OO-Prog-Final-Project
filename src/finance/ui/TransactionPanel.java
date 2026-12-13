package src.finance.ui;

import finance.model.Transaction;
import finance.service.TransactionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;

public class TransactionPanel extends JPanel {

    private TransactionService transactionService;

    // Input fields
    private JTextField idField;
    private JTextField amountField;
    private JTextField descriptionField;

    // Dropdowns
    private JComboBox<String> typeBox;
    private JComboBox<String> categoryBox;

    // Date dropdowns
    private JComboBox<String> yearBox;
    private JComboBox<String> monthBox;
    private JComboBox<String> dayBox;

    // Buttons
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton backButton;

    // Table
    private DefaultTableModel tableModel;
    private JTable transactionTable;

    private ArrayList<Transaction> transactions;

    // Constructor
    public TransactionPanel(TransactionService transactionService) {

        this.transactionService = transactionService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        transactions = new ArrayList<Transaction>();

        createComponents();
        createLayout();
        addActions();

        refreshTable();
    }

    // Creates GUI components
    private void createComponents() {

        idField = new JTextField(10);
        amountField = new JTextField(10);
        descriptionField = new JTextField(15);

        typeBox = new JComboBox<String>(
            new String[]{"Income", "Expense"}
        );

        categoryBox = new JComboBox<String>();

        // Creates date dropdowns
        yearBox = new JComboBox<String>();
        monthBox = new JComboBox<String>();
        dayBox = new JComboBox<String>();

        // Adds available years
        for (int year = 2000; year <= 2035; year++) {
            yearBox.addItem(String.valueOf(year));
        }

        // Adds months
        for (int month = 1; month <= 12; month++) {
            monthBox.addItem(String.format("%02d", month));
        }

        // Sets the initial date
        LocalDate today = LocalDate.now();

        yearBox.setSelectedItem(String.valueOf(today.getYear()));
        monthBox.setSelectedItem(
            String.format("%02d", today.getMonthValue())
        );

        updateDays();

        dayBox.setSelectedItem(
            String.format("%02d", today.getDayOfMonth())
        );

        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        backButton = new JButton("Back to dashboard");

        tableModel = new DefaultTableModel(
            new String[]{
                "ID", "Type", "Category",
                "Amount", "Date", "Description"
            }, 0
        );

        transactionTable = new JTable(tableModel);
    }

    // Creates the panel layout
    private void createLayout() {

        JLabel title = new JLabel(
            "Transactions",
            SwingConstants.CENTER
        );

        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        JPanel topPanel = new JPanel(new GridLayout(0, 1, 5, 5));

        topPanel.add(title);

        topPanel.add(createRow(
            new JLabel("Transaction ID"), idField,
            new JLabel("Type"), typeBox
        ));

        topPanel.add(createRow(
            new JLabel("Category"), categoryBox,
            new JLabel("Amount (PHP)"), amountField
        ));

        topPanel.add(createRow(
            new JLabel("Year"), yearBox,
            new JLabel("Month"), monthBox,
            new JLabel("Day"), dayBox
        ));

        topPanel.add(createRow(
            new JLabel("Description"), descriptionField
        ));

        topPanel.add(createRow(
            addButton, updateButton, deleteButton
        ));

        add(topPanel, BorderLayout.NORTH);

        transactionTable.setDefaultEditor(Object.class, null);
        transactionTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        transactionTable.setRowHeight(28);

        add(new JScrollPane(transactionTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(backButton);

        add(bottomPanel, BorderLayout.SOUTH);

        setupCategories();
    }

    // Creates a row of components
    private JPanel createRow(Component... components) {

        JPanel panel = new JPanel();

        for (Component component : components) {
            panel.add(component);
        }

        return panel;
    }

    // Adds button and dropdown actions
    private void addActions() {

        typeBox.addActionListener(e -> setupCategories());

        yearBox.addActionListener(e -> updateDays());

        monthBox.addActionListener(e -> updateDays());

        addButton.addActionListener(e -> addTransaction());

        updateButton.addActionListener(e -> updateTransaction());

        deleteButton.addActionListener(e -> deleteTransaction());

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        transactionTable.getSelectionModel().addListSelectionListener(e -> {

            if (e.getValueIsAdjusting()) {
                return;
            }

            int index = transactionTable.getSelectedRow();

            if (index >= 0 && index < transactions.size()) {

                Transaction selected = transactions.get(index);

                idField.setText(selected.getTransactionId());
                idField.setEditable(false);

                typeBox.setSelectedItem(selected.getType());
                categoryBox.setSelectedItem(selected.getCategory());

                amountField.setText(String.valueOf(selected.getAmount()));

                // Loads the selected transaction date
                LocalDate date = LocalDate.parse(selected.getDate());

                yearBox.setSelectedItem(
                    String.valueOf(date.getYear())
                );

                monthBox.setSelectedItem(
                    String.format("%02d", date.getMonthValue())
                );

                updateDays();

                dayBox.setSelectedItem(
                    String.format("%02d", date.getDayOfMonth())
                );

                descriptionField.setText(selected.getDescription());

                updateButton.setEnabled(true);
                deleteButton.setEnabled(true);

            } else {

                updateButton.setEnabled(false);
                deleteButton.setEnabled(false);
            }
        });
    }

    // Sets categories depending on transaction type
    private void setupCategories() {

        categoryBox.removeAllItems();

        if ("Income".equals(typeBox.getSelectedItem())) {

            categoryBox.addItem("Allowance");
            categoryBox.addItem("Salary");
            categoryBox.addItem("Business");
            categoryBox.addItem("Other Income");

        } else {

            categoryBox.addItem("Food");
            categoryBox.addItem("Transportation");
            categoryBox.addItem("Education");
            categoryBox.addItem("Bills");
            categoryBox.addItem("Entertainment");
            categoryBox.addItem("Shopping");
            categoryBox.addItem("Other Expenses");
        }
    }

    // Updates the available days depending on the selected month and year
    private void updateDays() {

        if (yearBox.getSelectedItem() == null ||
            monthBox.getSelectedItem() == null) {
            return;
        }

        int selectedDay = 1;

        if (dayBox.getSelectedItem() != null) {
            selectedDay = Integer.parseInt(
                (String) dayBox.getSelectedItem()
            );
        }

        int year = Integer.parseInt(
            (String) yearBox.getSelectedItem()
        );

        int month = Integer.parseInt(
            (String) monthBox.getSelectedItem()
        );

        YearMonth selectedMonth = YearMonth.of(year, month);

        int daysInMonth = selectedMonth.lengthOfMonth();

        dayBox.removeAllItems();

        for (int day = 1; day <= daysInMonth; day++) {
            dayBox.addItem(String.format("%02d", day));
        }

        if (selectedDay > daysInMonth) {
            selectedDay = daysInMonth;
        }

        dayBox.setSelectedItem(
            String.format("%02d", selectedDay)
        );
    }

    // Gets the selected date in YYYY-MM-DD format
    private String getSelectedDate() {

        String year = (String) yearBox.getSelectedItem();
        String month = (String) monthBox.getSelectedItem();
        String day = (String) dayBox.getSelectedItem();

        return year + "-" + month + "-" + day;
    }

    // Adds a new transaction
    private void addTransaction() {

        try {

            String id = idField.getText().trim();
            String type = (String) typeBox.getSelectedItem();
            String category = (String) categoryBox.getSelectedItem();
            String date = getSelectedDate();
            String description = descriptionField.getText().trim();

            if (id.isEmpty() || description.isEmpty()
                || amountField.getText().trim().isEmpty()) {

                throw new IllegalArgumentException(
                    "Please fill in all fields."
                );
            }

            String amountText = amountField.getText().trim();

            if (!amountText.matches("[0-9]+(\\.[0-9]{1,2})?")) {
                throw new IllegalArgumentException(
                    "Enter a valid amount with up to two decimal places."
                );
            }

            double amount = Double.parseDouble(amountText);

            Transaction transaction = new Transaction(
                id, type, category, amount, date, description
            );

            transactionService.addTransaction(transaction);

            JOptionPane.showMessageDialog(
                this,
                "Transaction added successfully!"
            );

            clearFields();
            refreshTable();

        } catch (NumberFormatException error) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid amount."
            );

        } catch (IllegalArgumentException error) {

            JOptionPane.showMessageDialog(
                this,
                error.getMessage()
            );
        }
    }

    // Updates an existing transaction
    private void updateTransaction() {

        try {

            int index = transactionTable.getSelectedRow();

            if (index < 0 || index >= transactions.size()) {
                throw new IllegalArgumentException(
                    "Please select a transaction first."
                );
            }

            String oldId = transactions.get(index).getTransactionId();

            String id = idField.getText().trim();
            String type = (String) typeBox.getSelectedItem();
            String category = (String) categoryBox.getSelectedItem();
            String date = getSelectedDate();
            String description = descriptionField.getText().trim();

            if (id.isEmpty() || description.isEmpty()
                || amountField.getText().trim().isEmpty()) {

                throw new IllegalArgumentException(
                    "Please fill in all fields."
                );
            }

            String amountText = amountField.getText().trim();

            if (!amountText.matches("[0-9]+(\\.[0-9]{1,2})?")) {
                throw new IllegalArgumentException(
                    "Enter a valid amount with up to two decimal places."
                );
            }

            double amount = Double.parseDouble(amountText);

            Transaction updatedTransaction = new Transaction(
                id, type, category, amount, date, description
            );

            boolean updated = transactionService.updateTransaction(
                oldId, updatedTransaction
            );

            if (updated) {

                JOptionPane.showMessageDialog(
                    this,
                    "Transaction updated successfully!"
                );

                clearFields();
                refreshTable();

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Transaction not found."
                );
            }

        } catch (NumberFormatException error) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid amount."
            );

        } catch (IllegalArgumentException error) {

            JOptionPane.showMessageDialog(
                this,
                error.getMessage()
            );
        }
    }

    // Deletes an existing transaction
    private void deleteTransaction() {

        try {

            int index = transactionTable.getSelectedRow();

            if (index < 0 || index >= transactions.size()) {
                throw new IllegalArgumentException(
                    "Please select a transaction first."
                );
            }

            Transaction selected = transactions.get(index);

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this transaction?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                boolean deleted = transactionService.deleteTransaction(
                    selected.getTransactionId()
                );

                if (deleted) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Transaction deleted successfully!"
                    );

                    clearFields();
                    refreshTable();

                } else {

                    JOptionPane.showMessageDialog(
                        this,
                        "Transaction not found."
                    );
                }
            }

        } catch (IllegalArgumentException error) {

            JOptionPane.showMessageDialog(
                this,
                error.getMessage()
            );
        }
    }

    // Clears the input fields
    private void clearFields() {

        idField.setText("");
        idField.setEditable(true);

        amountField.setText("");
        descriptionField.setText("");

        // Resets date to today's date
        LocalDate today = LocalDate.now();

        yearBox.setSelectedItem(String.valueOf(today.getYear()));

        monthBox.setSelectedItem(
            String.format("%02d", today.getMonthValue())
        );

        updateDays();

        dayBox.setSelectedItem(
            String.format("%02d", today.getDayOfMonth())
        );

        transactionTable.clearSelection();

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    // Refreshes the transaction table
    public void refreshTable() {

        tableModel.setRowCount(0);

        transactions = new ArrayList<Transaction>(
            transactionService.getTransactions()
        );

        for (Transaction transaction : transactions) {

            tableModel.addRow(new Object[]{
                transaction.getTransactionId(),
                transaction.getType(),
                transaction.getCategory(),
                String.format("%.2f", transaction.getAmount()),
                transaction.getDate(),
                transaction.getDescription()
            });
        }

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    // Returns the dashboard button
    public JButton getBackButton() {
        return backButton;
    }
}