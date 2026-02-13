package com.pcstore.pcstore.repository;

import com.pcstore.pcstore.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}