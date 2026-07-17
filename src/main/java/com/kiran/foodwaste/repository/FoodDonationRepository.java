package com.kiran.foodwaste.repository;

import com.kiran.foodwaste.entity.FoodDonation;
import com.kiran.foodwaste.enums.DonationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FoodDonationRepository extends JpaRepository<FoodDonation, Long> {

    List<FoodDonation> findByStatus(DonationStatus status);

    List<FoodDonation> findByDonorId(Long donorId);

    // Used by the expiry sweep to find AVAILABLE donations that have passed their expiry time
    List<FoodDonation> findByStatusAndExpiryTimeBefore(DonationStatus status, LocalDateTime now);
}
