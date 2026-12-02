package kz.automarket.repository;
import kz.automarket.model.Car;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface CarRepository extends MongoRepository<Car,String> {}
