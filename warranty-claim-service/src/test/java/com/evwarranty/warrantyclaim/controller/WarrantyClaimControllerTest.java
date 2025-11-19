package com.evwarranty.warrantyclaim.controller;

import com.evwarranty.warrantyclaim.config.JpaAuditingConfig;
import com.evwarranty.warrantyclaim.exception.*;
import com.evwarranty.warrantyclaim.model.dto.request.*;
import com.evwarranty.warrantyclaim.model.dto.response.*;
import com.evwarranty.warrantyclaim.model.entity.WarrantyClaim;
import com.evwarranty.warrantyclaim.model.enums.*;
import com.evwarranty.warrantyclaim.service.WarrantyClaimService;
import com.evwarranty.warrantyclaim.util.TestDataBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive Controller Tests for WarrantyClaimController
 *
 * Uses @WebMvcTest for lightweight controller testing with MockMvc
 * Tests REST API endpoints, validation, error handling, and JSON serialization
 *
 * @author Senior QA Engineer
 * @since 2024-11-15
 */
@WebMvcTest(value = WarrantyClaimController.class, 
        excludeAutoConfiguration = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JpaRepositoriesAutoConfiguration.class,
                RabbitAutoConfiguration.class, 
                FeignAutoConfiguration.class
        },
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, 
                classes = JpaAuditingConfig.class
        ))
@DisplayName("WarrantyClaimController REST API Tests")
class WarrantyClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private WarrantyClaimService claimService;

    private static final String BASE_URL = "/api/warranty-claims";

    // ==================== CREATE CLAIM TESTS ====================

    @Nested
    @DisplayName("POST /api/warranty-claims - Create Claim")
    class CreateClaimEndpointTests {

        @Test
        @DisplayName(" Should create claim and return 201 CREATED with valid request")
        void createClaim_withValidRequest_shouldReturn201() throws Exception {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            ClaimResponse response = TestDataBuilder.buildClaimResponse(claim);

            when(claimService.createClaim(any(CreateClaimRequest.class))).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.claimNumber").value(response.getClaimNumber()))
                    .andExpect(jsonPath("$.vehicleVin").value(request.getVehicleVin()))
                    .andExpect(jsonPath("$.status").value("DRAFT"))
                    .andExpect(jsonPath("$.faultCategory").value(request.getFaultCategory().toString()))
                    .andExpect(jsonPath("$.estimatedCost").value(request.getEstimatedCost().doubleValue()));

            verify(claimService, times(1)).createClaim(any(CreateClaimRequest.class));
        }

        @Test
        @DisplayName("❌ Should return 400 BAD REQUEST when VIN is invalid")
        void createClaim_withInvalidVIN_shouldReturn400() throws Exception {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            request.setVehicleVin("INVALID_VIN"); // Invalid format

            // Act & Assert
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors").exists());

            verify(claimService, never()).createClaim(any());
        }

        @Test
        @DisplayName("❌ Should return 400 BAD REQUEST when required fields are missing")
        void createClaim_withMissingFields_shouldReturn400() throws Exception {
            // Arrange
            CreateClaimRequest request = CreateClaimRequest.builder()
                    .vehicleVin(TestDataBuilder.VALID_VIN)
                    // Missing required fields
                    .build();

            // Act & Assert
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors").isArray());

            verify(claimService, never()).createClaim(any());
        }

        @Test
        @DisplayName("❌ Should return 400 when fault description is too short")
        void createClaim_withShortDescription_shouldReturn400() throws Exception {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            request.setFaultDescription("Short"); // Less than 20 characters

            // Act & Assert
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors").exists());
        }

        @Test
        @DisplayName("❌ Should return 503 when vehicle service is unavailable")
        void createClaim_whenVehicleServiceDown_shouldReturn503() throws Exception {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            when(claimService.createClaim(any(CreateClaimRequest.class)))
                    .thenThrow(new VehicleServiceException("Service unavailable"));

            // Act & Assert
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.message").value(containsString("Service unavailable")));
        }
    }

    // ==================== GET CLAIM TESTS ====================

    @Nested
    @DisplayName("GET /api/warranty-claims/{id} - Get Claim by ID")
    class GetClaimByIdEndpointTests {

        @Test
        @DisplayName("✅ Should return claim with 200 OK when ID exists")
        void getClaimById_whenExists_shouldReturn200() throws Exception {
            // Arrange
            Long claimId = 1L;
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            ClaimResponse response = TestDataBuilder.buildClaimResponse(claim);

            when(claimService.getClaimById(claimId)).thenReturn(response);

            // Act & Assert
            mockMvc.perform(get(BASE_URL + "/{id}", claimId))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(response.getId()))
                    .andExpect(jsonPath("$.claimNumber").value(response.getClaimNumber()))
                    .andExpect(jsonPath("$.status").value(response.getStatus().toString()));

            verify(claimService, times(1)).getClaimById(claimId);
        }

        @Test
        @DisplayName("❌ Should return 404 NOT FOUND when claim doesn't exist")
        void getClaimById_whenNotFound_shouldReturn404() throws Exception {
            // Arrange
            Long claimId = 999L;
            when(claimService.getClaimById(claimId))
                    .thenThrow(new ClaimNotFoundException("Claim not found with ID: " + claimId));

            // Act & Assert
            mockMvc.perform(get(BASE_URL + "/{id}", claimId))
                    .andDo(print())
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value(containsString("Claim not found")));
        }

        @Test
        @DisplayName("❌ Should return 400 when ID is invalid")
        void getClaimById_withInvalidId_shouldReturn400() throws Exception {
            // Act & Assert
            mockMvc.perform(get(BASE_URL + "/{id}", "invalid"))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/warranty-claims/{id}/details - Get Claim Details")
    class GetClaimDetailsEndpointTests {

        @Test
        @DisplayName("✅ Should return claim details with vehicle info")
        void getClaimDetails_shouldReturnFullDetails() throws Exception {
            // Arrange
            Long claimId = 1L;
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            VehicleResponse vehicle = TestDataBuilder.buildValidVehicleResponse();

            ClaimDetailResponse detailResponse = ClaimDetailResponse.builder()
                    .claim(TestDataBuilder.buildClaimResponse(claim))
                    .vehicle(vehicle)
                    .history(Arrays.asList())
                    .build();

            when(claimService.getClaimDetailById(claimId)).thenReturn(detailResponse);

            // Act & Assert
            mockMvc.perform(get(BASE_URL + "/{id}/details", claimId))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.claim").exists())
                    .andExpect(jsonPath("$.vehicle").exists())
                    .andExpect(jsonPath("$.vehicle.vin").value(vehicle.getVin()))
                    .andExpect(jsonPath("$.history").isArray());

            verify(claimService, times(1)).getClaimDetailById(claimId);
        }
    }

    // ==================== UPDATE CLAIM TESTS ====================

    @Nested
    @DisplayName("PUT /api/warranty-claims/{id} - Update Claim")
    class UpdateClaimEndpointTests {

        @Test
        @DisplayName("✅ Should update claim and return 200 OK")
        void updateClaim_withValidRequest_shouldReturn200() throws Exception {
            // Arrange
            Long claimId = 1L;
            UpdateClaimRequest request = TestDataBuilder.buildValidUpdateClaimRequest();
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            ClaimResponse response = TestDataBuilder.buildClaimResponse(claim);

            when(claimService.updateClaim(eq(claimId), any(UpdateClaimRequest.class))).thenReturn(response);

            // Act & Assert
            mockMvc.perform(put(BASE_URL + "/{id}", claimId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(claimId));

            verify(claimService, times(1)).updateClaim(eq(claimId), any(UpdateClaimRequest.class));
        }

        @Test
        @DisplayName("❌ Should return 409 CONFLICT when claim not in DRAFT status")
        void updateClaim_whenNotDraft_shouldReturn409() throws Exception {
            // Arrange
            Long claimId = 2L;
            UpdateClaimRequest request = TestDataBuilder.buildValidUpdateClaimRequest();

            when(claimService.updateClaim(eq(claimId), any(UpdateClaimRequest.class)))
                    .thenThrow(new InvalidClaimException("Only DRAFT claims can be updated"));

            // Act & Assert
            mockMvc.perform(put(BASE_URL + "/{id}", claimId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value(containsString("DRAFT")));
        }

        @Test
        @DisplayName("❌ Should return 404 when claim not found")
        void updateClaim_whenNotFound_shouldReturn404() throws Exception {
            // Arrange
            Long claimId = 999L;
            UpdateClaimRequest request = TestDataBuilder.buildValidUpdateClaimRequest();

            when(claimService.updateClaim(eq(claimId), any(UpdateClaimRequest.class)))
                    .thenThrow(new ClaimNotFoundException("Claim not found"));

            // Act & Assert
            mockMvc.perform(put(BASE_URL + "/{id}", claimId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }
    }

    // ==================== DELETE CLAIM TESTS ====================

    @Nested
    @DisplayName("DELETE /api/warranty-claims/{id} - Delete Claim")
    class DeleteClaimEndpointTests {

        @Test
        @DisplayName("✅ Should delete claim and return 204 NO CONTENT")
        void deleteClaim_whenDraft_shouldReturn204() throws Exception {
            // Arrange
            Long claimId = 1L;
            doNothing().when(claimService).deleteClaim(claimId);

            // Act & Assert
            mockMvc.perform(delete(BASE_URL + "/{id}", claimId))
                    .andDo(print())
                    .andExpect(status().isNoContent());

            verify(claimService, times(1)).deleteClaim(claimId);
        }

        @Test
        @DisplayName("❌ Should return 409 when claim cannot be deleted")
        void deleteClaim_whenNotDraft_shouldReturn409() throws Exception {
            // Arrange
            Long claimId = 2L;
            doThrow(new InvalidClaimException("Only DRAFT claims can be deleted"))
                    .when(claimService).deleteClaim(claimId);

            // Act & Assert
            mockMvc.perform(delete(BASE_URL + "/{id}", claimId))
                    .andDo(print())
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value(containsString("DRAFT")));
        }

        @Test
        @DisplayName("❌ Should return 404 when claim not found")
        void deleteClaim_whenNotFound_shouldReturn404() throws Exception {
            // Arrange
            Long claimId = 999L;
            doThrow(new ClaimNotFoundException("Claim not found"))
                    .when(claimService).deleteClaim(claimId);

            // Act & Assert
            mockMvc.perform(delete(BASE_URL + "/{id}", claimId))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }
    }

    // ==================== WORKFLOW OPERATIONS TESTS ====================

    @Nested
    @DisplayName("POST /api/warranty-claims/{id}/submit - Submit Claim")
    class SubmitClaimEndpointTests {

        @Test
        @DisplayName("✅ Should submit claim and return 200 OK")
        void submitClaim_whenDraft_shouldReturn200() throws Exception {
            // Arrange
            Long claimId = 1L;
            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            ClaimResponse response = TestDataBuilder.buildClaimResponse(submittedClaim);

            when(claimService.submitClaim(claimId)).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post(BASE_URL + "/{id}/submit", claimId))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("SUBMITTED"))
                    .andExpect(jsonPath("$.submittedDate").exists());

            verify(claimService, times(1)).submitClaim(claimId);
        }

        @Test
        @DisplayName("❌ Should return 409 when claim already submitted")
        void submitClaim_whenAlreadySubmitted_shouldReturn409() throws Exception {
            // Arrange
            Long claimId = 2L;
            when(claimService.submitClaim(claimId))
                    .thenThrow(new InvalidClaimException("Claim already submitted"));

            // Act & Assert
            mockMvc.perform(post(BASE_URL + "/{id}/submit", claimId))
                    .andDo(print())
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("POST /api/warranty-claims/{id}/approve - Approve Claim")
    class ApproveClaimEndpointTests {

        @Test
        @DisplayName("✅ Should approve claim and return 200 OK")
        void approveClaim_withValidRequest_shouldReturn200() throws Exception {
            // Arrange
            Long claimId = 2L;
            ApprovalRequest request = TestDataBuilder.buildValidApprovalRequest();
            WarrantyClaim approvedClaim = TestDataBuilder.buildApprovedClaim();
            ClaimResponse response = TestDataBuilder.buildClaimResponse(approvedClaim);

            when(claimService.approveClaim(eq(claimId), any(ApprovalRequest.class))).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post(BASE_URL + "/{id}/approve", claimId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("APPROVED"))
                    .andExpect(jsonPath("$.approvedCost").exists())
                    .andExpect(jsonPath("$.approvedDate").exists());

            verify(claimService, times(1)).approveClaim(eq(claimId), any(ApprovalRequest.class));
        }

        @Test
        @DisplayName("❌ Should return 409 when claim not in SUBMITTED status")
        void approveClaim_whenNotSubmitted_shouldReturn409() throws Exception {
            // Arrange
            Long claimId = 1L;
            ApprovalRequest request = TestDataBuilder.buildValidApprovalRequest();

            when(claimService.approveClaim(eq(claimId), any(ApprovalRequest.class)))
                    .thenThrow(new InvalidClaimException("Claim must be SUBMITTED to approve"));

            // Act & Assert
            mockMvc.perform(post(BASE_URL + "/{id}/approve", claimId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("❌ Should return 400 when approval request is invalid")
        void approveClaim_withInvalidRequest_shouldReturn400() throws Exception {
            // Arrange
            Long claimId = 2L;
            ApprovalRequest request = ApprovalRequest.builder()
                    .approvedCost(null) // Missing required field
                    .build();

            // Act & Assert
            mockMvc.perform(post(BASE_URL + "/{id}/approve", claimId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /api/warranty-claims/{id}/reject - Reject Claim")
    class RejectClaimEndpointTests {

        @Test
        @DisplayName("✅ Should reject claim with reason and return 200 OK")
        void rejectClaim_withValidReason_shouldReturn200() throws Exception {
            // Arrange
            Long claimId = 2L;
            RejectionRequest request = TestDataBuilder.buildValidRejectionRequest();
            WarrantyClaim rejectedClaim = TestDataBuilder.buildRejectedClaim();
            ClaimResponse response = TestDataBuilder.buildClaimResponse(rejectedClaim);

            when(claimService.rejectClaim(eq(claimId), any(RejectionRequest.class))).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post(BASE_URL + "/{id}/reject", claimId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("REJECTED"))
                    .andExpect(jsonPath("$.rejectionReason").exists())
                    .andExpect(jsonPath("$.rejectedDate").exists());

            verify(claimService, times(1)).rejectClaim(eq(claimId), any(RejectionRequest.class));
        }

        @Test
        @DisplayName("❌ Should return 400 when rejection reason is missing")
        void rejectClaim_withoutReason_shouldReturn400() throws Exception {
            // Arrange
            Long claimId = 2L;
            RejectionRequest request = RejectionRequest.builder().build(); // Missing reason

            // Act & Assert
            mockMvc.perform(post(BASE_URL + "/{id}/reject", claimId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }
    }

    // ==================== QUERY OPERATIONS TESTS ====================

    @Nested
    @DisplayName("GET /api/warranty-claims/vehicle/{vehicleId} - Get Claims by Vehicle")
    class GetClaimsByVehicleEndpointTests {

        @Test
        @DisplayName("✅ Should return list of claims for vehicle")
        void getClaimsByVehicle_shouldReturnClaims() throws Exception {
            // Arrange
            Long vehicleId = 1L;
            List<ClaimResponse> claims = Arrays.asList(
                    TestDataBuilder.buildClaimResponse(TestDataBuilder.buildDraftClaim()),
                    TestDataBuilder.buildClaimResponse(TestDataBuilder.buildSubmittedClaim())
            );

            when(claimService.getClaimsByVehicle(vehicleId)).thenReturn(claims);

            // Act & Assert
            mockMvc.perform(get(BASE_URL + "/vehicle/{vehicleId}", vehicleId))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].vehicleId").value(vehicleId));

            verify(claimService, times(1)).getClaimsByVehicle(vehicleId);
        }

        @Test
        @DisplayName("✅ Should return empty list when no claims found")
        void getClaimsByVehicle_whenNoClaims_shouldReturnEmptyList() throws Exception {
            // Arrange
            Long vehicleId = 999L;
            when(claimService.getClaimsByVehicle(vehicleId)).thenReturn(Arrays.asList());

            // Act & Assert
            mockMvc.perform(get(BASE_URL + "/vehicle/{vehicleId}", vehicleId))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("GET /api/warranty-claims/search - Search Claims")
    class SearchClaimsEndpointTests {

        @Test
        @DisplayName("✅ Should return paginated search results")
        void searchClaims_withKeyword_shouldReturnResults() throws Exception {
            // Arrange
            String keyword = "battery";
            List<ClaimSummaryResponse> claims = Arrays.asList(
                    ClaimSummaryResponse.builder()
                            .claimNumber("WC-001")
                            .vehicleVin(TestDataBuilder.VALID_VIN)
                            .status(ClaimStatus.DRAFT)
                            .build()
            );
            Page<ClaimSummaryResponse> page = new PageImpl<>(claims, PageRequest.of(0, 10), 1);

            when(claimService.searchClaims(eq(keyword), any())).thenReturn(page);

            // Act & Assert
            mockMvc.perform(get(BASE_URL + "/search")
                            .param("keyword", keyword)
                            .param("page", "0")
                            .param("size", "10"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.totalElements").value(1));
        }
    }

    // ==================== VALIDATION TESTS ====================

    @Nested
    @DisplayName("Request Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("❌ Should validate VIN format")
        void shouldValidateVINFormat() throws Exception {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            request.setVehicleVin("123"); // Too short

            // Act & Assert
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors").isArray());
        }

        @Test
        @DisplayName("❌ Should validate cost is positive")
        void shouldValidateCostIsPositive() throws Exception {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            request.setEstimatedCost(new BigDecimal("-100"));

            // Act & Assert
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("❌ Should validate service center ID is positive")
        void shouldValidateServiceCenterIdIsPositive() throws Exception {
            // Arrange
            CreateClaimRequest request = TestDataBuilder.buildValidCreateClaimRequest();
            request.setServiceCenterId(-1L);

            // Act & Assert
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }
    }
}

