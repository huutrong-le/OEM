package com.evwarranty.warrantyclaim.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidationErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    
    @JsonProperty("fieldErrors")
    private Map<String, String> fieldErrors;
    
    /**
     * Converts fieldErrors Map to List format for tests expecting 'errors' array
     */
    @JsonProperty("errors")
    public List<FieldError> getErrors() {
        if (fieldErrors == null) {
            return List.of();
        }
        return fieldErrors.entrySet().stream()
                .map(entry -> new FieldError(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
    
    /**
     * Inner class representing a single field validation error
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError {
        private String field;
        private String message;
    }
}
