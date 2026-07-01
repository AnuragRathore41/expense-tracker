package com.expense.tracker.repository;

import com.expense.tracker.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // JpaRepository gives us these methods FREE:
    // save()      → Insert or Update
    // findAll()   → Get all categories
    // findById()  → Get one category
    // delete()    → Delete category

    // Custom method — find category by name
    Optional<Category> findByName(String name);
}