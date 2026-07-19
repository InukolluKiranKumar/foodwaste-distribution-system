package com.kiran.foodwaste.repository;

import com.kiran.foodwaste.entity.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    boolean existsByEmail(String email);
    Optional<Recipient> findByEmail(String email);
}
