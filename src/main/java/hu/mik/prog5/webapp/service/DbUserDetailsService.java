package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DbUserDetailsService implements UserDetailsService {
    private final UserAccountRepository userAccountRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var ua = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User nem található: " + username));

        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + ua.getRole().name()));

        return org.springframework.security.core.userdetails.User
                .withUsername(ua.getUsername())
                .password(ua.getPasswordHash())
                .authorities(authorities)
                .disabled(Boolean.FALSE.equals(ua.getEnabled()))
                .build();
    }
}
