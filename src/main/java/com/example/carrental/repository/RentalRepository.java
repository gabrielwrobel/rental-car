package com.example.carrental.repository;

import com.example.carrental.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {

        @Query("SELECT r FROM Rental r WHERE r.car.id = :carId AND " +
                        "r.status <> com.example.carrental.model.RentalStatus.RETURNED AND " +
                        "(r.startDate < :endDate AND :startDate < r.endDate)")
        List<Rental> findOverlappingRentals(
                        @Param("carId") Long carId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);
}
