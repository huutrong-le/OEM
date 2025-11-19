package com.evwarranty.warrantyclaim.event;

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
public class ClaimCompletedEvent extends ClaimEvent {

    private Long serviceCenterId;
    private String vehicleVin;
    private BigDecimal finalCost;
}