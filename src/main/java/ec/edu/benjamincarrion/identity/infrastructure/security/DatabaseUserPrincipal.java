package ec.edu.benjamincarrion.identity.infrastructure.security;

import ec.edu.benjamincarrion.identity.AuthenticatedUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class DatabaseUserPrincipal implements UserDetails, AuthenticatedUser {

    private final UUID id;
    private final String username;
    private final String passwordHash;
    private final boolean active;
    private final boolean mustChangePassword;
    private final List<? extends GrantedAuthority> authorities;

    public DatabaseUserPrincipal(
            UUID id,
            String username,
            String passwordHash,
            boolean active,
            boolean mustChangePassword,
            Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.active = active;
        this.mustChangePassword = mustChangePassword;
        this.authorities = List.copyOf(authorities);
    }

    public UUID id() {
        return id;
    }

    @Override
    public String username() {
        return username;
    }

    public boolean mustChangePassword() {
        return mustChangePassword;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
