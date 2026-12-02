package kz.automarket.controller;

import kz.automarket.dto.InteractionRequest;
import kz.automarket.model.Interaction;
import kz.automarket.service.InteractionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/interactions")
@SecurityRequirement(name = "bearerAuth")
public class InteractionController {
    private final InteractionService service;
    public InteractionController(InteractionService service){this.service=service;}
    @PostMapping public Interaction record(@AuthenticationPrincipal String email,@Valid @RequestBody InteractionRequest r){return service.record(email,r);}
    @GetMapping("/history") public List<Interaction> history(@AuthenticationPrincipal String email){return service.history(email);}
    @DeleteMapping("/favorites/{carId}") public Map<String,String> remove(@AuthenticationPrincipal String email,@PathVariable String carId){
        service.removeFavorite(email,carId);return Map.of("message","Favorite removed");
    }
}
