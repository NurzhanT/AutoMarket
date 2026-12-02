package kz.automarket.service;

import kz.automarket.dto.InteractionRequest;
import kz.automarket.model.*;
import kz.automarket.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class InteractionService {
    private final InteractionRepository interactions; private final CarRepository cars; private final UserRepository users;
    public InteractionService(InteractionRepository i,CarRepository c,UserRepository u){interactions=i;cars=c;users=u;}
    @CacheEvict(cacheNames="recommendations", key="#email")
    public Interaction record(String email,InteractionRequest r){
        User u=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        if(!cars.existsById(r.carId()))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Car not found");
        if(r.type()==InteractionType.FAVORITE && interactions.findFirstByUserIdAndCarIdAndType(u.getId(),r.carId(),r.type()).isPresent())
            return interactions.findFirstByUserIdAndCarIdAndType(u.getId(),r.carId(),r.type()).get();
        return interactions.save(new Interaction(u.getId(),r.carId(),r.type()));
    }
    public List<Interaction> history(String email){
        User u=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        return interactions.findByUserIdOrderByCreatedAtDesc(u.getId());
    }
    @CacheEvict(cacheNames="recommendations", key="#email")
    public void removeFavorite(String email,String carId){
        User u=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        interactions.deleteByUserIdAndCarIdAndType(u.getId(),carId,InteractionType.FAVORITE);
    }
}
