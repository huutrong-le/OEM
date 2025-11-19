package com.evwarranty.warrantyclaim.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimDetailResponse {

    private ClaimResponse claim;
    private VehicleResponse vehicle;  // From Vehicle Service
    private List<ClaimHistoryResponse> history;
}