package com.example.carrental.service;

import com.example.carrental.model.Car;
import com.example.carrental.model.CarType;
import com.example.carrental.model.Rental;
import com.example.carrental.model.RentalStatus;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.RentalRepository;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.carrental.exception.ResourceNotFoundException;
import com.example.carrental.dto.RentByType;

import java.time.LocalDate;
import java.util.List;

@Service
public class RentalService {

    private final CarRepository carRepository;
    private final RentalRepository rentalRepository;

    public RentalService(CarRepository carRepository, RentalRepository rentalRepository) {
        this.carRepository = carRepository;
        this.rentalRepository = rentalRepository;
    }

    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }

    @Transactional
    public Rental rentCar(Rental rentalRequest) {
        Car car = rentalRequest.getCar();
        if (car.getId() != null) {
            car = carRepository.findById(car.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Car not found"));
            rentalRequest.setCar(car);
        }

        LocalDate startDate = rentalRequest.getStartDate();
        LocalDate endDate = rentalRequest.getEndDate();

        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Invalid date range");
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        BigDecimal totalCost = car.getPricePerDay().multiply(BigDecimal.valueOf(days));
        rentalRequest.setTotalCost(totalCost);

        List<Rental> conflicting = rentalRepository.findOverlappingRentals(car.getId(), startDate, endDate);
        if (!conflicting.isEmpty()) {
            throw new IllegalStateException("Car is already rented for this period");
        }

        rentalRequest.setStatus(RentalStatus.RENTED);
        return rentalRepository.save(rentalRequest);
    }

    @Transactional
    public Rental reserve(CarType type, LocalDate startDate, int days) {
        if (days <= 0)
            throw new IllegalArgumentException("Days must be positive");
        LocalDate endDate = startDate.plusDays(days);

        List<Car> cars = carRepository.findByType(type);
        for (Car car : cars) {
            List<Rental> conflicting = rentalRepository.findOverlappingRentals(car.getId(), startDate, endDate);
            if (conflicting.isEmpty()) {
                Rental rental = new Rental();
                rental.setCar(car);
                rental.setStartDate(startDate);
                rental.setEndDate(endDate);
                rental.setTotalCost(car.getPricePerDay().multiply(BigDecimal.valueOf(days)));
                rental.setStatus(RentalStatus.RENTED);
                return rentalRepository.save(rental);
            }
        }
        throw new ResourceNotFoundException("No available car of type " + type);
    }

    @Transactional
    public void returnCar(Long id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found"));
        rental.setStatus(RentalStatus.RETURNED);
        rentalRepository.save(rental);
    }

    @Transactional
    public Rental rentCarByType(RentByType request) {
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Invalid date range");
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);

        List<Car> cars = carRepository.findByType(request.getType());
        for (Car car : cars) {
            List<Rental> conflicting = rentalRepository.findOverlappingRentals(car.getId(), startDate, endDate);
            if (conflicting.isEmpty()) {
                Rental rental = new Rental();
                rental.setCar(car);
                rental.setCustomerName(request.getCustomerName());
                rental.setStartDate(startDate);
                rental.setEndDate(endDate);
                rental.setTotalCost(car.getPricePerDay().multiply(BigDecimal.valueOf(days)));
                rental.setStatus(RentalStatus.RENTED);
                return rentalRepository.save(rental);
            }
        }
        throw new ResourceNotFoundException("No available car of type " + request.getType());
    }
}
