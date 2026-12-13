
package finance.service;

import java.util.ArrayList;
import finance.model.Transaction;

public class TransactionService {

    private ArrayList<Transaction> transactions;

    // Constructor
    public TransactionService() {
        transactions = new ArrayList<Transaction>();
    }

    // Returns all transactions
    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    // Validates transaction details
    private void validateTransaction(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be empty.");
        }

        if (transaction.getTransactionId() == null ||
            transaction.getTransactionId().trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be empty.");
        }

        if (!"Income".equals(transaction.getType()) &&
            !"Expense".equals(transaction.getType())) {
            throw new IllegalArgumentException("Invalid transaction type.");
        }

        double amount = transaction.getAmount();

        if (amount <= 0 ||
            Double.isNaN(amount) ||
            Double.isInfinite(amount) ||
            java.math.BigDecimal.valueOf(amount)
                .stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException("Invalid transaction amount.");
        }

        if (transaction.getDate() == null) {
            throw new IllegalArgumentException("Date cannot be empty.");
        }

        try {
            java.time.LocalDate.parse(transaction.getDate());
        } catch (Exception error) {
            throw new IllegalArgumentException(
                "Invalid transaction date. Use YYYY-MM-DD."
            );
        }

        String category = transaction.getCategory();

        if (category == null) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }

        if (transaction.getType().equals("Income")) {

            if (!category.equals("Allowance") &&
                !category.equals("Salary") &&
                !category.equals("Business") &&
                !category.equals("Other Income")) {

                throw new IllegalArgumentException("Invalid income category.");
            }

        } else {

            if (!category.equals("Food") &&
                !category.equals("Transportation") &&
                !category.equals("Education") &&
                !category.equals("Bills") &&
                !category.equals("Entertainment") &&
                !category.equals("Shopping") &&
                !category.equals("Other Expenses")) {

                throw new IllegalArgumentException("Invalid expense category.");
            }
        }
    }

    // Adds a transaction
    public void addTransaction(Transaction transaction) {

        validateTransaction(transaction);

        if (searchTransaction(transaction.getTransactionId()) != null) {
            throw new IllegalArgumentException("Transaction ID already exists.");
        }

        transactions.add(transaction);
    }

    // Searches for a transaction using its ID
    public Transaction searchTransaction(String transactionId) {

        if (transactionId == null) {
            return null;
        }

        for (Transaction transaction : transactions) {

            if (transaction.getTransactionId().equalsIgnoreCase(transactionId)) {
                return transaction;
            }
        }

        return null;
    }

    // Updates an existing transaction
    public boolean updateTransaction(String transactionId,
                                     Transaction updatedTransaction) {

        if (transactionId == null) {
            return false;
        }

        validateTransaction(updatedTransaction);

        for (int i = 0; i < transactions.size(); i++) {

            if (transactions.get(i).getTransactionId()
                .equalsIgnoreCase(transactionId)) {

                if (!transactionId.equalsIgnoreCase(
                    updatedTransaction.getTransactionId()) &&
                    searchTransaction(updatedTransaction.getTransactionId()) != null) {

                    throw new IllegalArgumentException(
                        "Transaction ID already exists."
                    );
                }

                transactions.set(i, updatedTransaction);
                return true;
            }
        }

        return false;
    }

    // Deletes a transaction using its ID
    public boolean deleteTransaction(String transactionId) {

        if (transactionId == null) {
            return false;
        }

        for (int i = 0; i < transactions.size(); i++) {

            if (transactions.get(i).getTransactionId()
                .equalsIgnoreCase(transactionId)) {

                transactions.remove(i);
                return true;
            }
        }

        return false;
    }
}
