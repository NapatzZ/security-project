package ku.restaurant.config;

import ku.restaurant.entity.User;
import ku.restaurant.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Seeds demo users when app.seed-users=true (test/review convenience).
 * jenny = ROLE_USER, boss = ROLE_ADMIN. Passwords are only for local demo.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    @Value("${app.seed-users:false}")
    private boolean seedUsers;

    public DataSeeder(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedUsers) {
            return;
        }
        seed("jenny", "password1", "Jenny", "ROLE_USER");
        seed("boss", "password1", "Boss", "ROLE_ADMIN");
    }

    private void seed(String username, String rawPassword, String name, String role) {
        if (userRepository.existsByUsername(username)) {
            User existing = userRepository.findByUsername(username);
            if (!role.equals(existing.getRole())) {
                existing.setRole(role);
                userRepository.save(existing);
                logger.info("Updated seed user {} role to {}", username, role);
            }
            return;
        }
        User u = new User();
        u.setUsername(username);
        u.setPassword(encoder.encode(rawPassword));
        u.setName(name);
        u.setRole(role);
        u.setProvider("LOCAL");
        u.setCreatedAt(Instant.now());
        userRepository.save(u);
        logger.info("Seeded user {} with {}", username, role);
    }
}
