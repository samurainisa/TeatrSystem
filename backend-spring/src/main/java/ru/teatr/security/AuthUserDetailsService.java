package ru.teatr.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import ru.teatr.accounts.UserRepository;

@Service
public class AuthUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public AuthUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = users.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new AuthUserDetails(user.getId(), user.getUsername(), user.getPasswordHash(), user.getRole(), user.isActive());
    }
}

