package com.pcstore.pcstore.repository;

import com.pcstore.pcstore.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory_Id(Long categoryId);

    boolean existsByNameIgnoreCase(String name);
}
