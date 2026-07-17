package com.kiran.foodwaste.repository;

import com.kiran.foodwaste.entity.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    boolean existsByEmail(String email);
}
