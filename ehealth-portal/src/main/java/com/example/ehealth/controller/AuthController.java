package com.example.ehealth.controller;

import com.example.ehealth.model.AuthResponse;
import com.example.ehealth.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * POST /api/auth/register
 * Body: { "name":"...", "email":"...", "password":"...", "phone":"...",
 *         "age":25, "gender":"Male", "address":"..." }
 *
 * POST /api/auth/login
 * Body: { "email":"...", "password":"...", "role":"PATIENT" }
 *
 * Both return an AuthResponse JSON: { userId, name, email, role, profileId }
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        String email = (String) body.get("email");
        String password = (String) body.get("password");
        String phone = (String) body.get("phone");
        int age = body.get("age") == null ? 0 : Integer.parseInt(body.get("age").toString());
        String gender = (String) body.get("gender");
        String address = (String) body.get("address");

        return authService.registerPatient(name, email, password, phone, age, gender, address);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody Map<String, String> body) {
        return authService.login(body.get("email"), body.get("password"), body.get("role"));
    }
}
