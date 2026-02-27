package com.carepay.interviewtest2025.service;

import com.carepay.interviewtest2025.dto.ClaimCreateRequest;
import com.carepay.interviewtest2025.dto.ClaimItemCreateRequest;
import com.carepay.interviewtest2025.dto.ClaimItemResponse;
import com.carepay.interviewtest2025.dto.ClaimResponse;
import com.carepay.interviewtest2025.model.Claim;
import com.carepay.interviewtest2025.model.ClaimItem;
import com.carepay.interviewtest2025.model.ClaimItemStatus;
import com.carepay.interviewtest2025.model.ClaimStatus;
import com.carepay.interviewtest2025.repository.ClaimItemRepository;
import com.carepay.interviewtest2025.repository.ClaimRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private ClaimItemRepository itemRepository;

    @InjectMocks
    private ClaimService claimService;

    @Test
    void testCreateClaim() {
        // Arrange
        ClaimItemCreateRequest itemReq = new ClaimItemCreateRequest("Item 1", new BigDecimal("50.00"), ClaimItemStatus.PENDING);
        ClaimCreateRequest request = new ClaimCreateRequest("POL-001", "John Doe", ClaimStatus.OPEN, List.of(itemReq));

        Claim savedClaim = new Claim();
        savedClaim.setId(10L);
        savedClaim.setPolicyNumber("POL-001");
        savedClaim.setClaimantName("John Doe");
        savedClaim.setStatus(ClaimStatus.OPEN);
        
        ClaimItem item = new ClaimItem();
        item.setId(101L);
        item.setDescription("Item 1");
        item.setAmount(new BigDecimal("50.00"));
        item.setStatus(ClaimItemStatus.PENDING);
        savedClaim.addItem(item);

        when(claimRepository.save(any(Claim.class))).thenReturn(savedClaim);

        // Act
        ClaimResponse response = claimService.createClaim(request);

        // Assert
        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getClaimantName()).isEqualTo("John Doe");
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getDescription()).isEqualTo("Item 1");
        verify(claimRepository, times(1)).save(any(Claim.class));
    }

    @Test
    void testGetClaimSuccess() {
        // Arrange
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setPolicyNumber("POL-1");
        claim.setClaimantName("Jane Doe");
        claim.setStatus(ClaimStatus.OPEN);
        
        when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));

        // Act
        ClaimResponse response = claimService.getClaim(1L);

        // Assert
        assertThat(response.getClaimantName()).isEqualTo("Jane Doe");
    }

    @Test
    void testGetClaimNotFound() {
        // Arrange
        when(claimRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> claimService.getClaim(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Claim not found: 1");
    }

    @Test
    void testAddItemToClaimSuccess() {
        // Arrange
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setItems(new ArrayList<>());
        
        ClaimItemCreateRequest request = new ClaimItemCreateRequest("New Item", new BigDecimal("20.00"), ClaimItemStatus.PENDING);
        
        ClaimItem savedItem = new ClaimItem();
        savedItem.setId(100L);
        savedItem.setDescription("New Item");
        savedItem.setAmount(new BigDecimal("20.00"));
        savedItem.setStatus(ClaimItemStatus.PENDING);

        when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));
        when(itemRepository.save(any(ClaimItem.class))).thenReturn(savedItem);

        // Act
        ClaimItemResponse response = claimService.addItemToClaim(1L, request);

        // Assert
        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getDescription()).isEqualTo("New Item");
        verify(itemRepository, times(1)).save(any(ClaimItem.class));
        assertThat(claim.getItems()).hasSize(1);
    }

    @Test
    void testAddItemToClaimNotFound() {
        // Arrange
        when(claimRepository.findById(1L)).thenReturn(Optional.empty());
        ClaimItemCreateRequest request = new ClaimItemCreateRequest("New Item", new BigDecimal("20.00"), ClaimItemStatus.PENDING);

        // Act & Assert
        assertThatThrownBy(() -> claimService.addItemToClaim(1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Claim not found: 1");
    }
}
