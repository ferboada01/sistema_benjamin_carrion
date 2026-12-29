package ec.edu.benjamincarrion.identity.infrastructure.security;

import ec.edu.benjamincarrion.identity.infrastructure.persistence.RoleJpaRepository;
import ec.edu.benjamincarrion.identity.infrastructure.persistence.UserAccountEntity;
import ec.edu.benjamincarrion.identity.infrastructure.persistence.UserAccountJpaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
public class BootstrapAdministrator implements ApplicationRunner {

    private static final String ADMIN_ROLE = "ADMINISTRADOR";
    private static final int MIN_PASSWORD_BYTES = 14;
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserAccountJpaRepository users;
    private final RoleJpaRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final String configuredUsername;
    private final String configuredPassword;

    public BootstrapAdministrator(
            UserAccountJpaRepository users,
            RoleJpaRepository roles,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.bootstrap-admin.username:}") String configuredUsername,
            @Value("${app.security.bootstrap-admin.password:}") String configuredPassword) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.configuredUsername = configuredUsername;
        this.configuredPassword = configuredPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByRoles_Code(ADMIN_ROLE)) {
            return;
        }

        String username = configuredUsername == null ? "" : configuredUsername.strip().toLowerCase(Locale.ROOT);
        if (username.isBlank() || configuredPassword == null ||
                configuredPassword.getBytes(StandardCharsets.UTF_8).length < MIN_PASSWORD_BYTES ||
                configuredPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new IllegalStateException(
                    "No hay administrador inicial. Configure BOOTSTRAP_ADMIN_USERNAME y una " +
                    "BOOTSTRAP_ADMIN_PASSWORD entre 14 y 72 bytes en el entorno.");
        }

        if (users.findByUsernameIgnoreCase(username).isPresent()) {
            throw new IllegalStateException(
                    "El usuario configurado para el administrador ya existe sin el rol ADMINISTRADOR.");
        }

        var administratorRole = roles.findByCode(ADMIN_ROLE)
                .orElseThrow(() -> new IllegalStateException("No existe el rol ADMINISTRADOR en la base de datos."));

        users.save(new UserAccountEntity(username, passwordEncoder.encode(configuredPassword), administratorRole));
    }
}
