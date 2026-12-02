package kz.automarket.controller;

import kz.automarket.dto.CarRequest;
import kz.automarket.model.*;
import kz.automarket.service.CarService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController @RequestMapping("/api/cars")
public class CarController {
    private final CarService service;
    public CarController(CarService service){this.service=service;}
    @GetMapping public List<Car> search(@RequestParam(required=false) String q,@RequestParam(required=false) String brand,
       @RequestParam(required=false) CarCondition condition,@RequestParam(required=false) Double minPrice,
       @RequestParam(required=false) Double maxPrice,@RequestParam(required=false) Integer minYear,
       @RequestParam(required=false) Integer maxYear){return service.search(q,brand,condition,minPrice,maxPrice,minYear,maxYear);}
    @GetMapping("/{id}") public Car get(@PathVariable String id){return service.get(id);}
    @PostMapping @SecurityRequirement(name="bearerAuth") public Car create(@Valid @RequestBody CarRequest r){return service.create(r);}
    @PutMapping("/{id}") @SecurityRequirement(name="bearerAuth") public Car update(@PathVariable String id,@Valid @RequestBody CarRequest r){return service.update(id,r);}
    @DeleteMapping("/{id}") @SecurityRequirement(name="bearerAuth") public void delete(@PathVariable String id){service.delete(id);}
}
