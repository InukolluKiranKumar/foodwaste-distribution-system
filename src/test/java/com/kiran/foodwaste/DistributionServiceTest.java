package com.kiran.foodwaste;

import com.kiran.foodwaste.dto.ClaimRequest;
import com.kiran.foodwaste.entity.Distribution;
import com.kiran.foodwaste.entity.FoodDonation;
import com.kiran.foodwaste.entity.Recipient;
import com.kiran.foodwaste.enums.DonationStatus;
import com.kiran.foodwaste.exception.InvalidOperationException;
import com.kiran.foodwaste.repository.DistributionRepository;
import com.kiran.foodwaste.service.DistributionService;
import com.kiran.foodwaste.service.FoodDonationService;
import com.kiran.foodwaste.service.RecipientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DistributionServiceTest {

    @Mock
    private DistributionRepository distributionRepository;
    @Mock
    private FoodDonationService donationService;
    @Mock
    private RecipientService recipientService;

    private DistributionService distributionService;

    @BeforeEach
    void setUp() {
        distributionService = new DistributionService(distributionRepository, donationService, recipientService);
    }

    @Test
    void claimDonation_succeedsWhenDonationIsAvailable() {
        FoodDonation donation = new FoodDonation();
        donation.setId(1L);
        donation.setStatus(DonationStatus.AVAILABLE);
        donation.setExpiryTime(LocalDateTime.now().plusHours(2));

        Recipient recipient = new Recipient();
        recipient.setId(5L);

        ClaimRequest request = new ClaimRequest();
        request.setRecipientId(5L);

        when(donationService.getDonationById(1L)).thenReturn(donation);
        when(recipientService.getRecipientById(5L)).thenReturn(recipient);
        when(distributionRepository.save(any(Distribution.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Distribution result = distributionService.claimDonation(1L, request);

        assertEquals(DonationStatus.CLAIMED, donation.getStatus());
        assertEquals(recipient, result.getRecipient());
    }

    @Test
    void claimDonation_throwsWhenDonationAlreadyClaimed() {
        FoodDonation donation = new FoodDonation();
        donation.setId(1L);
        donation.setStatus(DonationStatus.CLAIMED);
        donation.setExpiryTime(LocalDateTime.now().plusHours(2));

        ClaimRequest request = new ClaimRequest();
        request.setRecipientId(5L);

        when(donationService.getDonationById(1L)).thenReturn(donation);

        assertThrows(InvalidOperationException.class,
                () -> distributionService.claimDonation(1L, request));
    }

    @Test
    void claimDonation_throwsWhenDonationExpired() {
        FoodDonation donation = new FoodDonation();
        donation.setId(1L);
        donation.setStatus(DonationStatus.AVAILABLE);
        donation.setExpiryTime(LocalDateTime.now().minusHours(1));

        ClaimRequest request = new ClaimRequest();
        request.setRecipientId(5L);

        when(donationService.getDonationById(1L)).thenReturn(donation);

        assertThrows(InvalidOperationException.class,
                () -> distributionService.claimDonation(1L, request));
    }
}
