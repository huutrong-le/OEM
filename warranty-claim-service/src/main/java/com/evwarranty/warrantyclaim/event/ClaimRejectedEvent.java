package com.evwarranty.warrantyclaim.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ClaimRejectedEvent extends ClaimEvent {

    private String rejectionReason;
    private String rejectedBy;
    private Long serviceCenterId;
    private String vehicleVin;
}