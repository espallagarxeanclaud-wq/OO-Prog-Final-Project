package src.finance.ui;

import src.finance.model.Budget;
import src.finance.service.BudgetService;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.*;

public class BudgetPanel extends JPanel{
    private final BudgetService budgetService;
    
    private final JButton backButton = new JButton("Back to dashboard");
    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{
                                       "Food", "Transportation", "Education", "Bills",
                                       "Entertainment", "Shopping", "Other Expenses"}
                                        );
                                        
    private final JTextField limitField = new JTextField(10);
    private final JComboBox<String> monthBox = new JComboBox<>();
    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final JComboBox<String> viewMonth = new JComboBox<>();
    
    private final JButton add = new JButton("Add");
    private final JButton update = new JButton("Update");
    
    private final JLabel feedback = new JLabel("Select a row to change its limit or delete it.", SwingConstants.CENTER);
    private final JButton delete = new JButton("Delete");
    private final JLabel summary = new JLabel("", SwingConstants.CENTER);
    private final DefaultTableModel table = new DefaultTableModel(new String[]{"Category", "Limit", "Remaining"}, 0);
    private final JTable budgetTable = new JTable(table);
    private ArrayList<Budget> rows = new ArrayList<>();
    private ArrayList<String> previousAlerts = new ArrayList<>();

    public BudgetPanel(BudgetService budgetService){
        this.budgetService = budgetService;
        setLayout(new BorderLayout(10, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        setupDates();
        categoryBox.setEditable(false);
        JLabel title = new JLabel("Budgets", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));

        JPanel top = new JPanel(new GridLayout(0, 1, 0, 5));
        top.add(title);
        top.add(row(new JLabel("Category"), categoryBox, new JLabel("Limit (PHP)"), limitField));
        top.add(row(new JLabel("Budget year"), yearBox, new JLabel("Month"), monthBox));
        top.add(row(add, update, delete));
        top.add(row(new JLabel("Showing budgets for"), viewMonth));
        add(top, BorderLayout.NORTH);
        setupTable();
        add(new JScrollPane(budgetTable), BorderLayout.CENTER);
        JPanel footer = new JPanel(new GridLayout(3, 1, 0, 8));
        footer.add(feedback);
        footer.add(summary);
        footer.add(row(backButton));
        add(footer, BorderLayout.SOUTH);

        add.addActionListener(e -> saveBudget(null));
        update.addActionListener(e -> saveBudget(rows.get(budgetTable.getSelectedRow())));
        delete.addActionListener(e -> {
            budgetService.deleteBudget(rows.get(budgetTable.getSelectedRow()));
            refreshView();
            feedback.setText("Budget deleted successfully.");
        });
        viewMonth.addActionListener(e -> refreshView());
        addHierarchyListener(e -> {
            if((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()){
                refreshView();
            }
        });
        refreshView();
    }

    private JPanel row(Component... controls){
        JPanel panel = new JPanel();
        for(Component control : controls){
            panel.add(control);
        }
        return panel;
    }
   
    public JButton getBackButton() {
      return backButton;  
    }
   
    private String currentMonth(){
        return String.format(Locale.ROOT, "%tY-%<tm", Calendar.getInstance());
    }

    private void setupDates(){
        int year = Calendar.getInstance().get(Calendar.YEAR);
        for(int m = 1; m <= 12; m++){
            monthBox.addItem(String.format(Locale.ROOT, "%02d", m));
        }
        for(int y = year; y <= year + 5; y++){
            yearBox.addItem(y);
            for(int i = 0; i < 12; i++){
                viewMonth.addItem(y + "-" + monthBox.getItemAt(i));
            }
        }
        viewMonth.setSelectedItem(currentMonth());
    }

    private void setupTable(){
        budgetTable.setDefaultEditor(Object.class, null);
        budgetTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        budgetTable.setRowHeight(28);
        budgetTable.getTableHeader().setReorderingAllowed(false);
        budgetTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value){
                double remaining = (double) value;
                setText(money(remaining));
                setForeground(remaining <= 0 ? new Color(180, 0, 0) : budgetTable.getForeground());
            }
        });
        budgetTable.getSelectionModel().addListSelectionListener(e -> {
            int index = budgetTable.getSelectedRow();
            update.setEnabled(index >= 0);
            delete.setEnabled(index >= 0);
            if(index >= 0){
                Budget selectedBudget = rows.get(index);
                categoryBox.setSelectedItem(selectedBudget.getCategory());
                selectMonth(selectedBudget.getMonth());
                limitField.setText(String.format(Locale.ROOT, "%.2f", selectedBudget.getLimit()));
                feedback.setText("Change the limit and click Update, or click Delete.");
            }
        });
    }

    private void selectMonth(String month){
        yearBox.setSelectedItem(Integer.valueOf(month.substring(0, 4)));
        monthBox.setSelectedItem(month.substring(5));
    }

    private Budget readBudget(){
        String category = (String) categoryBox.getSelectedItem();
        String month = yearBox.getSelectedItem() + "-" + monthBox.getSelectedItem();
        String amount = limitField.getText().trim();
        if(category.isEmpty()){
            throw new IllegalArgumentException("Enter a category.");
        }
        if(month.compareTo(currentMonth()) < 0){
            throw new IllegalArgumentException("Choose the current month or a future month.");
        }
        if(!amount.matches("[0-9]+([.][0-9]+)?")){
            throw new IllegalArgumentException("Enter a nonnegative amount, such as 500.50.");
        }
        double limit = Double.parseDouble(amount);
        if(limit * 100 >= Long.MAX_VALUE){
            throw new IllegalArgumentException("The limit is too large.");
        }
        return new Budget(category, Math.round(limit * 100) / 100.0, month);
    }

    private void saveBudget(Budget original){
        feedback.setText(" ");
        try{
            Budget budget = readBudget();
            if(original == null){
                budgetService.addBudget(budget);
                viewMonth.setSelectedItem(budget.getMonth());
                feedback.setText("Budget added successfully.");
            }else{
                if(!original.getCategory().equals(budget.getCategory()) || !original.getMonth().equals(budget.getMonth())){
                    throw new IllegalArgumentException("Update changes only the limit. Use Add for a new category or month.");
                }
                budgetService.updateBudget(original, budget);
                refreshView();
                feedback.setText("Budget updated successfully.");
            }
        }catch(IllegalArgumentException error){
            JOptionPane.showMessageDialog(this, error.getMessage(), "Budget", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String money(double amount){
        return String.format(Locale.US, "\u20B1%,.2f", amount);
    }

    public void refreshView(){
        String month = (String) viewMonth.getSelectedItem();
        budgetTable.clearSelection();
        table.setRowCount(0);
        update.setEnabled(false);
        delete.setEnabled(false);
        feedback.setText("Select a row to change its limit or delete it.");
        categoryBox.setSelectedIndex(0);
        limitField.setText("");
        selectMonth(month);

        rows = budgetService.getBudgetsForMonth(month);
        ArrayList<String> alerts = new ArrayList<>();
        for(Budget budget : rows){
            double remaining = budgetService.calculateRemaining(budget);
            String category = budget.getCategory();
            table.addRow(new Object[]{category, money(budget.getLimit()), remaining});
            if(remaining == 0){
                alerts.add(month + " - " + category + " reached its limit.");
            }else if(remaining < 0){
                alerts.add(month + " - " + category + " is over budget by " + money(-remaining) + ".");
            }
        }
        summary.setText("Budget: " + money(budgetService.getTotalBudget(month))
                        + "      Spent: " + money(budgetService.getTotalExpenses(month))
                        + "      Remaining: " + money(budgetService.getTotalRemaining(month)));

        if(isShowing()){
            ArrayList<String> newAlerts = new ArrayList<>(alerts);
            newAlerts.removeAll(previousAlerts);
            previousAlerts = alerts;
            if(!newAlerts.isEmpty()){
                JOptionPane.showMessageDialog(this, String.join("\n", newAlerts),"Budget alert", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
