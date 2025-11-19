package com.evwarranty.warrantyclaim.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class ClaimEvent implements Serializable {

    private String eventId;
    private LocalDateTime eventTimestamp;
    private String eventType;
    private Long claimId;
    private String claimNumber;
}