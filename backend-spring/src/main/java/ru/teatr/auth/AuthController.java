package ru.teatr.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.teatr.accounts.UserService;
import ru.teatr.accounts.dto.ProfileDto;
import ru.teatr.accounts.dto.ProfileUpdateRequest;
import ru.teatr.auth.dto.AccessResponse;
import ru.teatr.auth.dto.LoginRequest;
import ru.teatr.auth.dto.RefreshRequest;
import ru.teatr.auth.dto.RegisterRequest;
import ru.teatr.auth.dto.TokenResponse;
import ru.teatr.security.AuthUserDetails;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final UserService users;

    public AuthController(AuthService auth, UserService users) {
        this.auth = auth;
        this.users = users;
    }

    @PostMapping("/register/")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(req));
    }

    @PostMapping("/login/")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        return auth.login(req);
    }

    @PostMapping("/refresh/")
    public AccessResponse refresh(@Valid @RequestBody RefreshRequest req) {
        return new AccessResponse(auth.refresh(req.getRefresh()));
    }

    @GetMapping("/me/")
    public ProfileDto me(@AuthenticationPrincipal AuthUserDetails principal) {
        var user = users.findByIdOrThrow(principal.getId());
        return ProfileDto.from(user);
    }

    @PatchMapping("/me/")
    public ProfileDto updateMe(
        @AuthenticationPrincipal AuthUserDetails principal,
        @Valid @RequestBody ProfileUpdateRequest req
    ) {
        var user = users.updateProfile(principal.getId(), req);
        return ProfileDto.from(user);
    }
}

