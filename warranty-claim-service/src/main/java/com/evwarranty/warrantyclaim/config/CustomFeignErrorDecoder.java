package com.evwarranty.warrantyclaim.config;

import com.evwarranty.warrantyclaim.exception.VehicleServiceException;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CustomFeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        log.error("Feign client error - Method: {}, Status: {}, Reason: {}",
                methodKey, response.status(), response.reason());

        switch (response.status()) {
            case 404:
                return new VehicleServiceException(
                        "Vehicle not found in external service"
                );
            case 503:
                return new VehicleServiceException(
                        "Vehicle service is temporarily unavailable"
                );
            case 500:
                return new VehicleServiceException(
                        "Internal error in vehicle service"
                );
            default:
                return defaultErrorDecoder.decode(methodKey, response);
        }
    }
}