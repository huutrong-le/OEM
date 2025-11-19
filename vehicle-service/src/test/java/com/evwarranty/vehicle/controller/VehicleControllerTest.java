package com.evwarranty.vehicle.controller;

import com.evwarranty.vehicle.model.dto.VehicleRequest;
import com.evwarranty.vehicle.model.dto.VehicleResponse;
import com.evwarranty.vehicle.service.VehicleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.CoreMatchers.is;


@WebMvcTest(VehicleController.class)
class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VehicleService vehicleService;

    @Autowired
    private ObjectMapper objectMapper;

    private VehicleRequest vehicleRequest;
    private VehicleResponse vehicleResponse;

    @BeforeEach
    void setUp() {
        vehicleRequest = VehicleRequest.builder()
                .vin("12345678901234567")
                .model("Test Model")
                .manufacturer("Test Manufacturer")
                .manufacturingYear(2023)
                .batteryCapacity(75.0)
                .motorPower(150.0)
                .purchaseDate(LocalDateTime.now())
                .customerName("Test Customer")
                .customerEmail("test@example.com")
                .customerPhone("1234567890")
                .build();

        vehicleResponse = VehicleResponse.builder()
                .id(1L)
                .vin("12345678901234567")
                .model("Test Model")
                .manufacturer("Test Manufacturer")
                .manufacturingYear(2023)
                .purchaseDate(vehicleRequest.getPurchaseDate())
                .customerName("Test Customer")
                .customerEmail("test@example.com")
                .status("ACTIVE")
                .build();
    }

    @Test
    void whenRegisterVehicle_withValidRequest_thenReturnsCreated() throws Exception {
        // Given
        given(vehicleService.registerVehicle(any(VehicleRequest.class))).willReturn(vehicleResponse);

        // When & Then
        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vin", is(vehicleResponse.getVin())));
    }

    @Test
    void whenRegisterVehicle_withInvalidRequest_thenReturnsBadRequest() throws Exception {
        // Given
        VehicleRequest invalidRequest = new VehicleRequest(); // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenGetVehicleByVin_andVehicleExists_thenReturnsOk() throws Exception {
        // Given
        given(vehicleService.getVehicleByVin("TESTVIN123456789")).willReturn(vehicleResponse);

        // When & Then
        mockMvc.perform(get("/api/vehicles/vin/{vin}", "TESTVIN123456789"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vin", is(vehicleResponse.getVin())));
    }

    @Test
    void whenGetAllVehicles_thenReturnsOk() throws Exception {
        // Given
        given(vehicleService.getAllVehicles()).willReturn(Collections.singletonList(vehicleResponse));

        // When & Then
        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vin", is(vehicleResponse.getVin())));
    }

    @Test
    void whenUpdateVehicle_withValidRequest_thenReturnsOk() throws Exception {
        // Given
        given(vehicleService.updateVehicle(any(Long.class), any(VehicleRequest.class))).willReturn(vehicleResponse);

        // When & Then
        mockMvc.perform(put("/api/vehicles/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vin", is(vehicleResponse.getVin())));
    }

    @Test
    void whenDeleteVehicle_thenReturnsNoContent() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/vehicles/{id}", 1L))
                .andExpect(status().isNoContent());
    }
}
