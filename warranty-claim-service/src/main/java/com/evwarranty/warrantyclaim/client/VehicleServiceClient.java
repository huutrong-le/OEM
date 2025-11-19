package com.evwarranty.warrantyclaim.client;

import com.evwarranty.warrantyclaim.client.fallback.VehicleServiceClientFallback;
import com.evwarranty.warrantyclaim.config.FeignConfig;
import com.evwarranty.warrantyclaim.model.dto.response.VehicleResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "vehicle-service",
        url = "${services.vehicle-service.url}",
        configuration = FeignConfig.class,
        fallback = VehicleServiceClientFallback.class
)
public interface VehicleServiceClient {

    @GetMapping("/api/vehicles/{id}")
    @CircuitBreaker(name = "vehicleService", fallbackMethod = "getVehicleByIdFallback")
    @Retry(name = "vehicleService")
    VehicleResponse getVehicleById(@PathVariable("id") Long id);

    @GetMapping("/api/vehicles/vin/{vin}")
    @CircuitBreaker(name = "vehicleService", fallbackMethod = "getVehicleByVinFallback")
    @Retry(name = "vehicleService")
    VehicleResponse getVehicleByVin(@PathVariable("vin") String vin);

    // Fallback methods
    default VehicleResponse getVehicleByIdFallback(Long id, Throwable throwable) {
        throw new com.evwarranty.warrantyclaim.exception.VehicleServiceException(
                "Vehicle service is unavailable: " + throwable.getMessage()
        );
    }

    default VehicleResponse getVehicleByVinFallback(String vin, Throwable throwable) {
        throw new com.evwarranty.warrantyclaim.exception.VehicleServiceException(
                "Vehicle service is unavailable: " + throwable.getMessage()
        );
    }
}