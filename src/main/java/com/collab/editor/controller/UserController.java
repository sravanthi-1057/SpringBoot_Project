package com.collab.editor.controller;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.collab.editor.entity.User;
import com.collab.editor.service.UserService;
import com.collab.editor.service.JwtService;
import com.collab.editor.dto.RegisterRequest;
import com.collab.editor.dto.UserResponse;
import com.collab.editor.dto.LoginRequest;
import com.collab.editor.dto.LoginResponse;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(UserService userService,
                          JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(
            @RequestBody RegisterRequest request) {

        User savedUser = userService.registerUser(request);

        UserResponse response = new UserResponse(
            savedUser.getId(),
            savedUser.getName(),
            savedUser.getEmail(),
            savedUser.getCreatedAt()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(
            @RequestBody LoginRequest request) {

        User user = userService.authenticateUser(
            request.getEmail(),
            request.getPassword()
        );

        String token = jwtService.generateToken(user.getEmail());

        LoginResponse response = new LoginResponse(
            token,
            "Login successful"
        );

        return ResponseEntity.ok(response);
    }
    @GetMapping("/test-auth")
    public ResponseEntity<String> testAuth(Authentication authentication) {

        return ResponseEntity.ok(
            "JWT authentication successful! Logged in as: "
            + authentication.getName()
        );
    }
}
