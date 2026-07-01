package com.expense.tracker.controller;

import com.expense.tracker.entity.Transaction;
import com.expense.tracker.service.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // GET all transactions
    // URL: http://localhost:8080/api/transactions
    @GetMapping
    public List<Transaction> getAllTransactions() {
        return transactionService.getAllTransactions();
    }

    // GET transactions by type
    // URL: http://localhost:8080/api/transactions/type/EXPENSE
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Transaction>> getByType(
            @PathVariable Transaction.TransactionType type) {
        return ResponseEntity.ok(transactionService.getByType(type));
    }

    // GET transactions by date range
    // URL: http://localhost:8080/api/transactions/range?start=2026-07-01&end=2026-07-31
    @GetMapping("/range")
    public ResponseEntity<List<Transaction>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate end) {
        return ResponseEntity.ok(
                transactionService.getByDateRange(start, end));
    }

    // GET transactions by category
    // URL: http://localhost:8080/api/transactions/category/1
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Transaction>> getByCategory(
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(
                transactionService.getByCategory(categoryId));
    }

    // GET monthly summary
    // URL: http://localhost:8080/api/transactions/summary?month=7&year=2026
    @GetMapping("/summary")
    public ResponseEntity<List<Object[]>> getMonthlySummary(
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(
                transactionService.getMonthlySummary(month, year));
    }

    // POST add new transaction
    @PostMapping
    public ResponseEntity<Transaction> addTransaction(
            @RequestBody Transaction transaction) {
        return ResponseEntity.ok(
                transactionService.addTransaction(transaction));
    }

    // DELETE transaction
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTransaction(
            @PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.ok("Transaction deleted successfully!");
    }
}