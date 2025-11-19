package com.evwarranty.warrantyclaim.controller;

import com.evwarranty.warrantyclaim.model.dto.request.*;
import com.evwarranty.warrantyclaim.model.dto.response.*;
import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import com.evwarranty.warrantyclaim.model.enums.FaultCategory;
import com.evwarranty.warrantyclaim.service.WarrantyClaimService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/warranty-claims")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Warranty Claims", description = "Warranty claim management APIs")
public class WarrantyClaimController {

    private final WarrantyClaimService claimService;

    // ============= CREATE & UPDATE OPERATIONS =============

    @PostMapping
    @Operation(
            summary = "Create a new warranty claim",
            description = "Create a new warranty claim for a vehicle. The claim will be in DRAFT status."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Claim created successfully",
                    content = @Content(schema = @Schema(implementation = ClaimResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input data"
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Vehicle service unavailable"
            )
    })
    public ResponseEntity<ClaimResponse> createClaim(
            @Valid @RequestBody CreateClaimRequest request) {

        log.info("REST: Creating warranty claim for vehicle VIN: {}", request.getVehicleVin());

        ClaimResponse response = claimService.createClaim(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a warranty claim",
            description = "Update a warranty claim. Only DRAFT claims can be updated."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Claim updated successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Claim not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Claim cannot be updated in current status"
            )
    })
    public ResponseEntity<ClaimResponse> updateClaim(
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateClaimRequest request) {

        log.info("REST: Updating warranty claim ID: {}", id);

        ClaimResponse response = claimService.updateClaim(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a warranty claim",
            description = "Delete a warranty claim. Only DRAFT claims can be deleted."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Claim deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Claim not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Claim cannot be deleted in current status"
            )
    })
    public ResponseEntity<Void> deleteClaim(@PathVariable @Positive Long id) {

        log.info("REST: Deleting warranty claim ID: {}", id);

        claimService.deleteClaim(id);

        return ResponseEntity.noContent().build();
    }

    // ============= WORKFLOW OPERATIONS =============

    @PostMapping("/{id}/submit")
    @Operation(
            summary = "Submit a warranty claim",
            description = "Submit a claim to EVM for review. Changes status from DRAFT to SUBMITTED."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Claim submitted successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Claim not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Claim cannot be submitted"
            )
    })
    public ResponseEntity<ClaimResponse> submitClaim(@PathVariable @Positive Long id) {

        log.info("REST: Submitting warranty claim ID: {}", id);

        ClaimResponse response = claimService.submitClaim(id);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/approve")
    @Operation(
            summary = "Approve a warranty claim",
            description = "Approve a submitted claim. Only EVM staff can perform this action."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Claim approved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Claim not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Claim cannot be approved in current status"
            )
    })
    public ResponseEntity<ClaimResponse> approveClaim(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ApprovalRequest request) {

        log.info("REST: Approving warranty claim ID: {} by {}", id, request.getApprovedBy());

        ClaimResponse response = claimService.approveClaim(id, request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reject")
    @Operation(
            summary = "Reject a warranty claim",
            description = "Reject a submitted claim with a reason."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Claim rejected successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Claim not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Claim cannot be rejected in current status"
            )
    })
    public ResponseEntity<ClaimResponse> rejectClaim(
            @PathVariable @Positive Long id,
            @Valid @RequestBody RejectionRequest request) {

        log.info("REST: Rejecting warranty claim ID: {} by {}", id, request.getRejectedBy());

        ClaimResponse response = claimService.rejectClaim(id, request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/start-progress")
    @Operation(
            summary = "Start working on a claim",
            description = "Start repair work on an approved claim."
    )
    public ResponseEntity<ClaimResponse> startProgress(@PathVariable @Positive Long id) {

        log.info("REST: Starting progress on warranty claim ID: {}", id);

        ClaimResponse response = claimService.startProgress(id);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/complete")
    @Operation(
            summary = "Complete a warranty claim",
            description = "Mark a claim as completed after repair work is finished."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Claim completed successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Claim not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Claim cannot be completed"
            )
    })
    public ResponseEntity<ClaimResponse> completeClaim(@PathVariable @Positive Long id) {

        log.info("REST: Completing warranty claim ID: {}", id);

        ClaimResponse response = claimService.completeClaim(id);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    @Operation(
            summary = "Cancel a warranty claim",
            description = "Cancel a claim with a reason."
    )
    public ResponseEntity<ClaimResponse> cancelClaim(
            @PathVariable @Positive Long id,
            @RequestParam String reason) {

        log.info("REST: Cancelling warranty claim ID: {}", id);

        ClaimResponse response = claimService.cancelClaim(id, reason);

        return ResponseEntity.ok(response);
    }

    // ============= RETRIEVAL OPERATIONS =============

    @GetMapping("/{id}")
    @Operation(
            summary = "Get claim by ID",
            description = "Retrieve a warranty claim by its ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Claim found",
                    content = @Content(schema = @Schema(implementation = ClaimResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Claim not found"
            )
    })
    public ResponseEntity<ClaimResponse> getClaimById(@PathVariable @Positive Long id) {

        log.info("REST: Fetching warranty claim by ID: {}", id);

        ClaimResponse response = claimService.getClaimById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/details")
    @Operation(
            summary = "Get detailed claim information",
            description = "Retrieve complete claim details including vehicle info and history"
    )
    public ResponseEntity<ClaimDetailResponse> getClaimDetails(@PathVariable @Positive Long id) {

        log.info("REST: Fetching warranty claim details for ID: {}", id);

        ClaimDetailResponse response = claimService.getClaimDetailById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/claim-number/{claimNumber}")
    @Operation(
            summary = "Get claim by claim number",
            description = "Retrieve a warranty claim by its unique claim number"
    )
    public ResponseEntity<ClaimResponse> getClaimByNumber(
            @PathVariable @Parameter(description = "Claim number (e.g., WC-20241112-ABC123)")
            String claimNumber) {

        log.info("REST: Fetching warranty claim by number: {}", claimNumber);

        ClaimResponse response = claimService.getClaimByNumber(claimNumber);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all claims with pagination",
            description = "Retrieve all warranty claims with pagination and sorting"
    )
    public ResponseEntity<Page<ClaimSummaryResponse>> getAllClaims(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {

        log.info("REST: Fetching all claims - page: {}, size: {}", page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<ClaimSummaryResponse> response = claimService.getClaimsSummary(pageable);

        return ResponseEntity.ok(response);
    }

    // ============= QUERY OPERATIONS =============

    @GetMapping("/vehicle/{vehicleId}")
    @Operation(
            summary = "Get claims by vehicle",
            description = "Retrieve all claims for a specific vehicle"
    )
    public ResponseEntity<List<ClaimResponse>> getClaimsByVehicle(
            @PathVariable @Positive Long vehicleId) {

        log.info("REST: Fetching claims for vehicle ID: {}", vehicleId);

        List<ClaimResponse> response = claimService.getClaimsByVehicle(vehicleId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/service-center/{serviceCenterId}")
    @Operation(
            summary = "Get claims by service center",
            description = "Retrieve all claims for a specific service center"
    )
    public ResponseEntity<List<ClaimResponse>> getClaimsByServiceCenter(
            @PathVariable @Positive Long serviceCenterId) {

        log.info("REST: Fetching claims for service center ID: {}", serviceCenterId);

        List<ClaimResponse> response = claimService.getClaimsByServiceCenter(serviceCenterId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    @Operation(
            summary = "Get claims by status",
            description = "Retrieve all claims with a specific status"
    )
    public ResponseEntity<List<ClaimResponse>> getClaimsByStatus(
            @PathVariable ClaimStatus status) {

        log.info("REST: Fetching claims by status: {}", status);

        List<ClaimResponse> response = claimService.getClaimsByStatus(status);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/fault-category/{category}")
    @Operation(
            summary = "Get claims by fault category",
            description = "Retrieve all claims with a specific fault category"
    )
    public ResponseEntity<List<ClaimResponse>> getClaimsByCategory(
            @PathVariable FaultCategory category) {

        log.info("REST: Fetching claims by fault category: {}", category);

        List<ClaimResponse> response = claimService.getClaimsByFaultCategory(category);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/technician/{technicianName}")
    @Operation(
            summary = "Get claims by technician",
            description = "Retrieve all claims assigned to a specific technician"
    )
    public ResponseEntity<List<ClaimResponse>> getClaimsByTechnician(
            @PathVariable String technicianName) {

        log.info("REST: Fetching claims for technician: {}", technicianName);

        List<ClaimResponse> response = claimService.getClaimsByTechnician(technicianName);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/pending")
    @Operation(
            summary = "Get pending claims",
            description = "Retrieve all claims waiting for EVM review (SUBMITTED or UNDER_REVIEW)"
    )
    public ResponseEntity<List<ClaimResponse>> getPendingClaims() {

        log.info("REST: Fetching pending claims");

        List<ClaimResponse> response = claimService.getPendingClaims();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/overdue")
    @Operation(
            summary = "Get overdue claims",
            description = "Retrieve claims that have been pending for more than specified days"
    )
    public ResponseEntity<List<ClaimResponse>> getOverdueClaims(
            @RequestParam(defaultValue = "7") @Min(1) int daysOverdue) {

        log.info("REST: Fetching overdue claims (>{} days)", daysOverdue);

        List<ClaimResponse> response = claimService.getOverdueClaims(daysOverdue);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/high-value")
    @Operation(
            summary = "Get high-value claims",
            description = "Retrieve claims with estimated cost above threshold"
    )
    public ResponseEntity<List<ClaimResponse>> getHighValueClaims(
            @RequestParam(defaultValue = "10000") BigDecimal threshold) {

        log.info("REST: Fetching high-value claims (threshold: {})", threshold);

        List<ClaimResponse> response = claimService.getHighValueClaims(threshold);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search claims",
            description = "Search claims by keyword (claim number, VIN, or fault description)"
    )
    public ResponseEntity<Page<ClaimSummaryResponse>> searchClaims(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int size) {

        log.info("REST: Searching claims with keyword: {}", keyword);

        Pageable pageable = PageRequest.of(page, size);
        Page<ClaimSummaryResponse> response = claimService.searchClaims(keyword, pageable);

        return ResponseEntity.ok(response);
    }

    // ============= STATISTICS & ANALYTICS =============

    @GetMapping("/statistics/count-by-status")
    @Operation(
            summary = "Count claims by status",
            description = "Get the count of claims for a specific status"
    )
    public ResponseEntity<Long> countClaimsByStatus(@RequestParam ClaimStatus status) {

        log.info("REST: Counting claims by status: {}", status);

        Long count = claimService.countClaimsByStatus(status);

        return ResponseEntity.ok(count);
    }

    @GetMapping("/statistics/count-by-service-center")
    @Operation(
            summary = "Count claims by service center",
            description = "Get the count of claims for a specific service center"
    )
    public ResponseEntity<Long> countClaimsByServiceCenter(
            @RequestParam @Positive Long serviceCenterId) {

        log.info("REST: Counting claims for service center ID: {}", serviceCenterId);

        Long count = claimService.countClaimsByServiceCenter(serviceCenterId);

        return ResponseEntity.ok(count);
    }
}