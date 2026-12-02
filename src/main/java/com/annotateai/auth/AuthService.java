package com.annotateai.auth;

import com.annotateai.user.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public User register(RegisterRequest req) {
        if (users.existsByUsername(req.username())) {
            throw new UsernameTakenException(req.username());
        }
        return users.save(new User(req.username(), encoder.encode(req.password())));
    }
}