package com.carepay.interviewtest2025.dto;

import com.carepay.interviewtest2025.model.ClaimStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ClaimCreateRequest {
    @NotBlank(message = "Policy number is required")
    private String policyNumber;

    @NotBlank(message = "Claimant name is required")
    private String claimantName;

    private ClaimStatus status = ClaimStatus.OPEN;

    @Valid
    private List<ClaimItemCreateRequest> items = new ArrayList<>();

}