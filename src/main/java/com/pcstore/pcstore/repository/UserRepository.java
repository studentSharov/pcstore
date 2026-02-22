// src/main/java/com/pcstore/pcstore/repository/UserRepository.java
package com.pcstore.pcstore.repository;

import com.pcstore.pcstore.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
}
