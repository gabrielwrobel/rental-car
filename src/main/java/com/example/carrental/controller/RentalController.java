package com.example.carrental.controller;

import com.example.carrental.model.Rental;
import com.example.carrental.dto.RentByType;
import com.example.carrental.service.RentalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {
    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping
    public List<Rental> getAllRentals() {
        return rentalService.getAllRentals();
    }

    @PostMapping
    public ResponseEntity<Rental> rentCarById(@RequestBody Rental rental) {
        return ResponseEntity.ok(rentalService.rentCar(rental));
    }

    @PostMapping("/type")
    public ResponseEntity<Rental> rentCarByType(@RequestBody RentByType request) {
        return ResponseEntity.ok(rentalService.rentCarByType(request));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<Void> returnCar(@PathVariable Long id) {
        rentalService.returnCar(id);
        return ResponseEntity.ok().build();
    }
}
