package kz.automarket.config;

import kz.automarket.model.*;
import kz.automarket.repository.CarRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class DataSeeder {
    @Bean CommandLineRunner seedCars(CarRepository cars) {
        return args -> {
            if(cars.count()>0)return;
            cars.saveAll(List.of(
              car("Toyota","Camry",2022,28000,CarCondition.USED,14500000,"Sedan","Petrol","Automatic","Astana","Well-maintained sedan. One owner."),
              car("Hyundai","Tucson",2024,0,CarCondition.NEW,18500000,"SUV","Petrol","Automatic","Almaty","New vehicle with manufacturer warranty."),
              car("BMW","5 Series",2021,42000,CarCondition.USED,24500000,"Sedan","Petrol","Automatic","Astana","Premium sedan in excellent condition."),
              car("Kia","Sportage",2023,18000,CarCondition.USED,16200000,"SUV","Petrol","Automatic","Shymkent","Popular family SUV."),
              car("Mercedes-Benz","C-Class",2020,55000,CarCondition.USED,21900000,"Sedan","Petrol","Automatic","Almaty","Comfortable premium vehicle."),
              car("Toyota","RAV4",2025,0,CarCondition.NEW,21000000,"SUV","Hybrid","Automatic","Astana","New hybrid SUV.")
            ));
        };
    }
    private Car car(String brand,String model,int year,int mileage,CarCondition condition,double price,
                    String body,String fuel,String transmission,String city,String description){
        Car c=new Car();c.setBrand(brand);c.setModel(model);c.setYear(year);c.setMileage(mileage);
        c.setCondition(condition);c.setPrice(price);c.setCurrency("KZT");c.setBodyType(body);
        c.setFuelType(fuel);c.setTransmission(transmission);c.setLocation(city);c.setDescription(description);
        c.setImageUrls(List.of());return c;
    }
}
