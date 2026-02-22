package com.pcstore.pcstore.repository;

import com.pcstore.pcstore.entity.Build;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BuildRepository extends JpaRepository<Build, Long> {

    @Override
    @EntityGraph(attributePaths = {"items", "items.product", "items.product.category"})
    List<Build> findAll();

    @Override
    @EntityGraph(attributePaths = {"items", "items.product", "items.product.category"})
    Optional<Build> findById(Long id);

    @EntityGraph(attributePaths = {"items", "items.product", "items.product.category"})
    List<Build> findByOwnerUsernameOrderByCreatedAtDesc(String ownerUsername);
}
