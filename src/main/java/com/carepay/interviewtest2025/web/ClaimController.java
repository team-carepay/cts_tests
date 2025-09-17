package com.carepay.interviewtest2025.web;

import com.carepay.interviewtest2025.dto.*;
import com.carepay.interviewtest2025.exceptions.ClaimNotFoundException;
import com.carepay.interviewtest2025.service.ClaimService;
import jakarta.validation.Valid;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {
    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse createClaim(@Valid @RequestBody ClaimCreateRequest request) {
        return claimService.createClaim(request);
    }

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimItemResponse addItem(@PathVariable Long id, @Valid @RequestBody ClaimItemCreateRequest request) {
        return claimService.addItemToClaim(id, request);
    }

    @GetMapping("/{id}")
    public ClaimResponse getClaim(@PathVariable Long id) {
        return claimService.getClaim(id);
    }


    @ExceptionHandler(ClaimNotFoundException.class)
    public ResponseEntity<ErrorDto> handleClaimNotFoundException(ClaimNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new ErrorDto(exception.getMessage())
        );
    }
}
