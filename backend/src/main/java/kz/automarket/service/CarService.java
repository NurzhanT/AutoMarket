package kz.automarket.service;

import kz.automarket.dto.CarRequest;
import kz.automarket.model.*;
import kz.automarket.repository.CarRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.regex.Pattern;
import org.springframework.data.domain.Sort;

@Service
public class CarService {
    private final CarRepository cars; private final MongoTemplate mongo;
    public CarService(CarRepository cars,MongoTemplate mongo){this.cars=cars;this.mongo=mongo;}
    public List<Car> search(String q,String brand,CarCondition condition,Double minPrice,Double maxPrice,Integer minYear,Integer maxYear) {
        List<Criteria> c=new ArrayList<>();
        if(q!=null&&!q.isBlank()) c.add(new Criteria().orOperator(
          Criteria.where("brand").regex(Pattern.quote(q),"i"),Criteria.where("model").regex(Pattern.quote(q),"i"),
          Criteria.where("description").regex(Pattern.quote(q),"i")));
        if(brand!=null&&!brand.isBlank()) c.add(Criteria.where("brand").regex("^"+Pattern.quote(brand)+"$","i"));
        if(condition!=null)c.add(Criteria.where("condition").is(condition));
        if(minPrice!=null||maxPrice!=null){Criteria x=Criteria.where("price");if(minPrice!=null)x.gte(minPrice);if(maxPrice!=null)x.lte(maxPrice);c.add(x);}
        if(minYear!=null||maxYear!=null){Criteria x=Criteria.where("year");if(minYear!=null)x.gte(minYear);if(maxYear!=null)x.lte(maxYear);c.add(x);}
        Query query=new Query(); if(!c.isEmpty())query.addCriteria(new Criteria().andOperator(c.toArray(Criteria[]::new)));
        query.with(Sort.by(Sort.Direction.DESC,"createdAt"));
        return mongo.find(query,Car.class);
    }
    public Car create(CarRequest r){
        Car c=new Car(); apply(c,r); return cars.save(c);
    }
    public Car update(String id,CarRequest r){Car c=get(id);apply(c,r);return cars.save(c);}
    public Car get(String id){return cars.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Car not found"));}
    public void delete(String id){if(!cars.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Car not found");cars.deleteById(id);}
    private void apply(Car c,CarRequest r){
        c.setBrand(r.brand());c.setModel(r.model());c.setYear(r.year());c.setMileage(r.mileage());
        c.setFuelType(r.fuelType());c.setTransmission(r.transmission());c.setBodyType(r.bodyType());
        c.setCondition(r.condition());c.setPrice(r.price());c.setCurrency(r.currency()==null?"KZT":r.currency());
        c.setDescription(r.description());c.setLocation(r.location());c.setImageUrls(r.imageUrls());
    }
}
