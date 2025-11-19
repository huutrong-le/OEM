package com.evwarranty.warrantyclaim.event;

import com.evwarranty.warrantyclaim.model.enums.FaultCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ClaimSubmittedEvent extends ClaimEvent {

    private Long vehicleId;
    private String vehicleVin;
    private Long serviceCenterId;
    private String serviceCenterName;
    private FaultCategory faultCategory;
    private BigDecimal estimatedCost;
    private String faultDescription;
}