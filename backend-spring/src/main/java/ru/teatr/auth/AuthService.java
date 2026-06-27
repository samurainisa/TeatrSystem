package ru.teatr.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import ru.teatr.api.ApiException;
import ru.teatr.accounts.UserEntity;
import ru.teatr.accounts.UserService;
import ru.teatr.accounts.dto.ProfileDto;
import ru.teatr.auth.dto.LoginRequest;
import ru.teatr.auth.dto.RegisterRequest;
import ru.teatr.auth.dto.TokenResponse;
import ru.teatr.security.JwtService;

@Service
public class AuthService {
    private final AuthenticationManager authManager;
    private final UserService users;
    private final JwtService jwt;

    public AuthService(AuthenticationManager authManager, UserService users, JwtService jwt) {
        this.authManager = authManager;
        this.users = users;
        this.jwt = jwt;
    }

    public TokenResponse register(RegisterRequest req) {
        UserEntity user = users.registerSpectator(
            req.getUsername(),
            req.getPassword(),
            req.getPassword2(),
            req.getEmail(),
            req.getFirstName(),
            req.getLastName(),
            req.getPhone()
        );
        users.updateLastLogin(user);
        String access = jwt.generateAccessToken(user);
        String refresh = jwt.generateRefreshToken(user);
        return new TokenResponse(refresh, access, ProfileDto.from(user));
    }

    public TokenResponse login(LoginRequest req) {
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Неверный логин или пароль.");
        }
        UserEntity user = users.findByUsernameOrThrow(req.getUsername());
        users.updateLastLogin(user);
        String access = jwt.generateAccessToken(user);
        String refresh = jwt.generateRefreshToken(user);
        return new TokenResponse(refresh, access, ProfileDto.from(user));
    }

    public String refresh(String refreshToken) {
        try {
            if (!jwt.isRefreshToken(refreshToken)) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Некорректный refresh token.");
            }
            String username = jwt.extractUsername(refreshToken);
            UserEntity user = users.findByUsernameOrThrow(username);
            if (!user.isActive()) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Пользователь отключён.");
            }
            return jwt.generateAccessToken(user);
        } catch (JwtException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Некорректный refresh token.");
        }
    }
}

