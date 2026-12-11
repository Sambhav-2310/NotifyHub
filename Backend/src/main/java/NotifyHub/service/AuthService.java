package NotifyHub.service;

import NotifyHub.dto.request.LoginRequest;
import NotifyHub.dto.response.AuthResponse;
import NotifyHub.dto.response.UserResponse;
import NotifyHub.security.JwtService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException(
                    "Invalid email or password");
        }

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                request.getPassword()
                        )
                );

        UserResponse user = userService.getUserByEmail(
                authentication.getName());

        String token = jwtService.generateToken(
                authentication.getName());

        return AuthResponse.builder()
                .message("Login successful")
                .token(token)
                .tokenType("Bearer")
                .user(user)
                .build();
    }
}