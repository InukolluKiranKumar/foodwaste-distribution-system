package com.kiran.foodwaste.service;

import com.kiran.foodwaste.dto.FoodDonationRequest;
import com.kiran.foodwaste.entity.Donor;
import com.kiran.foodwaste.entity.FoodDonation;
import com.kiran.foodwaste.enums.DonationStatus;
import com.kiran.foodwaste.exception.InvalidOperationException;
import com.kiran.foodwaste.exception.ResourceNotFoundException;
import com.kiran.foodwaste.repository.FoodDonationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class FoodDonationService {

    private final FoodDonationRepository donationRepository;
    private final DonorService donorService;

    public FoodDonationService(FoodDonationRepository donationRepository, DonorService donorService) {
        this.donationRepository = donationRepository;
        this.donorService = donorService;
    }

    @Transactional
    public FoodDonation createDonation(FoodDonationRequest request) {
        if (request.getExpiryTime().isBefore(LocalDateTime.now(ZoneId.of("Asia/Kolkata")))) {
            throw new InvalidOperationException("Expiry time must be in the future");
        }
        Donor donor = donorService.getDonorById(request.getDonorId());

        FoodDonation donation = new FoodDonation(
                donor,
                request.getFoodType(),
                request.getDescription(),
                request.getQuantity(),
                request.getUnit(),
                request.getPickupLocation(),
                request.getExpiryTime()
        );
        return donationRepository.save(donation);
    }

    public List<FoodDonation> getAllDonations() {
        return donationRepository.findAll();
    }

    // Available listings only, with any newly-expired items flipped to EXPIRED first
    public List<FoodDonation> getAvailableDonations() {
        expireOverdueDonations();
        return donationRepository.findByStatus(DonationStatus.AVAILABLE);
    }

    public FoodDonation getDonationById(Long id) {
        return donationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food donation not found with id: " + id));
    }

    public List<FoodDonation> getDonationsByDonor(Long donorId) {
        donorService.getDonorById(donorId); // validates the donor exists
        return donationRepository.findByDonorId(donorId);
    }

    @Transactional
    public FoodDonation updateDonation(Long id, FoodDonationRequest request) {
        FoodDonation donation = getDonationById(id);
        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new InvalidOperationException(
                    "Only donations with status AVAILABLE can be edited. Current status: " + donation.getStatus());
        }
        Donor donor = donorService.getDonorById(request.getDonorId());
        donation.setDonor(donor);
        donation.setFoodType(request.getFoodType());
        donation.setDescription(request.getDescription());
        donation.setQuantity(request.getQuantity());
        donation.setUnit(request.getUnit());
        donation.setPickupLocation(request.getPickupLocation());
        donation.setExpiryTime(request.getExpiryTime());
        return donationRepository.save(donation);
    }

    @Transactional
    public void cancelDonation(Long id) {
        FoodDonation donation = getDonationById(id);
        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new InvalidOperationException(
                    "Only donations with status AVAILABLE can be cancelled. Current status: " + donation.getStatus());
        }
        donation.setStatus(DonationStatus.CANCELLED);
        donationRepository.save(donation);
    }

    // Marks any AVAILABLE donation that has passed its expiry time as EXPIRED.
    @Transactional
    public void expireOverdueDonations() {
        List<FoodDonation> overdue = donationRepository
                .findByStatusAndExpiryTimeBefore(DonationStatus.AVAILABLE, LocalDateTime.now(ZoneId.of("Asia/Kolkata")));
        for (FoodDonation donation : overdue) {
            donation.setStatus(DonationStatus.EXPIRED);
        }
        if (!overdue.isEmpty()) {
            donationRepository.saveAll(overdue);
        }
    }
}
