package com.kiran.foodwaste.service;

import com.kiran.foodwaste.dto.RecipientRequest;
import com.kiran.foodwaste.entity.Recipient;
import com.kiran.foodwaste.exception.InvalidOperationException;
import com.kiran.foodwaste.exception.ResourceNotFoundException;
import com.kiran.foodwaste.repository.RecipientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecipientService {

    private final RecipientRepository recipientRepository;

    public RecipientService(RecipientRepository recipientRepository) {
        this.recipientRepository = recipientRepository;
    }

    @Transactional
    public Recipient createRecipient(RecipientRequest request) {
        if (recipientRepository.existsByEmail(request.getEmail())) {
            throw new InvalidOperationException("A recipient with email " + request.getEmail() + " already exists");
        }
        Recipient recipient = new Recipient(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getAddress(),
                request.getDailyCapacity()
        );
        return recipientRepository.save(recipient);
    }

    public List<Recipient> getAllRecipients() {
        return recipientRepository.findAll();
    }

    public Recipient getRecipientById(Long id) {
        return recipientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipient not found with id: " + id));
    }

    @Transactional
    public Recipient updateRecipient(Long id, RecipientRequest request) {
        Recipient recipient = getRecipientById(id);
        recipient.setName(request.getName());
        recipient.setEmail(request.getEmail());
        recipient.setPhone(request.getPhone());
        recipient.setAddress(request.getAddress());
        recipient.setDailyCapacity(request.getDailyCapacity());
        return recipientRepository.save(recipient);
    }

    @Transactional
    public void deleteRecipient(Long id) {
        Recipient recipient = getRecipientById(id);
        recipientRepository.delete(recipient);
    }
}
