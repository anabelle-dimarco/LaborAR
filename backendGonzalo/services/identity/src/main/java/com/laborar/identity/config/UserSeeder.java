package com.laborar.identity.config;

import com.laborar.identity.model.User;
import com.laborar.identity.model.enums.Role;
import com.laborar.identity.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Crea los usuarios iniciales (uno por rol) mapeados a los empleados de MS-1, si no existen.
 * Solo dev: en producción los usuarios se dan de alta por endpoint. Capa: config (transversal).
 */
@Component
public class UserSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(UserSeeder.class);

    // Empleados reales de MS-1 (base laborar_employees).
    private static final UUID EMP_ANA = UUID.fromString("22002901-6d0d-4a51-b862-053e197bdfcf");
    private static final UUID EMP_GONZALO = UUID.fromString("655db210-260c-4574-8dda-2f3ac659d760");
    private static final UUID EMP_LUCIA = UUID.fromString("7ad2c67f-4892-4f6d-931e-8127485f4502");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String defaultPassword;

    public UserSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${laborar.seed.enabled:true}") boolean enabled,
                      @Value("${laborar.seed.default-password:laborar123}") String defaultPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.defaultPassword = defaultPassword;
    }

    @Override
    public void run(String... args) {
        if (!enabled) {
            return;
        }
        seed("ana.perez@laborar.com", Role.ASESOR, EMP_ANA);
        seed("gonzalo.maurino@laborar.com", Role.SUPERVISOR, EMP_GONZALO);
        seed("lucia.gomez@laborar.com", Role.RRHH, EMP_LUCIA);
        seed("direccion@laborar.com", Role.DIRECCION, null);
    }

    private void seed(String email, Role role, UUID employeeId) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(defaultPassword));
        user.setRole(role);
        user.setEmployeeId(employeeId);
        user.setActivo(true);
        userRepository.save(user);
        log.info("Usuario seed creado: {} ({})", email, role);
    }
}
