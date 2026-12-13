package src.finance.service;

import src.finance.model.Transaction;
import src.finance.service.TransactionService;
import java.util.ArrayList;

public class ReportService {
    private final TransactionService transactions;

    public ReportService(TransactionService transactions) {
        this.transactions = transactions;
    }

    public MonthlySummary summarize(int year, int month) {
        MonthlySummary summary = new MonthlySummary();
        String monthText = month < 10 ? "0" + month : String.valueOf(month);
        String datePrefix = year + "-" + monthText + "-";

        for (Transaction transaction : transactions.getTransactions()) {
            if (transaction.getDate().startsWith(datePrefix)) {
                summary.add(transaction);
            }
        }
        return summary;
    }

    public static class MonthlySummary {
        private long incomeCentavos;
        private long expenseCentavos;
        private final ArrayList<Transaction> expenses = new ArrayList<>();

        private void add(Transaction transaction) {
            long centavos = Math.round(transaction.getAmount() * 100);

            if ("Income".equals(transaction.getType())) {
                incomeCentavos += centavos;
            } else if ("Expense".equals(transaction.getType())) {
                expenseCentavos += centavos;
                expenses.add(transaction);
            }
        }

        public double getIncome() {
            return incomeCentavos / 100.0;
        }

        public double getExpenses() {
            return expenseCentavos / 100.0;
        }

        public double getNet() {
            return (incomeCentavos - expenseCentavos) / 100.0;
        }

        public double getCategoryTotal(String category) {
            long totalCentavos = 0;

            for (Transaction expense : expenses) {
                if (category.equals(expense.getCategory())) {
                    totalCentavos += Math.round(expense.getAmount() * 100);
                }
            }

            return totalCentavos / 100.0;
        }
    }
}