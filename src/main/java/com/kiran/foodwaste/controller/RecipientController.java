package com.kiran.foodwaste.controller;

import com.kiran.foodwaste.dto.LoginRequest;
import com.kiran.foodwaste.dto.RecipientRequest;
import com.kiran.foodwaste.dto.SetPasswordRequest;
import com.kiran.foodwaste.entity.Recipient;
import com.kiran.foodwaste.service.RecipientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipients")
public class RecipientController {

    private final RecipientService recipientService;

    public RecipientController(RecipientService recipientService) {
        this.recipientService = recipientService;
    }

    @PostMapping
    public ResponseEntity<Recipient> createRecipient(@Valid @RequestBody RecipientRequest request) {
        Recipient created = recipientService.createRecipient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Recipient>> getAllRecipients() {
        return ResponseEntity.ok(recipientService.getAllRecipients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recipient> getRecipientById(@PathVariable Long id) {
        return ResponseEntity.ok(recipientService.getRecipientById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Recipient> updateRecipient(@PathVariable Long id, @Valid @RequestBody RecipientRequest request) {
        return ResponseEntity.ok(recipientService.updateRecipient(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipient(@PathVariable Long id) {
        recipientService.deleteRecipient(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<Recipient> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(recipientService.login(request));
    }

    @PutMapping("/{id}/set-password")
    public ResponseEntity<Recipient> setPassword(@PathVariable Long id, @Valid @RequestBody SetPasswordRequest request) {
        return ResponseEntity.ok(recipientService.setPassword(id, request.getPassword()));
    }
}
