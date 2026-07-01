package com.expense.tracker.controller;

import com.expense.tracker.entity.Transaction;
import com.expense.tracker.repository.TransactionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final TransactionRepository transactionRepository;

    public DashboardController(
            TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // GET Dashboard Summary
    // URL: http://localhost:8080/api/dashboard?month=7&year=2026
    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboard(
            @RequestParam int month,
            @RequestParam int year) {

        // Get transactions for this month
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(
                startDate.lengthOfMonth());

        List<Transaction> transactions = transactionRepository
                .findByDateBetween(startDate, endDate);

        // Calculate totals
        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getType() ==
                        Transaction.TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpense = transactions.stream()
                .filter(t -> t.getType() ==
                        Transaction.TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netBalance = totalIncome.subtract(totalExpense);

        // Category wise spending
        Map<String, BigDecimal> categorySpending = new HashMap<>();
        for (Transaction t : transactions) {
            if (t.getType() == Transaction.TransactionType.EXPENSE
                    && t.getCategory() != null) {
                String catName = t.getCategory().getName();
                categorySpending.merge(catName, t.getAmount(),
                        BigDecimal::add);
            }
        }

        // Find top spending category
        String topCategory = categorySpending.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("No expenses yet");

        // Build response
        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("month", month);
        dashboard.put("year", year);
        dashboard.put("totalIncome", totalIncome);
        dashboard.put("totalExpense", totalExpense);
        dashboard.put("netBalance", netBalance);
        dashboard.put("totalTransactions", transactions.size());
        dashboard.put("topSpendingCategory", topCategory);
        dashboard.put("categoryWiseSpending", categorySpending);
        dashboard.put("savingsRate",
                totalIncome.compareTo(BigDecimal.ZERO) > 0 ?
                        netBalance.multiply(new BigDecimal("100"))
                                .divide(totalIncome, 2,
                                        java.math.RoundingMode.HALF_UP) + "%" :
                        "0%");

        return ResponseEntity.ok(dashboard);
    }
}