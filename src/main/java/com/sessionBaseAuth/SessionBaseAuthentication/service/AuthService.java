package com.sessionBaseAuth.SessionBaseAuthentication.service;

import com.sessionBaseAuth.SessionBaseAuthentication.dto.LoginRequest;
import com.sessionBaseAuth.SessionBaseAuthentication.dto.SessionUserResponse;
import com.sessionBaseAuth.SessionBaseAuthentication.dto.UserRequest;
import com.sessionBaseAuth.SessionBaseAuthentication.dto.UserResponse;
import com.sessionBaseAuth.SessionBaseAuthentication.entity.User;
import com.sessionBaseAuth.SessionBaseAuthentication.repo.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public static final String SESSION_USERNAME = "username";
    public static final String SESSION_ROLE = "role";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(UserRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        User savedUser = userRepository.save(user);
        return new UserResponse(savedUser.getId(), savedUser.getUsername(), savedUser.getRole());
    }

    public SessionUserResponse login(LoginRequest request, HttpSession session) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        session.setAttribute(SESSION_USERNAME, user.getUsername());
        session.setAttribute(SESSION_ROLE, user.getRole());

        return new SessionUserResponse(user.getUsername(), user.getRole(), session.getId());
    }

    public SessionUserResponse getCurrentSessionUser(HttpSession session) {
        Object username = session.getAttribute(SESSION_USERNAME);
        Object role = session.getAttribute(SESSION_ROLE);

        if (username == null || role == null) {
            throw new IllegalStateException("No active session");
        }

        return new SessionUserResponse(username.toString(),
                (com.sessionBaseAuth.SessionBaseAuthentication.entity.Role) role,
                session.getId());
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }
}
