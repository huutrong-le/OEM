package com.evwarranty.vehicle.repository;

import com.evwarranty.vehicle.model.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByVin(String vin);

    boolean existsByVin(String vin);

    List<Vehicle> findByStatus(Vehicle.VehicleStatus status);

    @Query("SELECT v FROM Vehicle v WHERE v.warrantyEndDate < :date")
    List<Vehicle> findExpiredWarranties(LocalDateTime date);

    List<Vehicle> findByCustomerEmail(String email);
}