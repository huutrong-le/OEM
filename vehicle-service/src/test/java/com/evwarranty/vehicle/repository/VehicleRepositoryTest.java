package com.evwarranty.vehicle.repository;

import com.evwarranty.vehicle.model.entity.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class VehicleRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private VehicleRepository vehicleRepository;

    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        vehicle = Vehicle.builder()
                .vin("TESTVIN123456789")
                .model("Test Model")
                .manufacturer("Test Manufacturer")
                .manufacturingYear(2023)
                .purchaseDate(LocalDateTime.now())
                .warrantyEndDate(LocalDateTime.now().plusYears(3))
                .customerName("Test Customer")
                .status(Vehicle.VehicleStatus.ACTIVE)
                .build();
        entityManager.persist(vehicle);
        entityManager.flush();
    }

    @Test
    void whenFindByVin_andVehicleExists_thenReturnsVehicle() {
        // When
        Optional<Vehicle> foundVehicle = vehicleRepository.findByVin("TESTVIN123456789");

        // Then
        assertThat(foundVehicle).isPresent();
        assertThat(foundVehicle.get().getVin()).isEqualTo(vehicle.getVin());
    }

    @Test
    void whenFindByVin_andVehicleDoesNotExist_thenReturnsEmpty() {
        // When
        Optional<Vehicle> foundVehicle = vehicleRepository.findByVin("NONEXISTENTVIN");

        // Then
        assertThat(foundVehicle).isNotPresent();
    }

    @Test
    void whenExistsByVin_andVehicleExists_thenReturnsTrue() {
        // When
        boolean exists = vehicleRepository.existsByVin("TESTVIN123456789");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void whenExistsByVin_andVehicleDoesNotExist_thenReturnsFalse() {
        // When
        boolean exists = vehicleRepository.existsByVin("NONEXISTENTVIN");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void whenFindExpiredWarranties_andExpiredVehiclesExist_thenReturnsExpiredVehicles() {
        // Given
        Vehicle expiredVehicle = Vehicle.builder()
                .vin("EXPIREDVIN123456")
                .model("Expired Model")
                .manufacturer("Expired Manufacturer")
                .manufacturingYear(2020)
                .purchaseDate(LocalDateTime.now().minusYears(4))
                .warrantyEndDate(LocalDateTime.now().minusYears(1))
                .customerName("Expired Customer")
                .status(Vehicle.VehicleStatus.WARRANTY_EXPIRED)
                .build();
        entityManager.persist(expiredVehicle);
        entityManager.flush();

        // When
        List<Vehicle> expiredVehicles = vehicleRepository.findExpiredWarranties(LocalDateTime.now());

        // Then
        assertThat(expiredVehicles).hasSize(1);
        assertThat(expiredVehicles.get(0).getVin()).isEqualTo("EXPIREDVIN123456");
    }

    @Test
    void whenFindExpiredWarranties_andNoExpiredVehiclesExist_thenReturnsEmptyList() {
        // When
        List<Vehicle> expiredVehicles = vehicleRepository.findExpiredWarranties(LocalDateTime.now().minusYears(5));

        // Then
        assertThat(expiredVehicles).isEmpty();
    }
}
