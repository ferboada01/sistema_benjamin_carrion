package ec.edu.benjamincarrion.identity.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "permissions")
public class PermissionEntity {

    @Id
    private java.util.UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String code;

    protected PermissionEntity() {
    }

    public String getCode() {
        return code;
    }
}
