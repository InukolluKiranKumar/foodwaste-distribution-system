package com.kiran.foodwaste.service;

import com.kiran.foodwaste.dto.LoginRequest;
import com.kiran.foodwaste.dto.RecipientRequest;
import com.kiran.foodwaste.entity.Recipient;
import com.kiran.foodwaste.exception.InvalidOperationException;
import com.kiran.foodwaste.exception.ResourceNotFoundException;
import com.kiran.foodwaste.repository.RecipientRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecipientService {

    private final RecipientRepository recipientRepository;
    private final PasswordEncoder passwordEncoder;

    public RecipientService(RecipientRepository recipientRepository, PasswordEncoder passwordEncoder) {
        this.recipientRepository = recipientRepository;
        this.passwordEncoder = passwordEncoder;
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
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            recipient.setPassword(passwordEncoder.encode(request.getPassword()));
        }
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

    public Recipient login(LoginRequest request) {
        Recipient recipient = recipientRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidOperationException("No account found with that email"));
        if (recipient.getPassword() == null) {
            throw new InvalidOperationException(
                    "This account doesn't have a password yet. Use 'Set a password' first.");
        }
        if (!passwordEncoder.matches(request.getPassword(), recipient.getPassword())) {
            throw new InvalidOperationException("Incorrect password");
        }
        return recipient;
    }

    @Transactional
    public Recipient setPassword(Long id, String rawPassword) {
        Recipient recipient = getRecipientById(id);
        recipient.setPassword(passwordEncoder.encode(rawPassword));
        return recipientRepository.save(recipient);
    }
}
