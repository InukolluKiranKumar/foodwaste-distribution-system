package com.kiran.foodwaste.repository;

import com.kiran.foodwaste.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonorRepository extends JpaRepository<Donor, Long> {
    boolean existsByEmail(String email);
}
