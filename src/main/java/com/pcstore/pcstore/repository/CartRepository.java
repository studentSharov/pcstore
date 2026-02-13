package com.pcstore.pcstore.repository;

import com.pcstore.pcstore.entity.Cart;
import com.pcstore.pcstore.entity.CartStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByOwnerUsernameAndStatus(String ownerUsername, CartStatus status);
}