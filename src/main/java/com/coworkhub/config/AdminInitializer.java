
package com.coworkhub.config;

import com.coworkhub.persistence.entity.Role;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner createAdmin(
            UserAccountRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:admin01}") String username,
            @Value("${app.admin.password:AdminCoWorkHub2026!}") String password) {

        return args -> {
            if (!repository.existsByUsername(username)) {
                UserAccount admin = new UserAccount();
                admin.setUsername(username);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole(Role.ADMIN);

                repository.save(admin);

                System.out.println("Usuario administrador creado correctamente.");
            }
        };
    }
}

