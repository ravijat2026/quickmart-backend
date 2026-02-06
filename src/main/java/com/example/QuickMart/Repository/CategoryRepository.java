package com.example.QuickMart.Repository;

import com.example.QuickMart.Model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,Long> {
}
