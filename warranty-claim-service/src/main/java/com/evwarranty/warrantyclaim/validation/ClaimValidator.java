package com.evwarranty.warrantyclaim.validation;

import com.evwarranty.warrantyclaim.exception.InvalidClaimException;
import com.evwarranty.warrantyclaim.model.entity.WarrantyClaim;
import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Slf4j
public class ClaimValidator {

    public void validateClaimCreation(WarrantyClaim claim) {
        if (claim.getEstimatedCost() == null ||
                claim.getEstimatedCost().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidClaimException("Estimated cost must be greater than 0");
        }

        if (claim.getFaultDescription() == null ||
                claim.getFaultDescription().trim().isEmpty()) {
            throw new InvalidClaimException("Fault description is required");
        }

        if (claim.getFaultDescription().length() < 20) {
            throw new InvalidClaimException(
                    "Fault description must be at least 20 characters"
            );
        }
    }

    public void validateStatusTransition(ClaimStatus from, ClaimStatus to) {
        boolean isValidTransition = false;

        switch (from) {
            case DRAFT:
                isValidTransition = to == ClaimStatus.SUBMITTED || to == ClaimStatus.CANCELLED;
                break;
            case SUBMITTED:
                isValidTransition = to == ClaimStatus.UNDER_REVIEW ||
                        to == ClaimStatus.APPROVED ||
                        to == ClaimStatus.REJECTED ||
                        to == ClaimStatus.CANCELLED;
                break;
            case UNDER_REVIEW:
                isValidTransition = to == ClaimStatus.APPROVED ||
                        to == ClaimStatus.REJECTED ||
                        to == ClaimStatus.CANCELLED;
                break;
            case APPROVED:
                isValidTransition = to == ClaimStatus.IN_PROGRESS ||
                        to == ClaimStatus.CANCELLED;
                break;
            case IN_PROGRESS:
                isValidTransition = to == ClaimStatus.COMPLETED ||
                        to == ClaimStatus.CANCELLED;
                break;
            case REJECTED:
            case COMPLETED:
            case CANCELLED:
                isValidTransition = false; // Terminal states
                break;
        }

        if (!isValidTransition) {
            throw new InvalidClaimException(
                    String.format("Invalid status transition from %s to %s", from, to)
            );
        }
    }

    public void validateApprovalAmount(BigDecimal estimated, BigDecimal approved) {
        if (approved.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidClaimException("Approved cost must be greater than 0");
        }

        // Warning if approved amount is significantly higher than estimated
        BigDecimal threshold = estimated.multiply(BigDecimal.valueOf(1.5)); // 150% of estimate
        if (approved.compareTo(threshold) > 0) {
            log.warn("Approved cost ({}) exceeds 150% of estimated cost ({})",
                    approved, estimated);
        }
    }
}