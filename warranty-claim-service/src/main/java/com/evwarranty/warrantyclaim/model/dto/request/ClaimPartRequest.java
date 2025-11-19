package com.evwarranty.warrantyclaim.model.dto.request;

import com.evwarranty.warrantyclaim.model.enums.PartAction;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimPartRequest {

    @NotBlank(message = "Part code is required")
    @Size(max = 100, message = "Part code too long")
    private String partCode;

    @NotBlank(message = "Part name is required")
    @Size(max = 255, message = "Part name too long")
    private String partName;

    @Size(max = 100, message = "Serial number too long")
    private String serialNumber;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 1000, message = "Quantity too large")
    private Integer quantity;

    @NotNull(message = "Unit cost is required")
    @DecimalMin(value = "0.01", message = "Unit cost must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Invalid unit cost format")
    private BigDecimal unitCost;

    @NotNull(message = "Part action is required")
    private PartAction partAction;

    @Size(max = 1000, message = "Notes too long")
    private String notes;
}