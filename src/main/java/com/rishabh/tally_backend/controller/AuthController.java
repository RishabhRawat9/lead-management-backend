package com.rishabh.tally_backend.controller;

import com.rishabh.tally_backend.service.AuthService;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.rishabh.tally_backend.dto.LoginRequest;
import com.rishabh.tally_backend.dto.SignupRequest;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            System.out.println("came here");
            return new ResponseEntity<>(authService.login(request), HttpStatusCode.valueOf(200));
        } catch (Exception e) {
            return new ResponseEntity<>(e, HttpStatusCode.valueOf(400));
        }
    }

    // when a customer signs up we need to assign a tcp partner to them that is
    // already registered with us
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest) {
        try {
            return ResponseEntity.ok(authService.signup(signupRequest));
        } catch (Exception e) {
            return new ResponseEntity<>(e,HttpStatusCode.valueOf(400));
        }
    }
}
