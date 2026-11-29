package com.aio.plate.controller;

import com.aio.plate.model.Role;
import com.aio.plate.service.AuthService;
import com.aio.plate.service.NewAccount;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse signUp(@Valid @RequestBody NewAccount account) {
        return LoginResponse.from(auth.signUp(account));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return LoginResponse.from(auth.login(request.cnic(), request.password()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String header) {
        auth.logout(CurrentUserResolver.tokenFrom(header));
    }

    public record LoginRequest(
            @NotBlank(message = "CNIC is required") String cnic,
            @NotBlank(message = "Password is required") String password) {}

    public record LoginResponse(String token, String name, String cnic, Role role) {

        static LoginResponse from(AuthService.Login login) {
            return new LoginResponse(
                    login.token(),
                    login.user().getName(),
                    login.user().getCnic(),
                    login.user().getRole());
        }
    }
}
