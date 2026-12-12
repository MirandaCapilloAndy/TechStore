package pe.techstore.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.techstore.model.Enums.Role;
import pe.techstore.model.User;
import pe.techstore.repository.UserRepository;

/** Crea la cuenta de administrador la primera vez que arranca la API. */
@Component
public class AdminInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminInitializer(UserRepository users, PasswordEncoder encoder,
                            @Value("${techstore.admin.email}") String email,
                            @Value("${techstore.admin.password}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (users.existsByEmailIgnoreCase(email)) return;
        User admin = new User();
        admin.setName("Administrador");
        admin.setLastName("TechStore");
        admin.setEmail(email.toLowerCase());
        admin.setCompany("TechStore");
        admin.setPasswordHash(encoder.encode(password));
        admin.setRole(Role.ADMIN);
        users.save(admin);
    }
}
