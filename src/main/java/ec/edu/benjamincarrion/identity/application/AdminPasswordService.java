package ec.edu.benjamincarrion.identity.application;

import ec.edu.benjamincarrion.audit.AuditService;
import ec.edu.benjamincarrion.identity.infrastructure.persistence.UserAccountJpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AdminPasswordService {

    private final UserAccountJpaRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuditService audit;

    public AdminPasswordService(UserAccountJpaRepository users, PasswordEncoder passwordEncoder, AuditService audit) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.audit = audit;
    }

    @Transactional
    public boolean changePassword(UUID userId, String currentPassword, String newPassword) {
        var account = users.findById(userId)
                .orElseThrow(() -> new IllegalStateException("La cuenta autenticada ya no existe."));
        if (!passwordEncoder.matches(currentPassword, account.getPasswordHash())) {
            return false;
        }

        account.changePassword(passwordEncoder.encode(newPassword));
        audit.record(userId, "PASSWORD_CHANGED", "USER", userId);
        return true;
    }
}
