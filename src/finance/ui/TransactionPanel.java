
package src.finance.ui;

import finance.model.Transaction;
import finance.service.TransactionService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class TransactionPanel extends JPanel {

    private TransactionService service;
    private ArrayList<Transaction> transactions;

    private JTextField idField, amountField, descriptionField;
    private JComboBox<String> typeBox, categoryBox;
    private JComboBox<String> yearBox, monthBox, dayBox;
    private JButton addButton, updateButton, deleteButton, backButton;
    private JTable table;
    private DefaultTableModel model;

    public TransactionPanel(TransactionService service) {
        this.service = service;
        transactions = new ArrayList<>();

        setLayout(new BorderLayout(10, 10));

        idField = new JTextField(8);
        idField.setEditable(false);
        amountField = new JTextField(8);
        descriptionField = new JTextField(12);

        typeBox = new JComboBox<>(new String[]{"Income", "Expense"});
        categoryBox = new JComboBox<>();

        yearBox = new JComboBox<>();
        monthBox = new JComboBox<>();
        dayBox = new JComboBox<>();

        for (int i = 0; i <= 35; i++)
            yearBox.addItem(String.format("%02d", i));

        for (int i = 1; i <= 12; i++)
            monthBox.addItem(String.format("%02d", i));

        updateDays();

        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        backButton = new JButton("Back to Menu");

        model = new DefaultTableModel(
            new String[]{"ID", "Type", "Category", "Amount", "Date", "Description"}, 0
        );
        table = new JTable(model);

        createLayout();
        setupCategories();
        addActions();
        refreshTable();
        clearFields();
    }

    private void createLayout() {
        JLabel title = new JLabel("Transactions", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(title);
        form.add(row(new JLabel("ID"), idField,
                     new JLabel("Type"), typeBox));
        form.add(row(new JLabel("Category"), categoryBox,
                     new JLabel("Amount"), amountField));
        form.add(row(new JLabel("Year"), yearBox,
                     new JLabel("Month"), monthBox,
                     new JLabel("Day"), dayBox));
        form.add(row(new JLabel("Description"), descriptionField));
        form.add(row(addButton, updateButton, deleteButton));

        backButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        backButton.setPreferredSize(new Dimension(0, 45));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(backButton, BorderLayout.CENTER);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel row(Component... items) {
        JPanel panel = new JPanel();
        for (Component item : items)
            panel.add(item);
        return panel;
    }

    private void setupCategories() {
        categoryBox.removeAllItems();

        String[] categories;

        if (typeBox.getSelectedItem().equals("Income"))
            categories = new String[]{"Allowance", "Salary", "Business", "Other Income"};
        else
            categories = new String[]{"Food", "Transportation", "Education",
                "Bills", "Entertainment", "Shopping", "Other Expenses"};

        for (String category : categories)
            categoryBox.addItem(category);
    }

    private String generateID() {
        int highest = 0;

        for (Transaction t : service.getTransactions()) {
            try {
                int id = Integer.parseInt(t.getTransactionId());
                if (id > highest)
                    highest = id;
            } catch (NumberFormatException e) {
                // Ignore invalid IDs
            }
        }

        return String.format("%04d", highest + 1);
    }

    private void updateDays() {
        if (yearBox.getSelectedItem() == null ||
            monthBox.getSelectedItem() == null)
            return;

        int month = Integer.parseInt((String) monthBox.getSelectedItem());
        int days = 31;

        if (month == 4 || month == 6 || month == 9 || month == 11)
            days = 30;
        else if (month == 2)
            days = 28;

        dayBox.removeAllItems();

        for (int i = 1; i <= days; i++)
            dayBox.addItem(String.format("%02d", i));
    }

    private String getDate() {
        return "20" + yearBox.getSelectedItem() + "-"
            + monthBox.getSelectedItem() + "-"
            + dayBox.getSelectedItem();
    }

    private void addActions() {
        typeBox.addActionListener(e -> setupCategories());
        yearBox.addActionListener(e -> updateDays());
        monthBox.addActionListener(e -> updateDays());

        addButton.addActionListener(e -> saveTransaction(false));
        updateButton.addActionListener(e -> saveTransaction(true));
        deleteButton.addActionListener(e -> deleteTransaction());

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            int index = table.getSelectedRow();

            if (index >= 0 && index < transactions.size()) {
                Transaction t = transactions.get(index);

                idField.setText(t.getTransactionId());
                typeBox.setSelectedItem(t.getType());
                categoryBox.setSelectedItem(t.getCategory());
                amountField.setText(String.valueOf(t.getAmount()));
                descriptionField.setText(t.getDescription());

                String[] date = t.getDate().split("-");
                yearBox.setSelectedItem(date[0].substring(2));
                monthBox.setSelectedItem(date[1]);
                updateDays();
                dayBox.setSelectedItem(date[2]);

                updateButton.setEnabled(true);
                deleteButton.setEnabled(true);
            }
        });
    }

    private void saveTransaction(boolean updating) {
        try {
            String id = updating ? idField.getText() : generateID();
            String amountText = amountField.getText().trim();
            String description = descriptionField.getText().trim();

            if (amountText.isEmpty() || description.isEmpty())
                throw new IllegalArgumentException("Please fill in all fields.");

            if (!amountText.matches("[0-9]+(\\.[0-9]{1,2})?"))
                throw new IllegalArgumentException("Enter a valid amount.");

            double amount = Double.parseDouble(amountText);

            Transaction t = new Transaction(
                id, (String) typeBox.getSelectedItem(),
                (String) categoryBox.getSelectedItem(),
                amount, getDate(), description
            );

            if (updating) {
                if (!service.updateTransaction(id, t))
                    throw new IllegalArgumentException("Transaction not found.");
            } else {
                service.addTransaction(t);
            }

            JOptionPane.showMessageDialog(this,
                updating ? "Transaction updated!" : "Transaction added!");

            refreshTable();
            clearFields();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteTransaction() {
        int index = table.getSelectedRow();

        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Select a transaction first.");
            return;
        }
        Transaction t = transactions.get(index);

        int choice = JOptionPane.showConfirmDialog(
            this, "Delete this transaction?", "Confirm",
            JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            service.deleteTransaction(t.getTransactionId());
            refreshTable();
            clearFields();
        }
    }

    private void clearFields() {
        idField.setText(generateID());
        amountField.setText("");
        descriptionField.setText("");

        LocalDate today = LocalDate.now();
        yearBox.setSelectedItem(String.format("%02d", today.getYear() % 100));
        monthBox.setSelectedItem(String.format("%02d", today.getMonthValue()));
        updateDays();
        dayBox.setSelectedItem(String.format("%02d", today.getDayOfMonth()));

        table.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    public void refreshTable() {
        model.setRowCount(0);
        transactions = new ArrayList<>(service.getTransactions());

        for (Transaction t : transactions) {
            String date = t.getDate().substring(2).replace("-", "/");

            model.addRow(new Object[]{
                t.getTransactionId(), t.getType(), t.getCategory(),
                t.getAmount(), date, t.getDescription()
            });
        }
    }

    public JButton getBackButton() {
        return backButton;
    }
}
