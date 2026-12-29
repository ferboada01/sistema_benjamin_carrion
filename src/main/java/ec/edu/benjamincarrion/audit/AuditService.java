package ec.edu.benjamincarrion.audit;

import ec.edu.benjamincarrion.audit.infrastructure.persistence.AuditEventEntity;
import ec.edu.benjamincarrion.audit.infrastructure.persistence.AuditEventJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class AuditService {

    private final AuditEventJpaRepository events;

    public AuditService(AuditEventJpaRepository events) {
        this.events = events;
    }

    @Transactional
    public void record(UUID actorId, String action, String entityType, UUID entityId) {
        events.save(new AuditEventEntity(actorId, action, entityType, entityId, Map.of()));
    }
}
