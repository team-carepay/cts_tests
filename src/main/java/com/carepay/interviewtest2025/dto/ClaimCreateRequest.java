package com.carepay.interviewtest2025.dto;

import com.carepay.interviewtest2025.model.ClaimStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ClaimCreateRequest {
    @NotBlank
    private String policyNumber;

    @NotBlank
    private String claimantName;

    private ClaimStatus status = ClaimStatus.OPEN;

    @Valid
    private List<ClaimItemCreateRequest> items = new ArrayList<>();

}
