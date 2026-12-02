package kz.automarket.controller;

import kz.automarket.dto.RecommendationItem;
import kz.automarket.service.RecommendationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/recommendations")
@SecurityRequirement(name = "bearerAuth")
public class RecommendationController {
    private final RecommendationService service;
    public RecommendationController(RecommendationService service){this.service=service;}
    @GetMapping public List<RecommendationItem> recommend(@AuthenticationPrincipal String email){return service.recommend(email);}
}
