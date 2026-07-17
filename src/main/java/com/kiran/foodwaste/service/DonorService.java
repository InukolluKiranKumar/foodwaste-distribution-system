package com.kiran.foodwaste.service;

import com.kiran.foodwaste.dto.DonorRequest;
import com.kiran.foodwaste.entity.Donor;
import com.kiran.foodwaste.exception.InvalidOperationException;
import com.kiran.foodwaste.exception.ResourceNotFoundException;
import com.kiran.foodwaste.repository.DonorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DonorService {

    private final DonorRepository donorRepository;

    public DonorService(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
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
}
