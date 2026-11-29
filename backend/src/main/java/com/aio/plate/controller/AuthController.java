package com.aio.plate.controller;

import com.aio.plate.model.Role;
import com.aio.plate.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        AuthService.Login login = auth.login(request.cnic(), request.password());
        return new LoginResponse(
                login.token(),
                login.user().getName(),
                login.user().getCnic(),
                login.user().getRole());
    }

    public record LoginRequest(
            @NotBlank(message = "CNIC is required") String cnic,
            @NotBlank(message = "Password is required") String password) {}

    public record LoginResponse(String token, String name, String cnic, Role role) {}
}
