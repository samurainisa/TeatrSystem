package ru.teatr.accounts;

import java.time.Instant;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import ru.teatr.config.AppProperties;

@Component
public class InitAdminRunner implements CommandLineRunner {
    private final AppProperties properties;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public InitAdminRunner(AppProperties properties, UserRepository users, PasswordEncoder encoder) {
        this.properties = properties;
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!properties.getInit().isAdminEnabled()) {
            return;
        }

        boolean hasAdmin = users.existsByRole(UserRole.ADMIN);
        if (hasAdmin) {
            return;
        }

        String username = properties.getInit().getAdminUsername();
        String password = properties.getInit().getAdminPassword();

        UserEntity u = users.findByUsername(username).orElseGet(UserEntity::new);
        u.setUsername(username);
        u.setPasswordHash(encoder.encode(password));
        u.setRole(UserRole.ADMIN);
        u.setActive(true);
        if (u.getDateJoined() == null) {
            u.setDateJoined(Instant.now());
        }
        users.save(u);
    }
}

