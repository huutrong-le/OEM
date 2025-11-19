package com.evwarranty.vehicle.service.impl;

import com.evwarranty.vehicle.exception.VehicleAlreadyExistsException;
import com.evwarranty.vehicle.exception.VehicleNotFoundException;
import com.evwarranty.vehicle.model.dto.VehicleRequest;
import com.evwarranty.vehicle.model.dto.VehicleResponse;
import com.evwarranty.vehicle.model.entity.Vehicle;
import com.evwarranty.vehicle.repository.VehicleRepository;
import com.evwarranty.vehicle.service.VehicleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    @Override
    @Transactional
    public VehicleResponse registerVehicle(VehicleRequest request) {
        log.info("Registering vehicle with VIN: {}", request.getVin());

        if (vehicleRepository.existsByVin(request.getVin())) {
            throw new VehicleAlreadyExistsException(
                    "Vehicle with VIN " + request.getVin() + " already exists"
            );
        }

        Vehicle vehicle = Vehicle.builder()
                .vin(request.getVin())
                .model(request.getModel())
                .manufacturer(request.getManufacturer())
                .manufacturingYear(request.getManufacturingYear())
                .batteryCapacity(request.getBatteryCapacity())
                .motorPower(request.getMotorPower())
                .purchaseDate(request.getPurchaseDate())
                .warrantyStartDate(request.getPurchaseDate())
                .warrantyEndDate(request.getPurchaseDate().plusYears(3))
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .customerPhone(request.getCustomerPhone())
                .status(Vehicle.VehicleStatus.ACTIVE)
                .build();

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle registered successfully with ID: {}", savedVehicle.getId());

        return mapToResponse(savedVehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleByVin(String vin) {
        log.info("Fetching vehicle with VIN: {}", vin);

        Vehicle vehicle = vehicleRepository.findByVin(vin)
                .orElseThrow(() -> new VehicleNotFoundException(
                        "Vehicle with VIN " + vin + " not found"
                ));

        return mapToResponse(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id) {
        log.info("Fetching vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException(
                        "Vehicle with ID " + id + " not found"
                ));

        return mapToResponse(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles() {
        log.info("Fetching all vehicles");

        return vehicleRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        log.info("Updating vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException(
                        "Vehicle with ID " + id + " not found"
                ));

        // Update fields
        vehicle.setModel(request.getModel());
        vehicle.setManufacturer(request.getManufacturer());
        vehicle.setCustomerName(request.getCustomerName());
        vehicle.setCustomerEmail(request.getCustomerEmail());
        vehicle.setCustomerPhone(request.getCustomerPhone());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle updated successfully");

        return mapToResponse(updatedVehicle);
    }

    @Override
    @Transactional
    public void deleteVehicle(Long id) {
        log.info("Deleting vehicle with ID: {}", id);

        if (!vehicleRepository.existsById(id)) {
            throw new VehicleNotFoundException(
                    "Vehicle with ID " + id + " not found"
            );
        }

        vehicleRepository.deleteById(id);
        log.info("Vehicle deleted successfully");
    }

    private VehicleResponse mapToResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .vin(vehicle.getVin())
                .model(vehicle.getModel())
                .manufacturer(vehicle.getManufacturer())
                .manufacturingYear(vehicle.getManufacturingYear())
                .batteryCapacity(vehicle.getBatteryCapacity())
                .motorPower(vehicle.getMotorPower())
                .purchaseDate(vehicle.getPurchaseDate())
                .warrantyStartDate(vehicle.getWarrantyStartDate())
                .warrantyEndDate(vehicle.getWarrantyEndDate())
                .customerName(vehicle.getCustomerName())
                .customerEmail(vehicle.getCustomerEmail())
                .customerPhone(vehicle.getCustomerPhone())
                .status(vehicle.getStatus().name())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }
}