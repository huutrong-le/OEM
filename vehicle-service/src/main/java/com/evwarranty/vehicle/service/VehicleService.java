package com.evwarranty.vehicle.service;

import com.evwarranty.vehicle.model.dto.VehicleRequest;
import com.evwarranty.vehicle.model.dto.VehicleResponse;

import java.util.List;

public interface VehicleService {
    VehicleResponse registerVehicle(VehicleRequest request);
    VehicleResponse getVehicleByVin(String vin);
    VehicleResponse getVehicleById(Long id);
    List<VehicleResponse> getAllVehicles();
    VehicleResponse updateVehicle(Long id, VehicleRequest request);
    void deleteVehicle(Long id);
}