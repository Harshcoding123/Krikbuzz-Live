package com.krikbuzz.service;

import com.krikbuzz.dto.Dtos.*;
import com.krikbuzz.entity.User;
import com.krikbuzz.exception.ApiException;
import com.krikbuzz.repository.UserRepository;
import com.krikbuzz.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwt;
    private final String adminEmail;
    private final String adminPassword;
    public AuthService(UserRepository users,PasswordEncoder passwordEncoder,JwtService jwt,
                       @Value("${app.admin.email}")String adminEmail,@Value("${app.admin.password}")String adminPassword){
        this.users=users;this.passwordEncoder=passwordEncoder;this.jwt=jwt;
        this.adminEmail=adminEmail;this.adminPassword=adminPassword;
    }
    @Transactional
    public AuthResponse signup(AuthRequest request){
        if(request.email()==null||request.password()==null||request.name()==null)
            throw new ApiException(400,"Name, email and password are required");
        if(users.existsByEmail(request.email().toLowerCase().trim()))
            throw new ApiException(409,"Email is already registered");
        if(request.password().length()<8) throw new ApiException(400,"Password must be at least 8 characters");
        User u=new User();u.setName(request.name().trim());u.setEmail(request.email().toLowerCase().trim());
        u.setPassword(passwordEncoder.encode(request.password()));u.setRole("FAN");
        u=users.save(u);return response(u);
    }
    public AuthResponse login(LoginRequest request){
        if(request.email()==null||request.password()==null) throw new ApiException(400,"Email and password are required");
        User u=users.findByEmail(request.email().toLowerCase().trim()).orElseThrow(()->new ApiException(401,"Invalid credentials"));
        if(!passwordEncoder.matches(request.password(),u.getPassword())) throw new ApiException(401,"Invalid credentials");
        return response(u);
    }
    private AuthResponse response(User u){return new AuthResponse(jwt.generateToken(u.getEmail(),u.getRole()),new UserDto(u.getId(),u.getName(),u.getEmail(),u.getRole()));}
    @EventListener(ApplicationReadyEvent.class)
    public void createDemoAdmin(){
        if(!users.existsByEmail(adminEmail.toLowerCase().trim())){
            User u=new User();u.setName("Demo Admin");u.setEmail(adminEmail.toLowerCase().trim());
            u.setPassword(passwordEncoder.encode(adminPassword));u.setRole("ADMIN");users.save(u);
        }
    }
}
