package kz.automarket.service;

import kz.automarket.dto.*;
import kz.automarket.model.User;
import kz.automarket.repository.UserRepository;
import kz.automarket.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthService(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
    public AuthResponse register(RegisterRequest r) {
        if(users.existsByEmail(r.email().toLowerCase())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
        User u=new User(r.name(),r.email().toLowerCase(),encoder.encode(r.password()));
        users.save(u); return response(u);
    }
    public AuthResponse login(LoginRequest r) {
        User u=users.findByEmail(r.email().toLowerCase()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
        if(!encoder.matches(r.password(),u.getPassword())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
        return response(u);
    }
    public User profile(String email) {
        return users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
    }
    private AuthResponse response(User u){return new AuthResponse(jwt.generate(u.getEmail()),"Bearer",u.getId(),u.getName(),u.getEmail());}
}
