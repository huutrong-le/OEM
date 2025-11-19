package com.evwarranty.warrantyclaim.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleRegisteredEvent implements Serializable {

    private Long vehicleId;
    private String vin;
    private String model;
    private String manufacturer;
    private String customerEmail;
    private LocalDateTime warrantyStartDate;
    private LocalDateTime warrantyEndDate;
    private LocalDateTime eventTimestamp;
}