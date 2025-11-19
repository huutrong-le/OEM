package com.evwarranty.warrantyclaim.repository;

import com.evwarranty.warrantyclaim.model.entity.*;
import com.evwarranty.warrantyclaim.model.enums.*;
import com.evwarranty.warrantyclaim.util.TestDataBuilder;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive Repository Tests for WarrantyClaimRepository
 *
 * Uses @DataJpaTest with Testcontainers PostgreSQL for real database testing
 * Tests custom queries, pagination, and entity relationships
 *
 * @author Senior QA Engineer
 * @since 2024-11-15
 */
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("WarrantyClaimRepository Database Tests")
class WarrantyClaimRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("warranty_claim_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private WarrantyClaimRepository claimRepository;

    @Autowired
    private ClaimPartRepository partRepository;

    @Autowired
    private ClaimHistoryRepository historyRepository;

    @Autowired
    private TestEntityManager entityManager;

    private WarrantyClaim testClaim;

    @BeforeEach
    void setUp() {
        // Clear all data before each test
        claimRepository.deleteAll();

        // Create test claim
        testClaim = TestDataBuilder.buildDraftClaim();
        testClaim.setId(null); // Let DB generate ID
    }

    // ==================== BASIC CRUD TESTS ====================

    @Nested
    @DisplayName("Basic CRUD Operations")
    class BasicCrudTests {

        @Test
        @DisplayName("✅ Should save and retrieve claim by ID")
        void saveAndFindById_shouldWork() {
            // Arrange & Act
            WarrantyClaim saved = claimRepository.save(testClaim);
            entityManager.flush();
            entityManager.clear();

            // Assert
            Optional<WarrantyClaim> found = claimRepository.findById(saved.getId());
            assertThat(found).isPresent();
            assertThat(found.get().getClaimNumber()).isEqualTo(testClaim.getClaimNumber());
            assertThat(found.get().getVehicleVin()).isEqualTo(testClaim.getVehicleVin());
            assertThat(found.get().getStatus()).isEqualTo(ClaimStatus.DRAFT);
        }

        @Test
        @DisplayName("✅ Should update existing claim")
        void update_shouldModifyExistingClaim() {
            // Arrange
            WarrantyClaim saved = claimRepository.save(testClaim);
            entityManager.flush();
            entityManager.clear();

            // Act
            WarrantyClaim toUpdate = claimRepository.findById(saved.getId()).get();
            toUpdate.setFaultDescription("Updated description");
            toUpdate.setStatus(ClaimStatus.SUBMITTED);
            WarrantyClaim updated = claimRepository.save(toUpdate);
            entityManager.flush();
            entityManager.clear();

            // Assert
            WarrantyClaim retrieved = claimRepository.findById(updated.getId()).get();
            assertThat(retrieved.getFaultDescription()).isEqualTo("Updated description");
            assertThat(retrieved.getStatus()).isEqualTo(ClaimStatus.SUBMITTED);
        }

        @Test
        @DisplayName("✅ Should delete claim by ID")
        void delete_shouldRemoveClaim() {
            // Arrange
            WarrantyClaim saved = claimRepository.save(testClaim);
            Long id = saved.getId();
            entityManager.flush();

            // Act
            claimRepository.deleteById(id);
            entityManager.flush();
            entityManager.clear();

            // Assert
            Optional<WarrantyClaim> found = claimRepository.findById(id);
            assertThat(found).isEmpty();
        }
    }

    // ==================== CUSTOM QUERY TESTS ====================

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryTests {

        @Test
        @DisplayName("✅ findByClaimNumber() - should find claim by unique claim number")
        void findByClaimNumber_shouldReturnClaim() {
            // Arrange
            claimRepository.save(testClaim);
            entityManager.flush();

            // Act
            Optional<WarrantyClaim> found = claimRepository.findByClaimNumber(testClaim.getClaimNumber());

            // Assert
            assertThat(found).isPresent();
            assertThat(found.get().getClaimNumber()).isEqualTo(testClaim.getClaimNumber());
        }

        @Test
        @DisplayName("✅ existsByClaimNumber() - should check claim number existence")
        void existsByClaimNumber_shouldReturnTrue() {
            // Arrange
            claimRepository.save(testClaim);
            entityManager.flush();

            // Act
            boolean exists = claimRepository.existsByClaimNumber(testClaim.getClaimNumber());

            // Assert
            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("✅ findByVehicleId() - should find all claims for a vehicle")
        void findByVehicleId_shouldReturnAllVehicleClaims() {
            // Arrange
            Long vehicleId = 1L;
            WarrantyClaim claim1 = TestDataBuilder.buildDraftClaim();
            claim1.setId(null);
            claim1.setVehicleId(vehicleId);
            claim1.setClaimNumber("WC-001");

            WarrantyClaim claim2 = TestDataBuilder.buildSubmittedClaim();
            claim2.setId(null);
            claim2.setVehicleId(vehicleId);
            claim2.setClaimNumber("WC-002");

            claimRepository.save(claim1);
            claimRepository.save(claim2);
            entityManager.flush();

            // Act
            List<WarrantyClaim> claims = claimRepository.findByVehicleId(vehicleId);

            // Assert
            assertThat(claims).hasSize(2);
            assertThat(claims).extracting(WarrantyClaim::getVehicleId)
                    .containsOnly(vehicleId);
        }

        @Test
        @DisplayName("✅ findByServiceCenterId() - should find claims by service center")
        void findByServiceCenterId_shouldReturnServiceCenterClaims() {
            // Arrange
            Long serviceCenterId = 100L;
            testClaim.setServiceCenterId(serviceCenterId);
            claimRepository.save(testClaim);
            entityManager.flush();

            // Act
            List<WarrantyClaim> claims = claimRepository.findByServiceCenterId(serviceCenterId);

            // Assert
            assertThat(claims).isNotEmpty();
            assertThat(claims.get(0).getServiceCenterId()).isEqualTo(serviceCenterId);
        }

        @Test
        @DisplayName("✅ findByStatus() - should find claims by status")
        void findByStatus_shouldReturnClaimsWithStatus() {
            // Arrange
            WarrantyClaim draftClaim = TestDataBuilder.buildDraftClaim();
            draftClaim.setId(null);
            draftClaim.setClaimNumber("WC-DRAFT-001");

            WarrantyClaim submittedClaim = TestDataBuilder.buildSubmittedClaim();
            submittedClaim.setId(null);
            submittedClaim.setClaimNumber("WC-SUBMITTED-001");

            claimRepository.save(draftClaim);
            claimRepository.save(submittedClaim);
            entityManager.flush();

            // Act
            List<WarrantyClaim> draftClaims = claimRepository.findByStatus(ClaimStatus.DRAFT);
            List<WarrantyClaim> submittedClaims = claimRepository.findByStatus(ClaimStatus.SUBMITTED);

            // Assert
            assertThat(draftClaims).hasSize(1);
            assertThat(draftClaims.get(0).getStatus()).isEqualTo(ClaimStatus.DRAFT);

            assertThat(submittedClaims).hasSize(1);
            assertThat(submittedClaims.get(0).getStatus()).isEqualTo(ClaimStatus.SUBMITTED);
        }

        @Test
        @DisplayName("✅ findByFaultCategory() - should find claims by fault category")
        void findByFaultCategory_shouldReturnClaimsWithCategory() {
            // Arrange
            testClaim.setFaultCategory(FaultCategory.BATTERY);
            claimRepository.save(testClaim);
            entityManager.flush();

            // Act
            List<WarrantyClaim> claims = claimRepository.findByFaultCategory(FaultCategory.BATTERY);

            // Assert
            assertThat(claims).isNotEmpty();
            assertThat(claims.get(0).getFaultCategory()).isEqualTo(FaultCategory.BATTERY);
        }

        @Test
        @DisplayName("✅ countByStatus() - should count claims by status")
        void countByStatus_shouldReturnCorrectCount() {
            // Arrange
            WarrantyClaim claim1 = TestDataBuilder.buildDraftClaim();
            claim1.setId(null);
            claim1.setClaimNumber("WC-001");

            WarrantyClaim claim2 = TestDataBuilder.buildDraftClaim();
            claim2.setId(null);
            claim2.setClaimNumber("WC-002");

            claimRepository.save(claim1);
            claimRepository.save(claim2);
            entityManager.flush();

            // Act
            Long count = claimRepository.countByStatus(ClaimStatus.DRAFT);

            // Assert
            assertThat(count).isEqualTo(2L);
        }
    }

    // ==================== PAGINATION TESTS ====================

    @Nested
    @DisplayName("Pagination Tests")
    class PaginationTests {

        @Test
        @DisplayName("✅ Should paginate claims correctly")
        void findAll_withPageable_shouldPaginate() {
            // Arrange
            for (int i = 0; i < 15; i++) {
                WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
                claim.setId(null);
                claim.setClaimNumber("WC-" + String.format("%03d", i));
                claimRepository.save(claim);
            }
            entityManager.flush();

            Pageable pageable = PageRequest.of(0, 10);

            // Act
            Page<WarrantyClaim> page = claimRepository.findAll(pageable);

            // Assert
            assertThat(page.getContent()).hasSize(10);
            assertThat(page.getTotalElements()).isEqualTo(15);
            assertThat(page.getTotalPages()).isEqualTo(2);
            assertThat(page.hasNext()).isTrue();
        }

        @Test
        @DisplayName("✅ Should paginate findByVehicleId()")
        void findByVehicleId_withPageable_shouldPaginate() {
            // Arrange
            Long vehicleId = 1L;
            for (int i = 0; i < 12; i++) {
                WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
                claim.setId(null);
                claim.setVehicleId(vehicleId);
                claim.setClaimNumber("WC-VEH-" + String.format("%03d", i));
                claimRepository.save(claim);
            }
            entityManager.flush();

            Pageable pageable = PageRequest.of(0, 5);

            // Act
            Page<WarrantyClaim> page = claimRepository.findByVehicleId(vehicleId, pageable);

            // Assert
            assertThat(page.getContent()).hasSize(5);
            assertThat(page.getTotalElements()).isEqualTo(12);
            assertThat(page.getTotalPages()).isEqualTo(3);
        }
    }

    // ==================== COMPLEX QUERY TESTS ====================

    @Nested
    @DisplayName("Complex Query Tests")
    class ComplexQueryTests {

        @Test
        @DisplayName("✅ findPendingClaims() - should find SUBMITTED and UNDER_REVIEW claims")
        void findPendingClaims_shouldReturnPendingClaims() {
            // Arrange
            WarrantyClaim submitted = TestDataBuilder.buildSubmittedClaim();
            submitted.setId(null);
            submitted.setClaimNumber("WC-SUBMIT-001");

            WarrantyClaim underReview = TestDataBuilder.buildSubmittedClaim();
            underReview.setId(null);
            underReview.setStatus(ClaimStatus.UNDER_REVIEW);
            underReview.setClaimNumber("WC-REVIEW-001");

            WarrantyClaim approved = TestDataBuilder.buildApprovedClaim();
            approved.setId(null);
            approved.setClaimNumber("WC-APPROVED-001");

            claimRepository.save(submitted);
            claimRepository.save(underReview);
            claimRepository.save(approved);
            entityManager.flush();

            // Act
            List<WarrantyClaim> pending = claimRepository.findPendingClaims();

            // Assert
            assertThat(pending).hasSize(2);
            assertThat(pending).extracting(WarrantyClaim::getStatus)
                    .containsOnly(ClaimStatus.SUBMITTED, ClaimStatus.UNDER_REVIEW);
        }

        @Test
        @DisplayName("✅ findOverdueClaims() - should find claims submitted before cutoff date")
        void findOverdueClaims_shouldReturnOverdueClaims() {
            // Arrange
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);

            WarrantyClaim overdueClaim = TestDataBuilder.buildSubmittedClaim();
            overdueClaim.setId(null);
            overdueClaim.setClaimNumber("WC-OVERDUE-001");
            overdueClaim.setSubmittedDate(LocalDateTime.now().minusDays(10));

            WarrantyClaim recentClaim = TestDataBuilder.buildSubmittedClaim();
            recentClaim.setId(null);
            recentClaim.setClaimNumber("WC-RECENT-001");
            recentClaim.setSubmittedDate(LocalDateTime.now().minusDays(2));

            claimRepository.save(overdueClaim);
            claimRepository.save(recentClaim);
            entityManager.flush();

            // Act
            List<WarrantyClaim> overdue = claimRepository.findOverdueClaims(cutoffDate);

            // Assert
            assertThat(overdue).hasSize(1);
            assertThat(overdue.get(0).getClaimNumber()).isEqualTo("WC-OVERDUE-001");
        }

        @Test
        @DisplayName("✅ findBySubmittedDateBetween() - should find claims in date range")
        void findBySubmittedDateBetween_shouldReturnClaimsInRange() {
            // Arrange
            LocalDateTime startDate = LocalDateTime.now().minusDays(10);
            LocalDateTime endDate = LocalDateTime.now().minusDays(5);

            WarrantyClaim inRange = TestDataBuilder.buildSubmittedClaim();
            inRange.setId(null);
            inRange.setClaimNumber("WC-IN-RANGE");
            inRange.setSubmittedDate(LocalDateTime.now().minusDays(7));

            WarrantyClaim outOfRange = TestDataBuilder.buildSubmittedClaim();
            outOfRange.setId(null);
            outOfRange.setClaimNumber("WC-OUT-RANGE");
            outOfRange.setSubmittedDate(LocalDateTime.now().minusDays(15));

            claimRepository.save(inRange);
            claimRepository.save(outOfRange);
            entityManager.flush();

            // Act
            List<WarrantyClaim> claims = claimRepository.findBySubmittedDateBetween(startDate, endDate);

            // Assert
            assertThat(claims).hasSize(1);
            assertThat(claims.get(0).getClaimNumber()).isEqualTo("WC-IN-RANGE");
        }
    }

    // ==================== RELATIONSHIP TESTS ====================

    @Nested
    @DisplayName("Entity Relationship Tests")
    class RelationshipTests {

        @Test
        @DisplayName("✅ Should cascade save claim with parts")
        void save_withParts_shouldCascade() {
            // Arrange
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            claim.setId(null);

            ClaimPart part = TestDataBuilder.buildClaimPart(claim);
            part.setId(null);
            claim.addPart(part);

            // Act
            WarrantyClaim saved = claimRepository.save(claim);
            entityManager.flush();
            entityManager.clear();

            // Assert
            WarrantyClaim retrieved = claimRepository.findById(saved.getId()).get();
            assertThat(retrieved.getParts()).isNotEmpty();
            assertThat(retrieved.getParts().get(0).getPartCode()).isEqualTo("BAT-MODULE-2024");
        }

        @Test
        @DisplayName("✅ Should cascade delete claim with parts")
        void delete_shouldCascadeDeleteParts() {
            // Arrange
            WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
            claim.setId(null);

            ClaimPart part = TestDataBuilder.buildClaimPart(claim);
            part.setId(null);
            claim.addPart(part);

            WarrantyClaim saved = claimRepository.save(claim);
            Long claimId = saved.getId();
            entityManager.flush();
            entityManager.clear();

            // Act
            claimRepository.deleteById(claimId);
            entityManager.flush();

            // Assert
            assertThat(claimRepository.findById(claimId)).isEmpty();
            // Parts should be deleted by cascade
            assertThat(partRepository.findAll()).isEmpty();
        }
    }

    // ==================== PERFORMANCE TESTS ====================

    @Nested
    @DisplayName("Performance Tests")
    class PerformanceTests {

        @Test
        @DisplayName("✅ Should handle bulk save efficiently")
        void bulkSave_shouldBeEfficient() {
            // Arrange
            List<WarrantyClaim> claims = new java.util.ArrayList<>();
            for (int i = 0; i < 100; i++) {
                WarrantyClaim claim = TestDataBuilder.buildDraftClaim();
                claim.setId(null);
                claim.setClaimNumber("WC-BULK-" + String.format("%03d", i));
                claims.add(claim);
            }

            // Act
            long startTime = System.currentTimeMillis();
            claimRepository.saveAll(claims);
            entityManager.flush();
            long endTime = System.currentTimeMillis();

            // Assert
            assertThat(claimRepository.count()).isEqualTo(100);
            assertThat(endTime - startTime).isLessThan(5000); // Should complete in less than 5 seconds
        }
    }
}

