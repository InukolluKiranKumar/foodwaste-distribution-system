package com.kiran.foodwaste.controller;

import com.kiran.foodwaste.dto.FoodDonationRequest;
import com.kiran.foodwaste.entity.FoodDonation;
import com.kiran.foodwaste.service.FoodDonationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donations")
public class FoodDonationController {

    private final FoodDonationService donationService;

    public FoodDonationController(FoodDonationService donationService) {
        this.donationService = donationService;
    }

    @PostMapping
    public ResponseEntity<FoodDonation> createDonation(@Valid @RequestBody FoodDonationRequest request) {
        FoodDonation created = donationService.createDonation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<FoodDonation>> getAllDonations() {
        return ResponseEntity.ok(donationService.getAllDonations());
    }

    // Live feed of what's currently available for NGOs to claim
    @GetMapping("/available")
    public ResponseEntity<List<FoodDonation>> getAvailableDonations() {
        return ResponseEntity.ok(donationService.getAvailableDonations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoodDonation> getDonationById(@PathVariable Long id) {
        return ResponseEntity.ok(donationService.getDonationById(id));
    }

    @GetMapping("/donor/{donorId}")
    public ResponseEntity<List<FoodDonation>> getDonationsByDonor(@PathVariable Long donorId) {
        return ResponseEntity.ok(donationService.getDonationsByDonor(donorId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FoodDonation> updateDonation(@PathVariable Long id,
                                                         @Valid @RequestBody FoodDonationRequest request) {
        return ResponseEntity.ok(donationService.updateDonation(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelDonation(@PathVariable Long id) {
        donationService.cancelDonation(id);
        return ResponseEntity.noContent().build();
    }
}
