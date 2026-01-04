package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.entity.UserAccount;
import hu.mik.prog5.webapp.repository.UserAccountRepository;
import hu.mik.prog5.webapp.security.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegService {
    private final UserAccountRepository repo;
    private final PasswordEncoder passwordEncoder;

    public void register(String username, String email, String rawPassword, UserRole role) {
        if (repo.existsByUsername(username)) {
            throw new IllegalArgumentException("A felhasználónév már foglalt.");
        }
        if (repo.existsByEmail(email)) {
            throw new IllegalArgumentException("Az e-mail már foglalt.");
        }

        var ua = UserAccount.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(role)
                .enabled(true)
                .build();

        repo.save(ua);
    }
}
