package com.evwarranty.warrantyclaim.service;

import com.evwarranty.warrantyclaim.client.VehicleServiceClient;
import com.evwarranty.warrantyclaim.exception.*;
import com.evwarranty.warrantyclaim.model.dto.request.*;
import com.evwarranty.warrantyclaim.model.dto.response.*;
import com.evwarranty.warrantyclaim.model.entity.*;
import com.evwarranty.warrantyclaim.model.enums.*;
import com.evwarranty.warrantyclaim.repository.*;
import com.evwarranty.warrantyclaim.service.impl.WarrantyClaimServiceImpl;
import com.evwarranty.warrantyclaim.util.TestDataBuilder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive Unit Tests for WarrantyClaimServiceImpl
 *
 * Test Coverage:
 * - ✅ Business Logic & State Transitions
 * - ✅ Error Handling & Exception Scenarios  
 * - ✅ External Service Integration (VehicleServiceClient)
 * - ✅ Event Publishing Verification
 * - ✅ History Tracking with ArgumentCaptor
 * - ✅ Edge Cases & Boundary Conditions
 *
 * @author Senior Java Developer
 * @since 2024-11-16
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WarrantyClaimServiceImpl - Comprehensive Unit Tests")
class WarrantyClaimServiceTest {

    @Mock
    private WarrantyClaimRepository claimRepository;

    @Mock
    private ClaimPartRepository partRepository;

    @Mock
    private ClaimHistoryRepository historyRepository;

    @Mock
    private VehicleServiceClient vehicleServiceClient;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private WarrantyClaimServiceImpl claimService;

    @Captor
    private ArgumentCaptor<WarrantyClaim> claimCaptor;

    @Captor
    private ArgumentCaptor<ClaimHistory> historyCaptor;

    // ============================================================
    // CREATE CLAIM TESTS - Testing claim creation logic
    // ============================================================

    @Nested
    @DisplayName("CREATE CLAIM - Business Logic & Validation")
    class CreateClaimTests {

        @Test
        @DisplayName("✅ Should create claim successfully with valid vehicle and all required fields")
        void createClaim_withValidData_shouldReturnCreatedClaim() {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            VehicleResponse vehicle = TestDataBuilder.buildValidVehicleResponse();
            WarrantyClaim savedClaim = TestDataBuilder.buildDraftClaim();

            when(vehicleServiceClient.getVehicleById(anyLong())).thenReturn(vehicle);
            when(claimRepository.existsByClaimNumber(anyString())).thenReturn(false);
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(savedClaim);

            // Act
            ClaimResponse response = claimService.createClaim(request);

            // Assert
            assertAll("Verify created claim",
                    () -> assertThat(response).isNotNull(),
                    () -> assertThat(response.getVehicleVin()).isEqualTo(request.getVehicleVin()),
                    () -> assertThat(response.getStatus()).isEqualTo(ClaimStatus.DRAFT),
                    () -> assertThat(response.getServiceCenterId()).isEqualTo(request.getServiceCenterId()),
                    () -> assertThat(response.getFaultCategory()).isEqualTo(request.getFaultCategory()),
                    () -> assertThat(response.getEstimatedCost()).isEqualByComparingTo(request.getEstimatedCost())
            );

            verify(vehicleServiceClient, times(1)).getVehicleById(request.getVehicleId());
            verify(claimRepository, times(1)).save(any(WarrantyClaim.class));
            verify(historyRepository, times(1)).save(any(ClaimHistory.class));
        }

        @Test
        @DisplayName("✅ Should create claim with parts and verify history entry is saved")
        void createClaim_withParts_shouldSaveClaimWithPartsAndHistory() {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            VehicleResponse vehicle = TestDataBuilder.buildValidVehicleResponse();
            WarrantyClaim savedClaim = TestDataBuilder.buildDraftClaim();

            when(vehicleServiceClient.getVehicleById(anyLong())).thenReturn(vehicle);
            when(claimRepository.existsByClaimNumber(anyString())).thenReturn(false);
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(savedClaim);

            // Act
            ClaimResponse response = claimService.createClaim(request);

            // Assert
            verify(claimRepository).save(claimCaptor.capture());
            WarrantyClaim capturedClaim = claimCaptor.getValue();
            
            assertThat(capturedClaim.getParts()).isNotEmpty();
            assertThat(response).isNotNull();
            
            // Verify history was saved
            verify(historyRepository).save(historyCaptor.capture());
            ClaimHistory capturedHistory = historyCaptor.getValue();
            assertThat(capturedHistory.getNewStatus()).isEqualTo(ClaimStatus.DRAFT);
            assertThat(capturedHistory.getPreviousStatus()).isNull();
            assertThat(capturedHistory.getAction()).contains("created");
        }

        @Test
        @DisplayName("✅ Should create minimal claim without optional fields")
        void createClaim_withMinimalData_shouldCreateSuccessfully() {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildMinimalCreateClaimRequest();
            VehicleResponse vehicle = TestDataBuilder.buildValidVehicleResponse();
            WarrantyClaim savedClaim = TestDataBuilder.buildDraftClaim();

            when(vehicleServiceClient.getVehicleById(anyLong())).thenReturn(vehicle);
            when(claimRepository.existsByClaimNumber(anyString())).thenReturn(false);
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(savedClaim);

            // Act
            ClaimResponse response = claimService.createClaim(request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo(ClaimStatus.DRAFT);
            verify(vehicleServiceClient).getVehicleById(request.getVehicleId());
        }

        @Test
        @DisplayName("❌ Should throw VehicleServiceException when vehicle service is unavailable")
        void createClaim_whenVehicleServiceUnavailable_shouldThrowException() {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();

            when(vehicleServiceClient.getVehicleById(anyLong()))
                    .thenThrow(new VehicleServiceException("Failed to validate vehicle: Service unavailable"));

            // Act & Assert
            assertThatThrownBy(() -> claimService.createClaim(request))
                    .isInstanceOf(VehicleServiceException.class)
                    .hasMessageContaining("Failed to validate vehicle");

            verify(claimRepository, never()).save(any());
            verify(historyRepository, never()).save(any());
        }

        @Test
        @DisplayName("❌ Should throw VehicleServiceException for expired warranty")
        void createClaim_withExpiredWarranty_shouldThrowVehicleServiceException() {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            VehicleResponse vehicle = TestDataBuilder.buildExpiredWarrantyVehicleResponse();

            when(vehicleServiceClient.getVehicleById(anyLong())).thenReturn(vehicle);

            // Act & Assert
            assertThatThrownBy(() -> claimService.createClaim(request))
                    .isInstanceOf(VehicleServiceException.class)
                    .hasMessageContaining("Vehicle warranty has expired");

            verify(claimRepository, never()).save(any());
            verify(historyRepository, never()).save(any());
        }
        
        @Test
        @DisplayName("❌ Should throw VehicleServiceException when VIN mismatch detected")
        void createClaim_whenVINMismatch_shouldThrowVehicleServiceException() {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            VehicleResponse vehicle = TestDataBuilder.buildValidVehicleResponse();
            vehicle.setVin("DIFFERENT_VIN_12345");  // Mismatch with request VIN

            when(vehicleServiceClient.getVehicleById(anyLong())).thenReturn(vehicle);

            // Act & Assert
            assertThatThrownBy(() -> claimService.createClaim(request))
                    .isInstanceOf(VehicleServiceException.class)
                    .hasMessageContaining("VIN mismatch");

            verify(claimRepository, never()).save(any());
        }
        
        @Test
        @DisplayName("❌ Should throw VehicleServiceException when vehicle not found (404)")
        void createClaim_whenVehicleNotFound_shouldThrowVehicleServiceException() {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();

            when(vehicleServiceClient.getVehicleById(anyLong()))
                    .thenThrow(new VehicleServiceException("Failed to validate vehicle: Vehicle not found"));

            // Act & Assert
            assertThatThrownBy(() -> claimService.createClaim(request))
                    .isInstanceOf(VehicleServiceException.class)
                    .hasMessageContaining("Failed to validate vehicle");
        }
    }

    // ============================================================
    // UPDATE CLAIM TESTS - Testing update operations & validation
    // ============================================================

    @Nested
    @DisplayName("UPDATE CLAIM - State Validation & Field Updates")
    class UpdateClaimTests {

        @Test
        @DisplayName("✅ Should update claim successfully when status is DRAFT")
        void updateClaim_whenStatusIsDraft_shouldUpdateSuccessfully() {
            // Arrange
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            UpdateClaimRequest updateRequest = TestDataBuilder.buildValidUpdateClaimRequest();

            when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(claim);

            // Act
            ClaimResponse response = claimService.updateClaim(1L, updateRequest);

            // Assert
            assertThat(response).isNotNull();
            verify(claimRepository).save(claimCaptor.capture());

            WarrantyClaim updatedClaim = claimCaptor.getValue();
            assertThat(updatedClaim.getFaultDescription()).isEqualTo(updateRequest.getFaultDescription());
            assertThat(updatedClaim.getDiagnosticInfo()).isEqualTo(updateRequest.getDiagnosticInfo());
            
            // Verify history entry saved
            verify(historyRepository).save(any(ClaimHistory.class));
        }

        @Test
        @DisplayName("❌ Should throw InvalidClaimException when claim not in DRAFT status")
        void updateClaim_whenNotDraft_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            UpdateClaimRequest updateRequest = TestDataBuilder.buildValidUpdateClaimRequest();

            when(claimRepository.findById(2L)).thenReturn(Optional.of(submittedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.updateClaim(2L, updateRequest))
                    .isInstanceOf(InvalidClaimException.class)
                    .hasMessageContaining("Only DRAFT claims can be updated");

            verify(claimRepository, never()).save(any());
            verify(partRepository, never()).deleteByWarrantyClaimId(anyLong());
        }

        @Test
        @DisplayName("❌ Should throw ClaimNotFoundException when claim doesn't exist")
        void updateClaim_whenClaimNotFound_shouldThrowClaimNotFoundException() {
            // Arrange
            UpdateClaimRequest updateRequest = TestDataBuilder.buildValidUpdateClaimRequest();
            when(claimRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> claimService.updateClaim(999L, updateRequest))
                    .isInstanceOf(ClaimNotFoundException.class)
                    .hasMessageContaining("999");

            verify(claimRepository, never()).save(any());
        }
        
        @Test
        @DisplayName("✅ Should update parts when new parts list provided")
        void updateClaim_withNewParts_shouldUpdatePartsSuccessfully() {
            // Arrange
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            UpdateClaimRequest updateRequest = TestDataBuilder.buildValidUpdateClaimRequest();

            when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(claim);

            // Act
            ClaimResponse response = claimService.updateClaim(1L, updateRequest);

            // Assert
            assertThat(response).isNotNull();
            verify(partRepository).deleteByWarrantyClaimId(1L);
            verify(claimRepository).save(any(WarrantyClaim.class));
        }
    }

    // ============================================================
    // DELETE CLAIM TESTS - Testing deletion constraints
    // ============================================================

    @Nested
    @DisplayName("DELETE CLAIM - State Validation")
    class DeleteClaimTests {

        @Test
        @DisplayName("✅ Should delete claim successfully when status is DRAFT")
        void deleteClaim_whenStatusIsDraft_shouldDeleteSuccessfully() {
            // Arrange
            WarrantyClaim draftClaim = TestDataBuilder.buildDraftClaim();
            when(claimRepository.findById(1L)).thenReturn(Optional.of(draftClaim));

            // Act
            claimService.deleteClaim(1L);

            // Assert
            verify(claimRepository, times(1)).delete(draftClaim);
        }

        @Test
        @DisplayName("❌ Should throw InvalidClaimException when claim already submitted")
        void deleteClaim_whenAlreadySubmitted_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            when(claimRepository.findById(2L)).thenReturn(Optional.of(submittedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.deleteClaim(2L))
                    .isInstanceOf(InvalidClaimException.class)
                    .hasMessageContaining("Only DRAFT claims can be deleted");

            verify(claimRepository, never()).delete(any());
        }

        @Test
        @DisplayName("❌ Should throw ClaimNotFoundException when claim doesn't exist")
        void deleteClaim_whenNotFound_shouldThrowClaimNotFoundException() {
            // Arrange
            when(claimRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> claimService.deleteClaim(999L))
                    .isInstanceOf(ClaimNotFoundException.class);

            verify(claimRepository, never()).delete(any());
        }
        
        @Test
        @DisplayName("❌ Should throw InvalidClaimException when trying to delete APPROVED claim")
        void deleteClaim_whenApproved_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim approvedClaim = TestDataBuilder.buildApprovedClaim();
            when(claimRepository.findById(3L)).thenReturn(Optional.of(approvedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.deleteClaim(3L))
                    .isInstanceOf(InvalidClaimException.class)
                    .hasMessageContaining("DRAFT");

            verify(claimRepository, never()).delete(any());
        }
    }

    // ============================================================
    // GET CLAIM TESTS - Testing retrieval operations
    // ============================================================

    @Nested
    @DisplayName("GET CLAIM - Retrieval Operations")
    class GetClaimTests {

        @Test
        @DisplayName("✅ Should return claim when ID exists")
        void getClaimById_whenIdExists_shouldReturnClaim() {
            // Arrange
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));

            // Act
            ClaimResponse response = claimService.getClaimById(1L);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(1L);
            assertThat(response.getClaimNumber()).isEqualTo(claim.getClaimNumber());

            verify(claimRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("❌ Should throw ClaimNotFoundException when claim not found")
        void getClaimById_whenNotFound_shouldThrowClaimNotFoundException() {
            // Arrange
            when(claimRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> claimService.getClaimById(999L))
                    .isInstanceOf(ClaimNotFoundException.class)
                    .hasMessageContaining("999");

            verify(claimRepository, times(1)).findById(999L);
        }

        @Test
        @DisplayName("✅ Should return claim details with vehicle info and history")
        void getClaimDetailById_shouldIncludeVehicleInfoAndHistory() {
            // Arrange
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            VehicleResponse vehicle = TestDataBuilder.buildValidVehicleResponse();
            List<ClaimHistory> history = Arrays.asList(
                    TestDataBuilder.buildClaimHistory(claim, null, ClaimStatus.DRAFT)
            );

            when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));
            when(vehicleServiceClient.getVehicleById(claim.getVehicleId())).thenReturn(vehicle);
            when(historyRepository.findByWarrantyClaimIdOrderByChangedAtDesc(1L)).thenReturn(history);

            // Act
            ClaimDetailResponse response = claimService.getClaimDetailById(1L);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getClaim()).isNotNull();
            assertThat(response.getVehicle()).isNotNull();
            assertThat(response.getVehicle().getVin()).isEqualTo(vehicle.getVin());
            assertThat(response.getHistory()).isNotEmpty();

            verify(vehicleServiceClient, times(1)).getVehicleById(claim.getVehicleId());
        }

        @Test
        @DisplayName("❌ Should throw VehicleServiceException when vehicle service fails")
        void getClaimDetailById_whenVehicleServiceFails_shouldThrowVehicleServiceException() {
            // Arrange
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));
            when(vehicleServiceClient.getVehicleById(anyLong()))
                    .thenThrow(new VehicleServiceException("Service timeout"));

            // Act & Assert
            assertThatThrownBy(() -> claimService.getClaimDetailById(1L))
                    .isInstanceOf(VehicleServiceException.class)
                    .hasMessageContaining("timeout");
        }
    }

    // ============================================================
    // SUBMIT CLAIM TESTS - Testing state transition and events
    // ============================================================

    @Nested
    @DisplayName("SUBMIT CLAIM - State Transition DRAFT → SUBMITTED")
    class SubmitClaimTests {

        @Test
        @DisplayName("✅ Should transition from DRAFT to SUBMITTED and publish event")
        void submitClaim_whenDraft_shouldTransitionToSubmittedAndPublishEvent() {
            // Arrange
            WarrantyClaim draftClaim = TestDataBuilder.buildDraftClaim();
            when(claimRepository.findById(1L)).thenReturn(Optional.of(draftClaim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(draftClaim);

            // Act
            ClaimResponse response = claimService.submitClaim(1L);

            // Assert
            assertThat(response).isNotNull();

            verify(claimRepository).save(claimCaptor.capture());
            WarrantyClaim savedClaim = claimCaptor.getValue();
            assertThat(savedClaim.getStatus()).isEqualTo(ClaimStatus.SUBMITTED);
            assertThat(savedClaim.getSubmittedDate()).isNotNull();

            // Verify event published
            verify(eventPublisher, times(1)).publishClaimSubmittedEvent(any(WarrantyClaim.class));
            
            // Verify history saved
            verify(historyRepository).save(historyCaptor.capture());
            ClaimHistory history = historyCaptor.getValue();
            assertThat(history.getPreviousStatus()).isEqualTo(ClaimStatus.DRAFT);
            assertThat(history.getNewStatus()).isEqualTo(ClaimStatus.SUBMITTED);
        }

        @Test
        @DisplayName("❌ Should throw InvalidClaimException when already submitted")
        void submitClaim_whenAlreadySubmitted_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            when(claimRepository.findById(2L)).thenReturn(Optional.of(submittedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.submitClaim(2L))
                    .isInstanceOf(InvalidClaimException.class)
                    .hasMessageContaining("cannot be submitted");

            verify(claimRepository, never()).save(any());
            verify(eventPublisher, never()).publishClaimSubmittedEvent(any());
        }

        @Test
        @DisplayName("❌ Should throw ClaimNotFoundException when claim not found")
        void submitClaim_whenNotFound_shouldThrowClaimNotFoundException() {
            // Arrange
            when(claimRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> claimService.submitClaim(999L))
                    .isInstanceOf(ClaimNotFoundException.class);
                    
            verify(eventPublisher, never()).publishClaimSubmittedEvent(any());
        }
        
        @Test
        @DisplayName("❌ Should throw InvalidClaimException when claim is APPROVED")
        void submitClaim_whenApproved_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim approvedClaim = TestDataBuilder.buildApprovedClaim();
            when(claimRepository.findById(3L)).thenReturn(Optional.of(approvedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.submitClaim(3L))
                    .isInstanceOf(InvalidClaimException.class);

            verify(claimRepository, never()).save(any());
        }
    }

    // ============================================================
    // APPROVE CLAIM TESTS - Testing approval workflow
    // ============================================================

    @Nested
    @DisplayName("APPROVE CLAIM - State Transition SUBMITTED → APPROVED")
    class ApproveClaimTests {

        @Test
        @DisplayName("✅ Should approve claim and transition from SUBMITTED to APPROVED")
        void approveClaim_whenSubmitted_shouldApproveSuccessfully() {
            // Arrange
            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            ApprovalRequest approvalRequest = TestDataBuilder.buildValidApprovalRequest();

            when(claimRepository.findById(2L)).thenReturn(Optional.of(submittedClaim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(submittedClaim);

            // Act
            ClaimResponse response = claimService.approveClaim(2L, approvalRequest);

            // Assert
            assertThat(response).isNotNull();

            verify(claimRepository).save(claimCaptor.capture());
            WarrantyClaim approvedClaim = claimCaptor.getValue();
            assertThat(approvedClaim.getStatus()).isEqualTo(ClaimStatus.APPROVED);
            assertThat(approvedClaim.getApprovedCost()).isEqualByComparingTo(approvalRequest.getApprovedCost());
            assertThat(approvedClaim.getApprovedDate()).isNotNull();
            assertThat(approvedClaim.getUpdatedBy()).isEqualTo(approvalRequest.getApprovedBy());

            // Verify event published
            verify(eventPublisher, times(1)).publishClaimApprovedEvent(any(WarrantyClaim.class));
            
            // Verify history saved with details
            verify(historyRepository).save(historyCaptor.capture());
            ClaimHistory history = historyCaptor.getValue();
            assertThat(history.getPreviousStatus()).isEqualTo(ClaimStatus.SUBMITTED);
            assertThat(history.getNewStatus()).isEqualTo(ClaimStatus.APPROVED);
            assertThat(history.getAction()).contains("approved");
        }

        @Test
        @DisplayName("❌ Should throw InvalidClaimException when not in SUBMITTED status")
        void approveClaim_whenNotSubmitted_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim draftClaim = TestDataBuilder.buildDraftClaim();
            ApprovalRequest approvalRequest = TestDataBuilder.buildValidApprovalRequest();

            when(claimRepository.findById(1L)).thenReturn(Optional.of(draftClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.approveClaim(1L, approvalRequest))
                    .isInstanceOf(InvalidClaimException.class)
                    .hasMessageContaining("cannot be approved");

            verify(claimRepository, never()).save(any());
            verify(eventPublisher, never()).publishClaimApprovedEvent(any());
        }
        
        @Test
        @DisplayName("✅ Should allow approval even when approved cost exceeds estimated cost")
        void approveClaim_whenApprovedCostHigher_shouldStillApprove() {
            // Arrange
            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            ApprovalRequest approvalRequest = TestDataBuilder.buildApprovalRequestWithHigherCost();

            when(claimRepository.findById(2L)).thenReturn(Optional.of(submittedClaim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(submittedClaim);

            // Act
            ClaimResponse response = claimService.approveClaim(2L, approvalRequest);

            // Assert
            assertThat(response).isNotNull();
            verify(claimRepository).save(claimCaptor.capture());
            WarrantyClaim approvedClaim = claimCaptor.getValue();
            assertThat(approvedClaim.getApprovedCost())
                    .isGreaterThan(approvedClaim.getEstimatedCost());
            
            verify(eventPublisher).publishClaimApprovedEvent(any(WarrantyClaim.class));
        }
        
        @Test
        @DisplayName("❌ Should throw InvalidClaimException when trying to approve REJECTED claim")
        void approveClaim_whenRejected_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim rejectedClaim = TestDataBuilder.buildRejectedClaim();
            ApprovalRequest approvalRequest = TestDataBuilder.buildValidApprovalRequest();

            when(claimRepository.findById(4L)).thenReturn(Optional.of(rejectedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.approveClaim(4L, approvalRequest))
                    .isInstanceOf(InvalidClaimException.class);

            verify(claimRepository, never()).save(any());
        }
    }

    // ============================================================
    // REJECT CLAIM TESTS - Testing rejection workflow
    // ============================================================

    @Nested
    @DisplayName("REJECT CLAIM - State Transition SUBMITTED → REJECTED")
    class RejectClaimTests {

        @Test
        @DisplayName("✅ Should reject claim with reason and publish event")
        void rejectClaim_withValidReason_shouldRejectSuccessfully() {
            // Arrange
            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            RejectionRequest rejectionRequest = TestDataBuilder.buildValidRejectionRequest();

            when(claimRepository.findById(2L)).thenReturn(Optional.of(submittedClaim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(submittedClaim);

            // Act
            ClaimResponse response = claimService.rejectClaim(2L, rejectionRequest);

            // Assert
            assertThat(response).isNotNull();

            verify(claimRepository).save(claimCaptor.capture());
            WarrantyClaim rejectedClaim = claimCaptor.getValue();
            assertThat(rejectedClaim.getStatus()).isEqualTo(ClaimStatus.REJECTED);
            assertThat(rejectedClaim.getRejectionReason()).isEqualTo(rejectionRequest.getReason());
            assertThat(rejectedClaim.getRejectedDate()).isNotNull();
            assertThat(rejectedClaim.getUpdatedBy()).isEqualTo(rejectionRequest.getRejectedBy());

            // Verify event published
            verify(eventPublisher, times(1)).publishClaimRejectedEvent(any(WarrantyClaim.class));
            
            // Verify history saved
            verify(historyRepository).save(historyCaptor.capture());
            ClaimHistory history = historyCaptor.getValue();
            assertThat(history.getNewStatus()).isEqualTo(ClaimStatus.REJECTED);
            assertThat(history.getAction()).contains("rejected");
        }

        @Test
        @DisplayName("❌ Should throw InvalidClaimException when claim is COMPLETED")
        void rejectClaim_whenCompleted_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim completedClaim = TestDataBuilder.buildCompletedClaim();
            RejectionRequest rejectionRequest = TestDataBuilder.buildValidRejectionRequest();

            when(claimRepository.findById(6L)).thenReturn(Optional.of(completedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.rejectClaim(6L, rejectionRequest))
                    .isInstanceOf(InvalidClaimException.class)
                    .hasMessageContaining("cannot be rejected");

            verify(claimRepository, never()).save(any());
            verify(eventPublisher, never()).publishClaimRejectedEvent(any());
        }
        
        @Test
        @DisplayName("❌ Should throw InvalidClaimException when claim is DRAFT")
        void rejectClaim_whenDraft_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim draftClaim = TestDataBuilder.buildDraftClaim();
            RejectionRequest rejectionRequest = TestDataBuilder.buildValidRejectionRequest();

            when(claimRepository.findById(1L)).thenReturn(Optional.of(draftClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.rejectClaim(1L, rejectionRequest))
                    .isInstanceOf(InvalidClaimException.class);

            verify(claimRepository, never()).save(any());
        }
    }

    // ============================================================
    // START PROGRESS TESTS - Testing transition to IN_PROGRESS
    // ============================================================

    @Nested
    @DisplayName("START PROGRESS - State Transition APPROVED → IN_PROGRESS")
    class StartProgressTests {

        @Test
        @DisplayName("✅ Should start progress when claim is APPROVED")
        void startProgress_whenApproved_shouldTransitionToInProgress() {
            // Arrange
            WarrantyClaim approvedClaim = TestDataBuilder.buildApprovedClaim();
            when(claimRepository.findById(3L)).thenReturn(Optional.of(approvedClaim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(approvedClaim);

            // Act
            ClaimResponse response = claimService.startProgress(3L);

            // Assert
            assertThat(response).isNotNull();

            verify(claimRepository).save(claimCaptor.capture());
            WarrantyClaim inProgressClaim = claimCaptor.getValue();
            assertThat(inProgressClaim.getStatus()).isEqualTo(ClaimStatus.IN_PROGRESS);

            // Verify history saved
            verify(historyRepository).save(historyCaptor.capture());
            ClaimHistory history = historyCaptor.getValue();
            assertThat(history.getPreviousStatus()).isEqualTo(ClaimStatus.APPROVED);
            assertThat(history.getNewStatus()).isEqualTo(ClaimStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("❌ Should throw InvalidClaimException when not APPROVED")
        void startProgress_whenNotApproved_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            when(claimRepository.findById(2L)).thenReturn(Optional.of(submittedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.startProgress(2L))
                    .isInstanceOf(InvalidClaimException.class)
                    .hasMessageContaining("Only APPROVED claims can be started");

            verify(claimRepository, never()).save(any());
        }
    }

    // ============================================================
    // COMPLETE CLAIM TESTS - Testing completion workflow
    // ============================================================

    @Nested
    @DisplayName("COMPLETE CLAIM - State Transition IN_PROGRESS → COMPLETED")
    class CompleteClaimTests {

        @Test
        @DisplayName("✅ Should complete claim and publish event when IN_PROGRESS")
        void completeClaim_whenInProgress_shouldCompleteSuccessfully() {
            // Arrange
            WarrantyClaim inProgressClaim = TestDataBuilder.buildInProgressClaim();
            when(claimRepository.findById(5L)).thenReturn(Optional.of(inProgressClaim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(inProgressClaim);

            // Act
            ClaimResponse response = claimService.completeClaim(5L);

            // Assert
            assertThat(response).isNotNull();

            verify(claimRepository).save(claimCaptor.capture());
            WarrantyClaim completedClaim = claimCaptor.getValue();
            assertThat(completedClaim.getStatus()).isEqualTo(ClaimStatus.COMPLETED);
            assertThat(completedClaim.getCompletedDate()).isNotNull();

            // Verify event published
            verify(eventPublisher, times(1)).publishClaimCompletedEvent(any(WarrantyClaim.class));
            
            // Verify history saved
            verify(historyRepository).save(historyCaptor.capture());
            ClaimHistory history = historyCaptor.getValue();
            assertThat(history.getNewStatus()).isEqualTo(ClaimStatus.COMPLETED);
        }

        @Test
        @DisplayName("❌ Should throw InvalidClaimException when not IN_PROGRESS")
        void completeClaim_whenNotInProgress_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim draftClaim = TestDataBuilder.buildDraftClaim();
            when(claimRepository.findById(1L)).thenReturn(Optional.of(draftClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.completeClaim(1L))
                    .isInstanceOf(InvalidClaimException.class)
                    .hasMessageContaining("Only IN_PROGRESS claims can be completed");

            verify(claimRepository, never()).save(any());
            verify(eventPublisher, never()).publishClaimCompletedEvent(any());
        }
        
        @Test
        @DisplayName("❌ Should throw InvalidClaimException when trying to complete APPROVED claim")
        void completeClaim_whenApproved_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim approvedClaim = TestDataBuilder.buildApprovedClaim();
            when(claimRepository.findById(3L)).thenReturn(Optional.of(approvedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.completeClaim(3L))
                    .isInstanceOf(InvalidClaimException.class);

            verify(claimRepository, never()).save(any());
        }
    }

    // ============================================================
    // CANCEL CLAIM TESTS - Testing cancellation logic
    // ============================================================

    @Nested
    @DisplayName("CANCEL CLAIM - Testing Cancellation Constraints")
    class CancelClaimTests {

        @Test
        @DisplayName("✅ Should cancel claim with reason when not COMPLETED")
        void cancelClaim_whenNotCompleted_shouldCancelSuccessfully() {
            // Arrange
            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            String reason = "Customer requested cancellation";
            
            when(claimRepository.findById(2L)).thenReturn(Optional.of(submittedClaim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(submittedClaim);

            // Act
            ClaimResponse response = claimService.cancelClaim(2L, reason);

            // Assert
            assertThat(response).isNotNull();

            verify(claimRepository).save(claimCaptor.capture());
            WarrantyClaim cancelledClaim = claimCaptor.getValue();
            assertThat(cancelledClaim.getStatus()).isEqualTo(ClaimStatus.CANCELLED);
            assertThat(cancelledClaim.getRejectionReason()).isEqualTo(reason);

            // Verify history saved
            verify(historyRepository).save(historyCaptor.capture());
            ClaimHistory history = historyCaptor.getValue();
            assertThat(history.getNewStatus()).isEqualTo(ClaimStatus.CANCELLED);
            assertThat(history.getAction()).contains("cancelled");
        }

        @Test
        @DisplayName("❌ Should throw InvalidClaimException when trying to cancel COMPLETED claim")
        void cancelClaim_whenCompleted_shouldThrowInvalidClaimException() {
            // Arrange
            WarrantyClaim completedClaim = TestDataBuilder.buildCompletedClaim();
            String reason = "Late cancellation request";
            
            when(claimRepository.findById(6L)).thenReturn(Optional.of(completedClaim));

            // Act & Assert
            assertThatThrownBy(() -> claimService.cancelClaim(6L, reason))
                    .isInstanceOf(InvalidClaimException.class)
                    .hasMessageContaining("Cannot cancel a COMPLETED claim");

            verify(claimRepository, never()).save(any());
        }
        
        @Test
        @DisplayName("✅ Should allow cancellation from DRAFT status")
        void cancelClaim_whenDraft_shouldCancelSuccessfully() {
            // Arrange
            WarrantyClaim draftClaim = TestDataBuilder.buildDraftClaim();
            String reason = "Duplicate claim created";
            
            when(claimRepository.findById(1L)).thenReturn(Optional.of(draftClaim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(draftClaim);

            // Act
            ClaimResponse response = claimService.cancelClaim(1L, reason);

            // Assert
            assertThat(response).isNotNull();
            verify(claimRepository).save(claimCaptor.capture());
            assertThat(claimCaptor.getValue().getStatus()).isEqualTo(ClaimStatus.CANCELLED);
        }
        
        @Test
        @DisplayName("✅ Should allow cancellation from IN_PROGRESS status")
        void cancelClaim_whenInProgress_shouldCancelSuccessfully() {
            // Arrange
            WarrantyClaim inProgressClaim = TestDataBuilder.buildInProgressClaim();
            String reason = "Parts unavailable, repair cannot proceed";
            
            when(claimRepository.findById(5L)).thenReturn(Optional.of(inProgressClaim));
            when(claimRepository.save(any(WarrantyClaim.class))).thenReturn(inProgressClaim);

            // Act
            ClaimResponse response = claimService.cancelClaim(5L, reason);

            // Assert
            assertThat(response).isNotNull();
            verify(claimRepository).save(claimCaptor.capture());
            assertThat(claimCaptor.getValue().getStatus()).isEqualTo(ClaimStatus.CANCELLED);
        }
    }
}