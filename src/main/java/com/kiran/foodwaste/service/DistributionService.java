package com.kiran.foodwaste.service;

import com.kiran.foodwaste.dto.ClaimRequest;
import com.kiran.foodwaste.entity.Distribution;
import com.kiran.foodwaste.entity.FoodDonation;
import com.kiran.foodwaste.entity.Recipient;
import com.kiran.foodwaste.enums.DistributionStatus;
import com.kiran.foodwaste.enums.DonationStatus;
import com.kiran.foodwaste.exception.InvalidOperationException;
import com.kiran.foodwaste.exception.ResourceNotFoundException;
import com.kiran.foodwaste.repository.DistributionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class DistributionService {

    private final DistributionRepository distributionRepository;
    private final FoodDonationService donationService;
    private final RecipientService recipientService;

    public DistributionService(DistributionRepository distributionRepository,
                                FoodDonationService donationService,
                                RecipientService recipientService) {
        this.distributionRepository = distributionRepository;
        this.donationService = donationService;
        this.recipientService = recipientService;
    }

    // A recipient NGO claims an available donation. Flips the donation to CLAIMED
    // and creates a Distribution record tracking pickup through completion.
    @Transactional
    public Distribution claimDonation(Long donationId, ClaimRequest request) {
        FoodDonation donation = donationService.getDonationById(donationId);

        if (donation.getStatus() == DonationStatus.EXPIRED
                || donation.getExpiryTime().isBefore(LocalDateTime.now(ZoneId.of("Asia/Kolkata")))) {
            donation.setStatus(DonationStatus.EXPIRED);
            throw new InvalidOperationException("This donation has expired and can no longer be claimed");
        }
        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new InvalidOperationException(
                    "Donation is not available for claiming. Current status: " + donation.getStatus());
        }

        Recipient recipient = recipientService.getRecipientById(request.getRecipientId());

        donation.setStatus(DonationStatus.CLAIMED);

        Distribution distribution = new Distribution(donation, recipient);
        return distributionRepository.save(distribution);
    }

    // Marks a claimed donation as physically picked up and distributed.
    @Transactional
    public Distribution completeDistribution(Long distributionId) {
        Distribution distribution = getDistributionById(distributionId);
        if (distribution.getStatus() != DistributionStatus.PENDING_PICKUP) {
            throw new InvalidOperationException(
                    "Only PENDING_PICKUP distributions can be completed. Current status: " + distribution.getStatus());
        }
        distribution.setStatus(DistributionStatus.COMPLETED);
        distribution.setDistributedAt(LocalDateTime.now(ZoneId.of("Asia/Kolkata")));
        distribution.getDonation().setStatus(DonationStatus.DISTRIBUTED);
        return distributionRepository.save(distribution);
    }

    // Cancels a pending pickup and releases the donation back to AVAILABLE (if not expired).
    @Transactional
    public Distribution cancelDistribution(Long distributionId) {
        Distribution distribution = getDistributionById(distributionId);
        if (distribution.getStatus() != DistributionStatus.PENDING_PICKUP) {
            throw new InvalidOperationException(
                    "Only PENDING_PICKUP distributions can be cancelled. Current status: " + distribution.getStatus());
        }
        distribution.setStatus(DistributionStatus.CANCELLED);

        FoodDonation donation = distribution.getDonation();
        if (donation.getExpiryTime().isAfter(LocalDateTime.now(ZoneId.of("Asia/Kolkata")))) {
            donation.setStatus(DonationStatus.AVAILABLE);
        } else {
            donation.setStatus(DonationStatus.EXPIRED);
        }
        return distributionRepository.save(distribution);
    }

    public List<Distribution> getAllDistributions() {
        return distributionRepository.findAll();
    }

    public Distribution getDistributionById(Long id) {
        return distributionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Distribution not found with id: " + id));
    }

    public List<Distribution> getDistributionsByRecipient(Long recipientId) {
        recipientService.getRecipientById(recipientId); // validates the recipient exists
        return distributionRepository.findByRecipientId(recipientId);
    }
}
