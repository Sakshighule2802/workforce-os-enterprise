package com.sakshi.backend.controller;

import com.sakshi.backend.model.AppUser;
import com.sakshi.backend.repository.AppUserRepository;
import com.sakshi.backend.security.JwtUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository userRepo;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(AppUserRepository userRepo, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.jwtUtil = jwtUtil;
    }

    @PostConstruct
    public void initDefaultUsers() {
        if (userRepo.findByEmail("admin@workforce.ai").isEmpty()) {
            AppUser admin = new AppUser();
            admin.setFullName("Sakshi Ghule (PMO Admin)");
            admin.setEmail("admin@workforce.ai");
            admin.setPassword(encoder.encode("admin123"));
            admin.setRole("PMO_ADMIN");
            userRepo.save(admin);
        }
        if (userRepo.findByEmail("viewer@workforce.ai").isEmpty()) {
            AppUser viewer = new AppUser();
            viewer.setFullName("Client Stakeholder (Read-Only)");
            viewer.setEmail("viewer@workforce.ai");
            viewer.setPassword(encoder.encode("viewer123"));
            viewer.setRole("VIEWER");
            userRepo.save(viewer);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AppUser req) {
        if (userRepo.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
        }
        req.setPassword(encoder.encode(req.getPassword()));
        if (req.getRole() == null || req.getRole().isEmpty()) {
            req.setRole("HIRING_MANAGER");
        }
        AppUser saved = userRepo.save(req);
        String token = jwtUtil.generateToken(saved.getEmail(), saved.getRole());
        return ResponseEntity.ok(Map.of("token", token, "role", saved.getRole(), "name", saved.getFullName()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> creds) {
        return userRepo.findByEmail(creds.get("email"))
                .filter(u -> encoder.matches(creds.get("password"), u.getPassword()))
                .map(u -> {
                    String token = jwtUtil.generateToken(u.getEmail(), u.getRole());
                    return ResponseEntity.ok(Map.of("token", token, "role", u.getRole(), "name", u.getFullName()));
                })
                .orElse(ResponseEntity.status(401).body(Map.of("error", "Invalid email or password")));
    }
}
