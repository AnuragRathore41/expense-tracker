package com.expense.tracker.repository;

import com.expense.tracker.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Find all transactions by type (INCOME or EXPENSE)
    List<Transaction> findByType(Transaction.TransactionType type);

    // Find transactions between two dates
    List<Transaction> findByDateBetween(LocalDate startDate, LocalDate endDate);

    // Find transactions by category
    List<Transaction> findByCategoryId(Long categoryId);

    // Get monthly summary - total spent per category
    @Query("SELECT t.category.name, SUM(t.amount) FROM Transaction t " +
            "WHERE MONTH(t.date) = :month AND YEAR(t.date) = :year " +
            "AND t.type = 'EXPENSE' GROUP BY t.category.name")
    List<Object[]> getMonthlySummary(int month, int year);
}