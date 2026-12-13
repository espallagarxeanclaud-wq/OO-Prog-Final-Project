package src.finance.service;

import src.finance.model.Budget;
import finance.model.Transaction;
import finance.service.TransactionService;
import java.util.ArrayList;

public class BudgetService{
    private ArrayList<Budget> budgets = new ArrayList<>();
    private TransactionService transactionService;

    public BudgetService(TransactionService transactionService){
        this.transactionService = transactionService;
    }

    public Budget findBudget(String category, String month){
        for(Budget budget : budgets){

            if(budget.getCategory().equalsIgnoreCase(category) && budget.getMonth().equals(month)) {
                return budget;
            }
        }
        return null;
    }

    public void addBudget(Budget budget){
        if(findBudget(budget.getCategory(), budget.getMonth()) != null) {
            throw new IllegalArgumentException("Budget already exists.");
        }
        budgets.add(budget);
    }

    public void updateBudget(Budget oldBudget, Budget newBudget){
        int index = budgets.indexOf(oldBudget);
        if(index == -1){
            throw new IllegalArgumentException("Budget not found.");
        }

        Budget existing = findBudget(newBudget.getCategory(), newBudget.getMonth());

        if(existing != null && existing != oldBudget){
            throw new IllegalArgumentException("Budget already exists.");
        }
        budgets.set(index, newBudget);
    }

    public void deleteBudget(Budget budget){
        budgets.remove(budget);
    }

    public ArrayList<Budget> getBudgetsForMonth(String month){
        ArrayList<Budget> results = new ArrayList<>();
        for(Budget budget : budgets){
            if(budget.getMonth().equals(month)){
                results.add(budget);
            }
        }
        return results;
    }

    public double getTotalBudget(String month){
        double total = 0;
        for(Budget budget : budgets){
            if(budget.getMonth().equals(month)){
                total += budget.getLimit();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public double calculateSpent(String category, String month){
        double spent = 0;
        for(Transaction transaction : transactionService.getTransactions()){
            if(transaction.getType().equalsIgnoreCase("Expense")
                && transaction.getCategory().equalsIgnoreCase(category)
                && transaction.getDate().startsWith(month)){
                spent += transaction.getAmount();
            }
        }
        return Math.round(spent * 100.0) / 100.0;
    }

    public double calculateRemaining(Budget budget){
        double spent = calculateSpent(budget.getCategory(), budget.getMonth());
        return Math.round((budget.getLimit() - spent) * 100.0) / 100.0;
    }

    public String getStatus(Budget budget){
        double remaining = calculateRemaining(budget);
        if(remaining < 0){
            return "Over Budget";
        }else if(remaining == 0){
            return "Limit Reached";
        }else{
            return "Within Budget";
        }
    }

    public double getTotalExpenses(String month){

        double total = 0;

        for (Transaction transaction : transactionService.getTransactions()) {

            if(transaction.getType().equalsIgnoreCase("Expense") && transaction.getDate().startsWith(month)){
                total += transaction.getAmount();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public double getTotalRemaining(String month){
        double remaining = getTotalBudget(month) - getTotalExpenses(month);
        return Math.round(remaining * 100.0) / 100.0;
    }
}