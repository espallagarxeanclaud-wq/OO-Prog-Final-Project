package src.finance.ui;

import src.finance.service.ReportService;
import java.awt.*;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;

public class ReportPanel extends JPanel {
    private final ReportService reportService;
    private YearMonth selectedMonth = YearMonth.now();
    private final DateTimeFormatter monthFormat =
        DateTimeFormatter.ofPattern("MMMM yyyy");

    private final JLabel monthLabel = new JLabel();
    private final JLabel income = new JLabel("", JLabel.RIGHT);
    private final JLabel expenses = new JLabel("", JLabel.RIGHT);
    private final JLabel net = new JLabel("", JLabel.RIGHT);
    private final Map<String, JLabel> categoryValues = new LinkedHashMap<>();
    private final JButton backButton = new JButton("Back to dashboard");

    public ReportPanel(ReportService reportService) {
        this.reportService = reportService;
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Monthly Financial Summary", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 60));
        add(title, BorderLayout.NORTH);

        JButton previous = new JButton("Previous");
        JButton next = new JButton("Next");

        previous.addActionListener(e -> {
            selectedMonth = selectedMonth.minusMonths(1);
            refreshReport();
        });

        next.addActionListener(e -> {
            selectedMonth = selectedMonth.plusMonths(1);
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

        String[] categories = {
            "Food", "Transportation", "Education", "Bills",
            "Entertainment", "Shopping", "Other Expenses"
        };

        for (String category : categories) {
            JLabel value = new JLabel("", JLabel.RIGHT);
            categoryValues.put(category, value);
            categoryPanel.add(new JLabel(category));
            categoryPanel.add(value);
        }

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.add(monthBar, BorderLayout.NORTH);
        body.add(totals, BorderLayout.CENTER);
        body.add(categoryPanel, BorderLayout.SOUTH);

        JPanel middle = new JPanel(new FlowLayout(FlowLayout.CENTER));
        middle.add(body);
        add(middle, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.add(backButton);
        add(footer, BorderLayout.SOUTH);

        refreshReport();
    }

    public void refreshReport() {
        ReportService.MonthlySummary summary = reportService.summarize(selectedMonth);

        monthLabel.setText(selectedMonth.format(monthFormat));
        income.setText(money(summary.getIncome()));
        expenses.setText(money(summary.getExpenses()));
        net.setText(money(summary.getNet()));

        categoryValues.forEach((category, label) ->
            label.setText(money(summary.getCategoryTotal(category))));
    }

    private String money(BigDecimal amount) {
        return String.format(Locale.US, "₱%,.2f", amount);
    }

    public JButton getBackButton() {
        return backButton;
    }
}