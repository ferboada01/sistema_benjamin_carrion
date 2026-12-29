package ec.edu.benjamincarrion.identity;

import java.util.UUID;

public interface AuthenticatedUser {

    UUID id();

    String username();

    boolean mustChangePassword();
}
