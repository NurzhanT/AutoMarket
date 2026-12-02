package kz.automarket.controller;

import kz.automarket.dto.*;
import kz.automarket.model.User;
import kz.automarket.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth=auth;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest r) {
        return auth.register(r);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        return auth.login(r);
    }

    @GetMapping("/me")
    @SecurityRequirement(name="bearerAuth")
    public Map<String,Object> me(
            @org.springframework.security.core.annotation.AuthenticationPrincipal String email
    ) {
        User u=auth.profile(email);
        return Map.of(
                "id",u.getId(),
                "name",u.getName(),
                "email",u.getEmail(),
                "preferredBrands",u.getPreferredBrands()
        );
    }
}
