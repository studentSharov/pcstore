// src/main/java/com/pcstore/pcstore/config/DbUserDetailsService.java
package com.pcstore.pcstore.config;

import com.pcstore.pcstore.entity.AppUser;
import com.pcstore.pcstore.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DbUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public DbUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser u = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // Spring ожидает "ROLE_..."
        String role = u.getRole();
        if (role == null || role.isBlank()) role = "USER";
        String granted = role.startsWith("ROLE_") ? role : ("ROLE_" + role);

        return org.springframework.security.core.userdetails.User.builder()
                .username(u.getUsername())
                .password(u.getPasswordHash())
                .disabled(!u.isEnabled())
                .authorities(List.of(new SimpleGrantedAuthority(granted)))
                .build();
    }
}
