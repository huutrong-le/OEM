package com.evwarranty.warrantyclaim.model.dto.response;

import com.evwarranty.warrantyclaim.model.enums.PartAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimPartResponse {

    private Long id;
    private String partCode;
    private String partName;
    private String serialNumber;
    private Integer quantity;
    private BigDecimal unitCost;
    private BigDecimal totalCost;
    private PartAction partAction;
    private String notes;
    private LocalDateTime createdAt;
}