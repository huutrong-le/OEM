package com.evwarranty.vehicle.service;

import com.evwarranty.vehicle.exception.VehicleAlreadyExistsException;
import com.evwarranty.vehicle.exception.VehicleNotFoundException;
import com.evwarranty.vehicle.model.dto.VehicleRequest;
import com.evwarranty.vehicle.model.dto.VehicleResponse;
import com.evwarranty.vehicle.model.entity.Vehicle;
import com.evwarranty.vehicle.repository.VehicleRepository;
import com.evwarranty.vehicle.service.impl.VehicleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    private Vehicle vehicle;
    private VehicleRequest vehicleRequest;

    @BeforeEach
    void setUp() {
        vehicleRequest = VehicleRequest.builder()
                .vin("TESTVIN123456789")
                .model("Test Model")
                .manufacturer("Test Manufacturer")
                .manufacturingYear(2023)
                .purchaseDate(LocalDateTime.now())
                .customerName("Test Customer")
                .customerEmail("test@example.com")
                .build();

        vehicle = Vehicle.builder()
                .id(1L)
                .vin("TESTVIN123456789")
                .model("Test Model")
                .manufacturer("Test Manufacturer")
                .manufacturingYear(2023)
                .purchaseDate(vehicleRequest.getPurchaseDate())
                .warrantyStartDate(vehicleRequest.getPurchaseDate())
                .warrantyEndDate(vehicleRequest.getPurchaseDate().plusYears(3))
                .customerName("Test Customer")
                .customerEmail("test@example.com")
                .status(Vehicle.VehicleStatus.ACTIVE)
                .build();
    }

    @Test
    void whenRegisterVehicle_withValidData_thenReturnsVehicleResponse() {
        // Given
        when(vehicleRepository.existsByVin(any(String.class))).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);

        // When
        VehicleResponse response = vehicleService.registerVehicle(vehicleRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getVin()).isEqualTo(vehicleRequest.getVin());
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
    }

    @Test
    void whenRegisterVehicle_withExistingVin_thenThrowsVehicleAlreadyExistsException() {
        // Given
        when(vehicleRepository.existsByVin(any(String.class))).thenReturn(true);

        // When & Then
        assertThrows(VehicleAlreadyExistsException.class, () -> {
            vehicleService.registerVehicle(vehicleRequest);
        });
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void whenGetVehicleByVin_andVehicleExists_thenReturnsVehicleResponse() {
        // Given
        when(vehicleRepository.findByVin("TESTVIN123456789")).thenReturn(Optional.of(vehicle));

        // When
        VehicleResponse response = vehicleService.getVehicleByVin("TESTVIN123456789");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getVin()).isEqualTo("TESTVIN123456789");
    }

    @Test
    void whenGetVehicleByVin_andVehicleDoesNotExist_thenThrowsVehicleNotFoundException() {
        // Given
        when(vehicleRepository.findByVin("NONEXISTENTVIN")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(VehicleNotFoundException.class, () -> {
            vehicleService.getVehicleByVin("NONEXISTENTVIN");
        });
    }

    @Test
    void whenGetAllVehicles_thenReturnsListOfVehicleResponses() {
        // Given
        when(vehicleRepository.findAll()).thenReturn(List.of(vehicle));

        // When
        List<VehicleResponse> responses = vehicleService.getAllVehicles();

        // Then
        assertThat(responses).isNotNull();
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getVin()).isEqualTo(vehicle.getVin());
    }

    @Test
    void whenUpdateVehicle_andVehicleExists_thenReturnsUpdatedVehicleResponse() {
        // Given
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        VehicleRequest updateRequest = VehicleRequest.builder().model("Updated Model").manufacturer("Updated Manufacturer").customerName("Updated Customer").customerEmail("update@test.com").build();


        // When
        VehicleResponse response = vehicleService.updateVehicle(1L, updateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getModel()).isEqualTo("Updated Model");
        verify(vehicleRepository, times(1)).save(vehicle);
    }

    @Test
    void whenUpdateVehicle_andVehicleDoesNotExist_thenThrowsVehicleNotFoundException() {
        // Given
        when(vehicleRepository.findById(99L)).thenReturn(Optional.empty());
        VehicleRequest updateRequest = new VehicleRequest();

        // When & Then
        assertThrows(VehicleNotFoundException.class, () -> {
            vehicleService.updateVehicle(99L, updateRequest);
        });
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void whenDeleteVehicle_andVehicleExists_thenDeletesVehicle() {
        // Given
        when(vehicleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(vehicleRepository).deleteById(1L);

        // When
        vehicleService.deleteVehicle(1L);

        // Then
        verify(vehicleRepository, times(1)).deleteById(1L);
    }

    @Test
    void whenDeleteVehicle_andVehicleDoesNotExist_thenThrowsVehicleNotFoundException() {
        // Given
        when(vehicleRepository.existsById(99L)).thenReturn(false);

        // When & Then
        assertThrows(VehicleNotFoundException.class, () -> {
            vehicleService.deleteVehicle(99L);
        });
        verify(vehicleRepository, never()).deleteById(anyLong());
    }
}
