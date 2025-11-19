package com.evwarranty.warrantyclaim.service;

import com.evwarranty.warrantyclaim.model.dto.request.*;
import com.evwarranty.warrantyclaim.model.dto.response.*;
import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import com.evwarranty.warrantyclaim.model.enums.FaultCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface WarrantyClaimService {

    // Create and Update operations
    ClaimResponse createClaim(CreateClaimRequest request);
    ClaimResponse updateClaim(Long claimId, UpdateClaimRequest request);
    void deleteClaim(Long claimId);

    // Workflow operations
    ClaimResponse submitClaim(Long claimId);
    ClaimResponse approveClaim(Long claimId, ApprovalRequest request);
    ClaimResponse rejectClaim(Long claimId, RejectionRequest request);
    ClaimResponse startProgress(Long claimId);
    ClaimResponse completeClaim(Long claimId);
    ClaimResponse cancelClaim(Long claimId, String reason);

    // Retrieval operations
    ClaimResponse getClaimById(Long claimId);
    ClaimDetailResponse getClaimDetailById(Long claimId);
    ClaimResponse getClaimByNumber(String claimNumber);
    List<ClaimResponse> getAllClaims();
    Page<ClaimSummaryResponse> getClaimsSummary(Pageable pageable);

    // Query operations
    List<ClaimResponse> getClaimsByVehicle(Long vehicleId);
    List<ClaimResponse> getClaimsByServiceCenter(Long serviceCenterId);
    List<ClaimResponse> getClaimsByStatus(ClaimStatus status);
    List<ClaimResponse> getClaimsByFaultCategory(FaultCategory faultCategory);
    List<ClaimResponse> getClaimsByTechnician(String technicianName);
    List<ClaimResponse> getPendingClaims();
    List<ClaimResponse> getOverdueClaims(int daysOverdue);
    List<ClaimResponse> getHighValueClaims(BigDecimal threshold);

    // Search operations
    Page<ClaimSummaryResponse> searchClaims(String keyword, Pageable pageable);

    // Statistics
    Long countClaimsByStatus(ClaimStatus status);
    Long countClaimsByServiceCenter(Long serviceCenterId);
}