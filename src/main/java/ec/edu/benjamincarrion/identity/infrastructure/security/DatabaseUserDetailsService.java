package ec.edu.benjamincarrion.identity.infrastructure.security;

import ec.edu.benjamincarrion.identity.infrastructure.persistence.UserAccountJpaRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserAccountJpaRepository users;

    public DatabaseUserDetailsService(UserAccountJpaRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var account = users.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));

        Set<SimpleGrantedAuthority> authorities = new LinkedHashSet<>();
        account.getRoles().forEach(role -> {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getCode()));
            role.getPermissions().forEach(permission ->
                    authorities.add(new SimpleGrantedAuthority(permission.getCode())));
        });

        return new DatabaseUserPrincipal(
                account.getId(), account.getUsername(), account.getPasswordHash(),
                account.isActive(), account.mustChangePassword(), authorities);
    }
}
