package com.evwarranty.vehicle.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponse {

    private Long id;
    private String vin;
    private String model;
    private String manufacturer;
    private Integer manufacturingYear;
    private Double batteryCapacity;
    private Double motorPower;
    private LocalDateTime purchaseDate;
    private LocalDateTime warrantyStartDate;
    private LocalDateTime warrantyEndDate;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}