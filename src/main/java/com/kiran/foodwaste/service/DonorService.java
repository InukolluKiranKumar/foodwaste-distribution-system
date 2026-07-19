package com.kiran.foodwaste.service;

import com.kiran.foodwaste.dto.DonorRequest;
import com.kiran.foodwaste.dto.LoginRequest;
import com.kiran.foodwaste.entity.Donor;
import com.kiran.foodwaste.exception.InvalidOperationException;
import com.kiran.foodwaste.exception.ResourceNotFoundException;
import com.kiran.foodwaste.repository.DonorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DonorService {

    private final DonorRepository donorRepository;
    private final PasswordEncoder passwordEncoder;

    public DonorService(DonorRepository donorRepository, PasswordEncoder passwordEncoder) {
        this.donorRepository = donorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Donor createDonor(DonorRequest request) {
        if (donorRepository.existsByEmail(request.getEmail())) {
            throw new InvalidOperationException("A donor with email " + request.getEmail() + " already exists");
        }
        Donor donor = new Donor(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getDonorType(),
                request.getAddress()
        );
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            donor.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        return donorRepository.save(donor);
    }

    public List<Donor> getAllDonors() {
        return donorRepository.findAll();
    }

    public Donor getDonorById(Long id) {
        return donorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donor not found with id: " + id));
    }

    @Transactional
    public Donor updateDonor(Long id, DonorRequest request) {
        Donor donor = getDonorById(id);
        donor.setName(request.getName());
        donor.setEmail(request.getEmail());
        donor.setPhone(request.getPhone());
        donor.setDonorType(request.getDonorType());
        donor.setAddress(request.getAddress());
        return donorRepository.save(donor);
    }

    @Transactional
    public void deleteDonor(Long id) {
        Donor donor = getDonorById(id);
        donorRepository.delete(donor);
    }

    // Checks email+password. Throws if no account, no password set yet, or wrong password.
    public Donor login(LoginRequest request) {
        Donor donor = donorRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidOperationException("No account found with that email"));
        if (donor.getPassword() == null) {
            throw new InvalidOperationException(
                    "This account doesn't have a password yet. Use 'Set a password' first.");
        }
        if (!passwordEncoder.matches(request.getPassword(), donor.getPassword())) {
            throw new InvalidOperationException("Incorrect password");
        }
        return donor;
    }

    // Lets pre-existing accounts (created before login existed) set a password for the first time.
    @Transactional
    public Donor setPassword(Long id, String rawPassword) {
        Donor donor = getDonorById(id);
        donor.setPassword(passwordEncoder.encode(rawPassword));
        return donorRepository.save(donor);
    }
}
