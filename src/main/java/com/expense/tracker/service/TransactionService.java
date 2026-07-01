package com.expense.tracker.service;

import com.expense.tracker.entity.Transaction;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(
            TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction addTransaction(Transaction transaction) {
        if (transaction.getAmount() == null) {
            throw new IllegalArgumentException(
                    "Amount cannot be empty!");
        }
        if (transaction.getAmount().doubleValue() <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than 0!");
        }
        if (transaction.getDate() == null) {
            throw new IllegalArgumentException(
                    "Date cannot be empty!");
        }
        if (transaction.getType() == null) {
            throw new IllegalArgumentException(
                    "Type must be INCOME or EXPENSE!");
        }
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction not found with id: " + id));
    }

    public List<Transaction> getByType(
            Transaction.TransactionType type) {
        return transactionRepository.findByType(type);
    }

    public List<Transaction> getByDateRange(
            LocalDate startDate, LocalDate endDate) {
        return transactionRepository
                .findByDateBetween(startDate, endDate);
    }

    public List<Object[]> getMonthlySummary(int month, int year) {
        return transactionRepository
                .getMonthlySummary(month, year);
    }

    public void deleteTransaction(Long id) {
        getTransactionById(id);
        transactionRepository.deleteById(id);
    }
    public List<Transaction> getByCategory(Long categoryId) {
        return transactionRepository.findByCategoryId(categoryId);
    }
}