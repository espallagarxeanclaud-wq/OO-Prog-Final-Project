package src.finance.ui;

import src.finance.service.ReportService;
import java.awt.*;
import java.util.Calendar;
import javax.swing.*;

public class ReportPanel extends JPanel {
    private final ReportService reportService;
    private final Calendar selectedMonth = Calendar.getInstance();

    private final String[] categories = {
        "Food", "Transportation", "Education", "Bills",
        "Entertainment", "Shopping", "Other Expenses"
    };
    private final JLabel[] categoryValues = new JLabel[categories.length];

    private final JLabel monthLabel = new JLabel();
    private final JLabel income = new JLabel("", JLabel.RIGHT);
    private final JLabel expenses = new JLabel("", JLabel.RIGHT);
    private final JLabel net = new JLabel("", JLabel.RIGHT);
    private final JButton backButton = new JButton("Back to dashboard");

    public ReportPanel(ReportService reportService) {
        this.reportService = reportService;
        selectedMonth.set(Calendar.DAY_OF_MONTH, 1);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Monthly Financial Summary", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 60));
        add(title, BorderLayout.NORTH);

        JButton previous = new JButton("Previous");
        JButton next = new JButton("Next");

        previous.addActionListener(e -> {
            selectedMonth.add(Calendar.MONTH, -1);
            refreshReport();
        });

        next.addActionListener(e -> {
            selectedMonth.add(Calendar.MONTH, 1);
            refreshReport();
        });

        JPanel monthBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        monthBar.add(previous);
        monthBar.add(monthLabel);
        monthBar.add(next);

        JPanel totals = new JPanel(new GridLayout(0, 2, 24, 6));
        totals.setBorder(BorderFactory.createTitledBorder("Monthly totals"));
        totals.add(new JLabel("Income"));
        totals.add(income);
        totals.add(new JLabel("Expenses"));
        totals.add(expenses);
        totals.add(new JLabel("Net"));
        totals.add(net);

        JPanel categoryPanel = new JPanel(new GridLayout(0, 2, 24, 6));
        categoryPanel.setBorder(BorderFactory.createTitledBorder("Expenses by category"));

        for (int i = 0; i < categories.length; i++) {
            categoryValues[i] = new JLabel("", JLabel.RIGHT);
            categoryPanel.add(new JLabel(categories[i]));
            categoryPanel.add(categoryValues[i]);
        }

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.add(monthBar, BorderLayout.NORTH);
        body.add(totals, BorderLayout.CENTER);
        body.add(categoryPanel, BorderLayout.SOUTH);
        
        Font rowFont = new Font("SansSerif", Font.PLAIN, 20);
        Font headingFont = new Font("SansSerif", Font.BOLD, 20);

        for (JPanel section : new JPanel[] {totals, categoryPanel}) {
             for (Component label : section.getComponents()) {
             label.setFont(rowFont);
        }

        javax.swing.border.TitledBorder border = (javax.swing.border.TitledBorder) section.getBorder();
            border.setTitleFont(headingFont);
        }

        monthLabel.setFont(headingFont);
        previous.setFont(rowFont);
        next.setFont(rowFont);

        body.setPreferredSize(new Dimension(600, body.getPreferredSize().height));

        JPanel middle = new JPanel(new FlowLayout(FlowLayout.CENTER));
        middle.add(body);
        add(middle, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.add(backButton);
        add(footer, BorderLayout.SOUTH);

        refreshReport();
    }

    public void refreshReport() {
        int year = selectedMonth.get(Calendar.YEAR);
        int month = selectedMonth.get(Calendar.MONTH) + 1; // January is 0 in Calendar.
        ReportService.MonthlySummary summary = reportService.summarize(year, month);

        monthLabel.setText(String.format("%tB %tY", selectedMonth, selectedMonth));
        income.setText(money(summary.getIncome()));
        expenses.setText(money(summary.getExpenses()));
        net.setText(money(summary.getNet()));

        for (int i = 0; i < categories.length; i++) {
            categoryValues[i].setText(money(summary.getCategoryTotal(categories[i])));
        }
    }

    private String money(double amount) {
        return String.format("₱%,.2f", amount);
    }

    public JButton getBackButton() {
        return backButton;
    }
}