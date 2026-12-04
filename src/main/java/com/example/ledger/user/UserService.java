package com.example.ledger.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public User requireByEmail(String email) {
        return users.findByEmail(email).orElseThrow();
    }

    public User register(RegistrationForm form) {
        String email = form.getEmail().trim().toLowerCase();
        if (users.findByEmail(email).isPresent()) {
            throw new DuplicateEmailException(email);
        }
        return users.save(new User(email, passwordEncoder.encode(form.getPassword()), form.getDisplayName().trim()));
    }
}
