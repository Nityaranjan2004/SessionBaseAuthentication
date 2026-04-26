package com.sessionBaseAuth.SessionBaseAuthentication.controller;

import com.sessionBaseAuth.SessionBaseAuthentication.dto.LoginRequest;
import com.sessionBaseAuth.SessionBaseAuthentication.dto.SessionUserResponse;
import com.sessionBaseAuth.SessionBaseAuthentication.dto.UserRequest;
import com.sessionBaseAuth.SessionBaseAuthentication.dto.UserResponse;
import com.sessionBaseAuth.SessionBaseAuthentication.entity.Role;
import com.sessionBaseAuth.SessionBaseAuthentication.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody UserRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public SessionUserResponse login(@RequestBody LoginRequest request, HttpSession session) {
        return authService.login(request, session);
    }

    @GetMapping("/me")
    public SessionUserResponse me(Authentication auth, HttpSession session) {

        String roleStr = auth.getAuthorities()
                .iterator()
                .next()
                .getAuthority(); // ROLE_ADMIN

        Role role = Role.valueOf(roleStr.replace("ROLE_", "")); // ADMIN

        return new SessionUserResponse(
                auth.getName(),
                role,
                session.getId()
        );
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello USER";
    }

    @GetMapping("/hi")
    public String hi() {
        return "Hi ADMIN";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        authService.logout(session);
        return "Logged out successfully";
    }


}
