package com.expense.tracker.controller;

import com.expense.tracker.entity.Budget;
import com.expense.tracker.service.BudgetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    // POST set budget
    // URL: http://localhost:8080/api/budgets
    @PostMapping
    public ResponseEntity<Budget> setBudget(@RequestBody Budget budget) {
        Budget saved = budgetService.setBudget(budget);
        return ResponseEntity.ok(saved);
    }

    // GET budgets by month
    // URL: http://localhost:8080/api/budgets?month=6&year=2026
    @GetMapping
    public ResponseEntity<List<Budget>> getBudgetsByMonth(
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return ResponseEntity.ok(budgetService.getBudgetsByMonth(month, year));
    }

    // GET budget alerts
    // URL: http://localhost:8080/api/budgets/alerts?month=6&year=2026
    @GetMapping("/alerts")
    public ResponseEntity<Map<String, String>> getBudgetAlerts(
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(budgetService.checkBudgetAlerts(month, year));
    }
}