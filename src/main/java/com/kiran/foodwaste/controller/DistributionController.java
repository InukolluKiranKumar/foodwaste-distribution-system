package com.kiran.foodwaste.controller;

import com.kiran.foodwaste.dto.ClaimRequest;
import com.kiran.foodwaste.entity.Distribution;
import com.kiran.foodwaste.service.DistributionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DistributionController {

    private final DistributionService distributionService;

    public DistributionController(DistributionService distributionService) {
        this.distributionService = distributionService;
    }

    // A recipient NGO claims an available donation
    @PostMapping("/donations/{donationId}/claim")
    public ResponseEntity<Distribution> claimDonation(@PathVariable Long donationId,
                                                        @Valid @RequestBody ClaimRequest request) {
        Distribution distribution = distributionService.claimDonation(donationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(distribution);
    }

    @PutMapping("/distributions/{id}/complete")
    public ResponseEntity<Distribution> completeDistribution(@PathVariable Long id) {
        return ResponseEntity.ok(distributionService.completeDistribution(id));
    }

    @PutMapping("/distributions/{id}/cancel")
    public ResponseEntity<Distribution> cancelDistribution(@PathVariable Long id) {
        return ResponseEntity.ok(distributionService.cancelDistribution(id));
    }

    @GetMapping("/distributions")
    public ResponseEntity<List<Distribution>> getAllDistributions() {
        return ResponseEntity.ok(distributionService.getAllDistributions());
    }

    @GetMapping("/distributions/{id}")
    public ResponseEntity<Distribution> getDistributionById(@PathVariable Long id) {
        return ResponseEntity.ok(distributionService.getDistributionById(id));
    }

    @GetMapping("/recipients/{recipientId}/distributions")
    public ResponseEntity<List<Distribution>> getDistributionsByRecipient(@PathVariable Long recipientId) {
        return ResponseEntity.ok(distributionService.getDistributionsByRecipient(recipientId));
    }
}
