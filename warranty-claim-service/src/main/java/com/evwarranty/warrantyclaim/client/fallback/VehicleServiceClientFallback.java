package com.evwarranty.warrantyclaim.client.fallback;

import com.evwarranty.warrantyclaim.client.VehicleServiceClient;
import com.evwarranty.warrantyclaim.exception.VehicleServiceException;
import com.evwarranty.warrantyclaim.model.dto.response.VehicleResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class VehicleServiceClientFallback implements VehicleServiceClient {

    @Override
    public VehicleResponse getVehicleById(Long id) {
        log.error("Fallback triggered for getVehicleById with ID: {}", id);
        throw new VehicleServiceException(
                "Vehicle service is temporarily unavailable. Please try again later."
        );
    }

    @Override
    public VehicleResponse getVehicleByVin(String vin) {
        log.error("Fallback triggered for getVehicleByVin with VIN: {}", vin);
        throw new VehicleServiceException(
                "Vehicle service is temporarily unavailable. Please try again later."
        );
    }
}