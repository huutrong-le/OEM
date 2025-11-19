package com.evwarranty.vehicle.model.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleRequest {

    @NotBlank(message = "VIN is required")
    @Size(min = 17, max = 17, message = "VIN must be exactly 17 characters")
    private String vin;

    @NotBlank(message = "Model is required")
    private String model;

    @NotBlank(message = "Manufacturer is required")
    private String manufacturer;

    @Min(value = 2000, message = "Manufacturing year must be after 2000")
    @Max(value = 2030, message = "Manufacturing year must be before 2030")
    private Integer manufacturingYear;

    @Positive(message = "Battery capacity must be positive")
    private Double batteryCapacity;

    @Positive(message = "Motor power must be positive")
    private Double motorPower;

    @NotNull(message = "Purchase date is required")
    private LocalDateTime purchaseDate;

    @NotBlank(message = "Customer name is required")
    private String customerName;

    @Email(message = "Invalid email format")
    private String customerEmail;

    @Pattern(regexp = "^[0-9]{10,15}$", message = "Invalid phone number")
    private String customerPhone;
}