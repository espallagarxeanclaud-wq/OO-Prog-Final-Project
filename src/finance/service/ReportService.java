package src.finance.service;

import finance.model.Transaction;
import finance.service.TransactionService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

public class ReportService {
    private final TransactionService transactions;

    public ReportService(TransactionService transactions) {
        this.transactions = transactions;
    }

    public MonthlySummary summarize(YearMonth month) {
        MonthlySummary summary = new MonthlySummary();
        for (Transaction tx : transactions.getTransactions()) {
            YearMonth transactionMonth = YearMonth.from(LocalDate.parse(tx.getDate()));
            if (!month.equals(transactionMonth)) continue;

            BigDecimal amount = BigDecimal.valueOf(tx.getAmount());
            if ("Income".equals(tx.getType())) {
                summary.income = summary.income.add(amount);
            } else if ("Expense".equals(tx.getType())) {
                summary.expenses = summary.expenses.add(amount);
                summary.byCategory.merge(tx.getCategory(), amount, BigDecimal::add);
            }
        }
        return summary;
    }

    public static class MonthlySummary {
        private BigDecimal income = BigDecimal.ZERO;
        private BigDecimal expenses = BigDecimal.ZERO;
        private final Map<String, BigDecimal> byCategory = new HashMap<>();

        public BigDecimal getIncome() { return income; }
        public BigDecimal getExpenses() { return expenses; }
        public BigDecimal getNet() { return income.subtract(expenses); }
        public BigDecimal getCategoryTotal(String category) {
            return byCategory.getOrDefault(category, BigDecimal.ZERO);
        }
    }
}
