package com.carepay.interviewtest2025.service;

import com.carepay.interviewtest2025.dto.ClaimCreateRequest;
import com.carepay.interviewtest2025.dto.ClaimItemCreateRequest;
import com.carepay.interviewtest2025.dto.ClaimItemResponse;
import com.carepay.interviewtest2025.dto.ClaimResponse;
import com.carepay.interviewtest2025.model.Claim;
import com.carepay.interviewtest2025.model.ClaimItem;
import com.carepay.interviewtest2025.repository.ClaimItemRepository;
import com.carepay.interviewtest2025.repository.ClaimRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClaimService {
    private final ClaimRepository claimRepository;
    private final ClaimItemRepository itemRepository;


public ClaimService(ClaimRepository claimRepository, ClaimItemRepository itemRepository) {
        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
    }


    /**
     * Creates a new claim along with its associated items.
     *
     * @param req the request object containing claim details and items
     * @return the created claim as a response DTO
     */
    @Transactional
    public ClaimResponse createClaim (ClaimCreateRequest req){
        Claim claim = new Claim();
        claim.setPolicyNumber(req.getPolicyNumber());
        claim.setClaimantName(req.getClaimantName());
        claim.setStatus(req.getStatus());


        if (req.getItems() != null) {
            for (ClaimItemCreateRequest i : req.getItems()) {
                ClaimItem item = new ClaimItem();
                item.setDescription(i.getDescription());
                item.setAmount(i.getAmount());
                item.setStatus(i.getStatus());
                claim.addItem(item);
            }
        }


        Claim saved = claimRepository.save(claim);
        return toResponse(saved);
    }

    /**
     * Retrieves a claim by its unique identifier.
     *
     * @param id the unique identifier of the claim
     * @return the claim details as a response DTO
     * @throws ResponseStatusException if the claim is not found
     */
    public ClaimResponse getClaim (Long id){
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Claim not found: " + id));
        return toResponse(claim);
    }

    /**
     * Adds a new item to an existing claim.
     *
     * @param claimId the unique identifier of the claim to which the item will be added
     * @param req the request object containing item details
     * @return the created claim item as a response DTO
     * @throws ResponseStatusException if the claim is not found
     */
    @Transactional
    public ClaimItemResponse addItemToClaim(Long claimId, ClaimItemCreateRequest req) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Claim not found: " + claimId));

        ClaimItem item = new ClaimItem();
        item.setDescription(req.getDescription());
        item.setAmount(req.getAmount());
        item.setStatus(req.getStatus());
        claim.addItem(item);

        ClaimItem savedItem = itemRepository.save(item);
        return new ClaimItemResponse(savedItem.getId(), savedItem.getDescription(), savedItem.getAmount(), savedItem.getStatus());
    }


    /**
     * Maps a Claim entity to a ClaimResponse DTO.
     *
     * @param claim the claim entity to map
     * @return the mapped response DTO
     */
    private ClaimResponse toResponse (Claim claim){
        List<ClaimItemResponse> items = claim.getItems().stream()
                .map(ci -> new ClaimItemResponse(ci.getId(), ci.getDescription(), ci.getAmount(), ci.getStatus()))
                .collect(Collectors.toList());
        return new ClaimResponse(
                claim.getId(),
                claim.getPolicyNumber(),
                claim.getClaimantName(),
                claim.getStatus(),
                claim.getCreatedAt(),
                items
        );
    }
}
