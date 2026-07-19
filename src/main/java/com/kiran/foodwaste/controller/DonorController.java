package com.kiran.foodwaste.controller;

import com.kiran.foodwaste.dto.DonorRequest;
import com.kiran.foodwaste.dto.LoginRequest;
import com.kiran.foodwaste.dto.SetPasswordRequest;
import com.kiran.foodwaste.entity.Donor;
import com.kiran.foodwaste.service.DonorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donors")
public class DonorController {

    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @PostMapping
    public ResponseEntity<Donor> createDonor(@Valid @RequestBody DonorRequest request) {
        Donor created = donorService.createDonor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Donor>> getAllDonors() {
        return ResponseEntity.ok(donorService.getAllDonors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Donor> getDonorById(@PathVariable Long id) {
        return ResponseEntity.ok(donorService.getDonorById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Donor> updateDonor(@PathVariable Long id, @Valid @RequestBody DonorRequest request) {
        return ResponseEntity.ok(donorService.updateDonor(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonor(@PathVariable Long id) {
        donorService.deleteDonor(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<Donor> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(donorService.login(request));
    }

    @PutMapping("/{id}/set-password")
    public ResponseEntity<Donor> setPassword(@PathVariable Long id, @Valid @RequestBody SetPasswordRequest request) {
        return ResponseEntity.ok(donorService.setPassword(id, request.getPassword()));
    }
}
