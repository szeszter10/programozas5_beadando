package hu.mik.prog5.webapp.config;

import hu.mik.prog5.webapp.entity.*;
import hu.mik.prog5.webapp.repository.*;
import hu.mik.prog5.webapp.security.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserAccountRepository userRepo;
    private final OwnerRepository ownerRepository;
    private final SitterRepository sitterRepository;
    private final AvailabilityRepository availabilityRepository;

    private final PasswordEncoder passwordEncoder;

    @Bean
    public ApplicationRunner initUsers() {
        return args -> {

            //userek

            createUserIfMissing("admin",  "admin@dogsitter.hu",   "password", UserRole.ADMIN);
            createUserIfMissing("owner1", "owner1@dogsitter.hu",  "password", UserRole.OWNER);
            createUserIfMissing("sitter1","sitter1@dogsitter.hu", "password", UserRole.SITTER);
            createUserIfMissing("sitter2","sitter2@dogsitter.hu", "password", UserRole.SITTER);

            //gazdi
            createOwnerIfMissing("owner1");

            //sitter
            createSitterIfMissing("sitter1", "Sitter Anna",  "Budapest", 1500);
            createSitterIfMissing("sitter2", "Sitter Péter", "Szeged",   1200);

            //szabad időpontok
            createAvailabilityIfMissing("sitter1",
                    DayOfWeek.MONDAY, LocalTime.of(8,0), LocalTime.of(12,0));

            createAvailabilityIfMissing("sitter1",
                    DayOfWeek.WEDNESDAY, LocalTime.of(14,0), LocalTime.of(18,0));

            createAvailabilityIfMissing("sitter2",
                    DayOfWeek.TUESDAY, LocalTime.of(9,0), LocalTime.of(15,0));
        };
    }

    //felhasználók
    private void createUserIfMissing(String username,
                                     String email,
                                     String rawPassword,
                                     UserRole role) {

        if (userRepo.existsByUsername(username)) return;

        userRepo.save(UserAccount.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(role)
                .enabled(true)
                .build());
    }

    //gazdik
    private void createOwnerIfMissing(String username) {

        if (ownerRepository.findByUserUsername(username).isPresent()) return;

        UserAccount user = userRepo.findByUsername(username).orElseThrow();

        ownerRepository.save(Owner.builder()
                .user(user)
                .fullName("Gazdi Béla")
                .city("Budapest")
                .address("Fő utca 1")
                .phone("+361111111")
                .email(user.getEmail())
                .build());
    }

    //szitterek
    private void createSitterIfMissing(String username,
                                       String fullName,
                                       String city,
                                       int pricePerHalfHour) {

        if (sitterRepository.findByUserUsername(username).isPresent()) return;

        UserAccount user = userRepo.findByUsername(username).orElseThrow();

        sitterRepository.save(Sitter.builder()
                .user(user)
                .fullName(fullName)
                .city(city)
                .address("Teszt utca 1")
                .phone("+362000000")
                .email(user.getEmail())
                .bio("Tapasztalt dogsitter")
                .pricePerHalfHour(pricePerHalfHour)
                .approved(true)
                .build());
    }

    //elérhető időpontok
    private void createAvailabilityIfMissing(String username,
                                             DayOfWeek day,
                                             LocalTime from,
                                             LocalTime to) {

        Sitter sitter = sitterRepository.findByUserUsername(username).orElseThrow();

        boolean exists = availabilityRepository.findBySitter(sitter).stream()
                .anyMatch(a ->
                        a.getDayOfWeek() == day
                                && a.getFromTime().equals(from)
                                && a.getToTime().equals(to)
                );

        if (exists) return;

        availabilityRepository.save(Availability.builder()
                .sitter(sitter)
                .dayOfWeek(day)
                .fromTime(from)
                .toTime(to)
                .build());
    }
}
