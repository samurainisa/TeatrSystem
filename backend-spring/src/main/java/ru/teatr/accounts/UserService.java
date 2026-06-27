package ru.teatr.accounts;

import java.time.Instant;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ru.teatr.api.ApiException;
import ru.teatr.api.Ordering;
import ru.teatr.accounts.dto.AdminUserUpdateRequest;
import ru.teatr.accounts.dto.ProfileUpdateRequest;

@Service
public class UserService {
    private static final int PAGE_SIZE = 20;

    private static final Map<String, String> USER_ORDERING = Map.of(
        "id", "id",
        "username", "username",
        "role", "role",
        "date_joined", "dateJoined"
    );

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public UserEntity registerSpectator(
        String username,
        String password,
        String password2,
        String email,
        String firstName,
        String lastName,
        String phone
    ) {
        if (password == null || password2 == null || !password.equals(password2)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Пароли не совпадают.");
        }
        if (users.findByUsername(username).isPresent()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Пользователь с таким логином уже существует.");
        }

        UserEntity u = new UserEntity();
        u.setUsername(username);
        u.setPasswordHash(encoder.encode(password));
        u.setEmail(email);
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setPhone(phone);
        u.setRole(UserRole.SPECTATOR);
        u.setActive(true);
        u.setDateJoined(Instant.now());
        return users.save(u);
    }

    public UserEntity findByUsernameOrThrow(String username) {
        return users.findByUsername(username).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Неверные учётные данные."));
    }

    public UserEntity findByIdOrThrow(long id) {
        return users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь не найден."));
    }

    public void updateLastLogin(UserEntity user) {
        user.setLastLogin(Instant.now());
        users.save(user);
    }

    public UserEntity updateProfile(long userId, ProfileUpdateRequest req) {
        UserEntity u = findByIdOrThrow(userId);
        u.setFirstName(req.getFirstName());
        u.setLastName(req.getLastName());
        u.setEmail(req.getEmail());
        u.setPhone(req.getPhone());
        return users.save(u);
    }

    public Page<UserEntity> listUsers(String search, String ordering, int page) {
        int safePage = Math.max(page, 1);
        Sort sort = Ordering.parse(ordering, USER_ORDERING);
        Pageable pageable = PageRequest.of(safePage - 1, PAGE_SIZE, sort);

        UserRole role = null;
        if (search != null && !search.isBlank()) {
            try {
                role = UserRole.fromCode(search);
            } catch (IllegalArgumentException ignored) {
                role = null;
            }
        }

        return users.search(search, role, pageable);
    }

    public UserEntity adminUpdateUser(long id, AdminUserUpdateRequest req) {
        UserEntity u = findByIdOrThrow(id);
        u.setEmail(req.getEmail());
        u.setFirstName(req.getFirstName());
        u.setLastName(req.getLastName());
        u.setPhone(req.getPhone());
        u.setActive(req.isIsActive());
        u.setRole(UserRole.fromCode(req.getRole()));
        return users.save(u);
    }
}

