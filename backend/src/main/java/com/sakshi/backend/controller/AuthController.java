package com.sakshi.backend.controller;

import com.sakshi.backend.model.AppUser;
import com.sakshi.backend.repository.AppUserRepository;
import com.sakshi.backend.security.JwtUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository userRepo;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private static final Set<String> VALID_ROLES = Set.of(
            "ADMIN", "HR_RECRUITMENT", "TRAINING_COORDINATOR",
            "ASSESSMENT_COORDINATOR", "OPERATIONS", "DEPLOYMENT_MANAGER", "VIEWER"
    );

    public AuthController(AppUserRepository userRepo, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.jwtUtil = jwtUtil;
    }

    @PostConstruct
    public void initDefaultUsers() {
        createIfMissing("Sakshi Ghule (Operations Admin)", "admin@workforce.ai", "admin123", "ADMIN");
        createIfMissing("HR & Recruitment Lead", "hr@workforce.ai", "hr123", "HR_RECRUITMENT");
        createIfMissing("Academy Training Lead", "training@workforce.ai", "train123", "TRAINING_COORDINATOR");
        createIfMissing("Executive Stakeholder", "viewer@workforce.ai", "viewer123", "VIEWER");
    }

    private void createIfMissing(String name, String email, String rawPass, String role) {
        if (userRepo.findByEmail(email).isEmpty()) {
            AppUser user = new AppUser();
            user.setFullName(name);
            user.setEmail(email);
            user.setPassword(encoder.encode(rawPass));
            user.setRole(role);
            userRepo.save(user);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AppUser req) {
        if (req.getFullName() == null || req.getFullName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Full name is required"));
        }
        if (req.getEmail() == null || !req.getEmail().contains("@")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Valid work email is required"));
        }
        if (req.getPassword() == null || req.getPassword().length() < 4) {
            return ResponseEntity.badRequest().body(Map.of("error", "Password must be at least 4 characters"));
        }
        if (userRepo.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email is already registered"));
        }

        String assignedRole = (req.getRole() != null && VALID_ROLES.contains(req.getRole()))
                ? req.getRole() : "OPERATIONS";

        req.setPassword(encoder.encode(req.getPassword()));
        req.setRole(assignedRole);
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
