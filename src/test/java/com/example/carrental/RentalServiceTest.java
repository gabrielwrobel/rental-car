package com.example.carrental;

import com.example.carrental.model.Car;
import com.example.carrental.model.CarType;
import com.example.carrental.model.Rental;
import com.example.carrental.model.RentalStatus;
import com.example.carrental.dto.RentByType;
import com.example.carrental.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.RentalRepository;
import com.example.carrental.service.RentalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RentalServiceTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private RentalService rentalService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldReserveCarWhenAvailable() {
        Car car = new Car(CarType.SEDAN);
        car.setId(1L);
        car.setPricePerDay(BigDecimal.valueOf(150L));
        when(carRepository.findByType(CarType.SEDAN)).thenReturn(List.of(car));
        when(rentalRepository.findOverlappingRentals(any(), any(), any())).thenReturn(Collections.emptyList());
        when(rentalRepository.save(any(Rental.class))).thenAnswer(i -> i.getArguments()[0]);

        Rental rental = rentalService.reserve(CarType.SEDAN, LocalDate.now(), 5);

        assertNotNull(rental);
        assertEquals(car, rental.getCar());
        assertEquals(RentalStatus.RENTED, rental.getStatus());
        verify(rentalRepository, times(1)).save(any(Rental.class));
    }

    @Test
    void shouldThrowExceptionWhenNotAvailable() {
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> rentalService.reserve(CarType.SUV, LocalDate.now(), 5));
        assertEquals("No available car of type " + CarType.SUV, ex.getMessage());
    }

    @Test
    void shouldReturnCarAndSetStatus() {
        Rental rental = new Rental();
        rental.setId(1L);
        rental.setStatus(RentalStatus.RENTED);

        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(i -> i.getArguments()[0]);

        rentalService.returnCar(1L);

        assertEquals(RentalStatus.RETURNED, rental.getStatus());
        verify(rentalRepository).save(rental);
    }

    @Test
    void shouldThrowExceptionWhenReturningNonExistentRental() {
        when(rentalRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> rentalService.returnCar(999L));
        assertEquals("Rental not found", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenSpecificCarIsAlreadyRented() {
        Car car = new Car(CarType.SEDAN);
        car.setId(1L);
        car.setPricePerDay(BigDecimal.valueOf(150L));

        Rental rentalRequest = new Rental();
        rentalRequest.setCar(car);
        rentalRequest.setStartDate(LocalDate.now());
        rentalRequest.setEndDate(LocalDate.now().plusDays(3));

        // Mock car retrieval if ID is present (logic in rentCar)
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        // Mock overlapping rentals existing
        when(rentalRepository.findOverlappingRentals(eq(1L), any(), any()))
                .thenReturn(List.of(new Rental()));

        assertThrows(IllegalStateException.class, () -> rentalService.rentCar(rentalRequest));
    }

    @Test
    void shouldRentFirstAvailableCarByType() {
        Car car = new Car(CarType.SEDAN);
        car.setId(1L);
        car.setPricePerDay(BigDecimal.valueOf(100));

        RentByType request = new RentByType();
        request.setType(CarType.SEDAN);
        request.setStartDate(LocalDate.now());
        request.setEndDate(LocalDate.now().plusDays(2));
        request.setCustomerName("John");

        when(carRepository.findByType(CarType.SEDAN)).thenReturn(List.of(car));
        when(rentalRepository.findOverlappingRentals(any(), any(), any())).thenReturn(Collections.emptyList());
        when(rentalRepository.save(any(Rental.class))).thenAnswer(i -> i.getArguments()[0]);

        Rental rental = rentalService.rentCarByType(request);

        assertNotNull(rental);
        assertEquals(car, rental.getCar());
        assertEquals(BigDecimal.valueOf(200), rental.getTotalCost());

        verify(rentalRepository).save(any(Rental.class));
    }

    @Test
    void shouldThrowExceptionWhenNoCarTypeAvailable() {
        RentByType request = new RentByType();
        request.setType(CarType.SUV);
        request.setStartDate(LocalDate.now());
        request.setEndDate(LocalDate.now().plusDays(2));

        when(carRepository.findByType(CarType.SUV)).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class, () -> rentalService.rentCarByType(request));
    }

    @Test
    void shouldExhaustAvailableCars() {
        Car car = new Car(CarType.SUV);
        car.setId(10L);
        car.setPricePerDay(BigDecimal.valueOf(150));

        RentByType request1 = new RentByType();
        request1.setType(CarType.SUV);
        request1.setStartDate(LocalDate.now());
        request1.setEndDate(LocalDate.now().plusDays(2));
        request1.setCustomerName("User1");

        RentByType request2 = new RentByType();
        request2.setType(CarType.SUV);
        request2.setStartDate(LocalDate.now());
        request2.setEndDate(LocalDate.now().plusDays(2));
        request2.setCustomerName("User2");

        when(carRepository.findByType(CarType.SUV)).thenReturn(List.of(car));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(i -> i.getArguments()[0]);

        // First call: No overlap
        when(rentalRepository.findOverlappingRentals(eq(10L), any(), any()))
                .thenReturn(Collections.emptyList())
                .thenReturn(List.of(new Rental())); // Second call: Overlap exists

        // 1. Rent first SUV
        Rental rental1 = rentalService.rentCarByType(request1);
        assertNotNull(rental1);
        assertEquals(car, rental1.getCar());

        // 2. Try to rent again
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> rentalService.rentCarByType(request2));
        assertEquals("No available car of type SUV", ex.getMessage());
    }
}
