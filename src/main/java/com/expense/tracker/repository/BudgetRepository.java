package com.expense.tracker.repository;

import com.expense.tracker.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    // Find budget for specific category, month and year
    Optional<Budget> findByCategoryIdAndMonthAndYear(
            Long categoryId, Integer month, Integer year
    );

    // Find all budgets for a specific month and year
    List<Budget> findByMonthAndYear(Integer month, Integer year);
}