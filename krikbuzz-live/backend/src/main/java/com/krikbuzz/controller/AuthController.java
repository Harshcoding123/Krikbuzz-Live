package com.krikbuzz.controller;

import com.krikbuzz.dto.Dtos.*;
import com.krikbuzz.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    @PostMapping("/signup") public AuthResponse signup(@RequestBody AuthRequest request){return auth.signup(request);}
    @PostMapping("/login") public AuthResponse login(@RequestBody LoginRequest request){return auth.login(request);}
}
