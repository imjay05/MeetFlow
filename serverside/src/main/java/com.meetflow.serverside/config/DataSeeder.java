package com.meetflow.serverside.config;

import com.meetflow.serverside.user.entity.Role;
import com.meetflow.serverside.user.entity.User;
import com.meetflow.serverside.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class DataSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email, password;

    public DataSeeder(UserRepository users,
                      PasswordEncoder encoder,
                      @Value("${app.admin.email}") String email,
                      @Value("${app.admin.password}") String password) {

        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (password == null || password.isBlank()) {
            log.warn("ADMIN_PASSWORD not set, no admin seeded");
            return;
        }

        String e = email.trim().toLowerCase(Locale.ROOT);

        if (users.existsByEmail(e)) {
            return;
        }

        User a = new User();
        a.setFullName("Platform Admin");
        a.setEmail(e);
        a.setPasswordHash(encoder.encode(password));
        a.setRole(Role.ADMIN);
        a.setActive(true);
        a.setTimezone("UTC");
        users.save(a);
        log.info("Seeded admin account {}", e);
    }
}
