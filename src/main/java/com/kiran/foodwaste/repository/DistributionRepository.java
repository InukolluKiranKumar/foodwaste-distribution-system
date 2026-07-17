package com.kiran.foodwaste.repository;

import com.kiran.foodwaste.entity.Distribution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DistributionRepository extends JpaRepository<Distribution, Long> {

    List<Distribution> findByRecipientId(Long recipientId);

    Optional<Distribution> findByDonationId(Long donationId);
}
