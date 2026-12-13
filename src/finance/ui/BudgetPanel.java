package finance.ui;

import finance.model.Budget;
import finance.service.BudgetService;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.*;

public class BudgetPanel extends JPanel{
    private final BudgetService budgetService;
    private Budget selectedBudget;
    private ArrayList<Budget> rows = new ArrayList<>();
    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Education", "Household Bills", "Leisure", "Custom"});
    private final JTextField customCategory = new JTextField(14);
    private final JTextField limitField = new JTextField(10);
    private final JComboBox<String> monthBox = new JComboBox<>();
    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final JComboBox<String> viewMonth = new JComboBox<>();
    private final JButton add = new JButton("Add");
    private final JButton update = new JButton("Update");
    private final JButton delete = new JButton("Delete");
    private final DefaultTableModel table = new DefaultTableModel(new String[]{"Category", "Limit", "Remaining"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable budgetTable = new JTable(table);
    private final JLabel totalBudget = new JLabel();
    private final JLabel totalSpent = new JLabel();
    private final JLabel totalRemaining = new JLabel();
    private ArrayList<String> previousAlerts = new ArrayList<>();

    public BudgetPanel(BudgetService budgetService){
        this.budgetService = budgetService;
        setLayout(new BorderLayout(12, 16));
        setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        setupDates();
        setupForm();
        setupTable();
        setupSummary();

        add.addActionListener(e -> saveBudget(false));
        update.addActionListener(e -> saveBudget(true));
        delete.addActionListener(e -> deleteBudget());
        viewMonth.addActionListener(e -> refreshView());
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()){
                refreshView();
            }
        });
        refreshView();
    }

    private void setupDates(){
        int year = Calendar.getInstance().get(Calendar.YEAR);
        for(int m = 1; m <= 12; m++){
            monthBox.addItem(String.format(Locale.ROOT, "%02d", m));
        }
        for(int y = year; y <= year + 5; y++){
            yearBox.addItem(y);
            for(int m = 0; m < 12; m++){
                viewMonth.addItem(y + "-" + monthBox.getItemAt(m));
            }
        }
        viewMonth.setSelectedItem(currentMonth());
    }

    private String currentMonth(){
        Calendar today = Calendar.getInstance();
        int monthIndex = today.get(Calendar.MONTH);
        return today.get(Calendar.YEAR) + "-" + monthBox.getItemAt(monthIndex);
    }

    private void selectMonth(String month){
        yearBox.setSelectedItem(Integer.valueOf(month.substring(0, 4)));
        monthBox.setSelectedItem(month.substring(5));
    }

    private void setupForm(){
        JPanel top = new JPanel(new GridLayout(0, 1, 0, 8));
        JLabel title = new JLabel("Budgets", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 30f));
        top.add(title);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        inputPanel.add(new JLabel("Category"));
        inputPanel.add(categoryBox);
        inputPanel.add(customCategory);