package com.evwarranty.warrantyclaim.model.dto.response;

import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimHistoryResponse {

    private Long id;
    private ClaimStatus previousStatus;
    private ClaimStatus newStatus;
    private String action;
    private String notes;
    private String changedBy;
    private LocalDateTime changedAt;
}