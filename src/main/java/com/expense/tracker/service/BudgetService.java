package com.expense.tracker.service;

import com.expense.tracker.entity.Budget;
import com.expense.tracker.entity.Transaction;
import com.expense.tracker.repository.BudgetRepository;
import com.expense.tracker.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    public BudgetService(BudgetRepository budgetRepository,
                         TransactionRepository transactionRepository) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
    }

    public Budget setBudget(Budget budget) {
        return budgetRepository.save(budget);
    }

    public List<Budget> getBudgetsByMonth(Integer month, Integer year) {
        return budgetRepository.findByMonthAndYear(month, year);
    }

    public Map<String, String> checkBudgetAlerts(int month, int year) {
        Map<String, String> alerts = new HashMap<>();
        List<Budget> budgets = budgetRepository.findByMonthAndYear(month, year);

        for (Budget budget : budgets) {
            List<Transaction> transactions = transactionRepository
                    .findByCategoryId(budget.getCategory().getId());

            BigDecimal totalSpent = transactions.stream()
                    .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE)
                    .filter(t -> t.getDate().getMonthValue() == month)
                    .filter(t -> t.getDate().getYear() == year)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalSpent.compareTo(budget.getMonthlyLimit()) > 0) {
                alerts.put(budget.getCategory().getName(),
                        "EXCEEDED! Spent " + totalSpent +
                                " of " + budget.getMonthlyLimit() + " budget");
            } else {
                alerts.put(budget.getCategory().getName(),
                        "OK! Spent " + totalSpent +
                                " of " + budget.getMonthlyLimit() + " budget");
            }
        }
        return alerts;
    }
}