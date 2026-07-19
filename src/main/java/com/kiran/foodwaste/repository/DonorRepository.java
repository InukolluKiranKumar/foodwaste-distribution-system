package com.kiran.foodwaste.repository;

import com.kiran.foodwaste.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DonorRepository extends JpaRepository<Donor, Long> {
    boolean existsByEmail(String email);
    Optional<Donor> findByEmail(String email);
}
