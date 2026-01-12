package com.example.carrental;

import com.example.carrental.model.Car;
import com.example.carrental.model.CarType;
import com.example.carrental.repository.CarRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataLoader implements CommandLineRunner {

    private final CarRepository carRepository;

    public DataLoader(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (carRepository.count() == 0) {
            // Restore original sample data but add Types
            Car car1 = new Car("Toyota", "Corolla", "WA 12345", BigDecimal.valueOf(150.0), true);
            car1.setType(CarType.SEDAN);
            carRepository.save(car1);

            Car car2 = new Car("Ford", "Focus", "WB 54321", BigDecimal.valueOf(160.0), true);
            car2.setType(CarType.SEDAN);
            carRepository.save(car2);

            Car car3 = new Car("BMW", "3 Series", "WC 98765", BigDecimal.valueOf(300.0), true);
            car3.setType(CarType.SUV); // Assigning arbitrary types to fit requirements
            carRepository.save(car3);

            // Add some Vans to satisfy requirement coverage
            Car car4 = new Car("VW", "Transporter", "WD 11223", BigDecimal.valueOf(200.0), false);
            car4.setType(CarType.VAN);
            carRepository.save(car4);
        }
    }
}
