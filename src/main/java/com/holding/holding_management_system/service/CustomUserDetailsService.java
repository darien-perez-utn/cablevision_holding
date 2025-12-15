package com.holding.holding_management_system.service;

import com.holding.holding_management_system.model.Permiso;
import com.holding.holding_management_system.model.Rol;
import com.holding.holding_management_system.model.Usuario;
import com.holding.holding_management_system.repository.UsuarioRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Servicio personalizado para cargar detalles de usuario desde la BD.
 * Implementa carga dinámica de roles y permisos para Spring Security.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getPassword()) // Debe estar hasheado con BCrypt
                .disabled(!usuario.getActivo())
                .accountLocked(!usuario.getCuentaNoBloqueada())
                .credentialsExpired(!usuario.getCredencialesNoExpiradas())
                .accountExpired(!usuario.getCuentaNoExpirada())
                .authorities(getAuthorities(usuario))
                .build();
    }

    /**
     * Construye la lista de autoridades (roles + permisos) del usuario.
     * Los roles se prefijan con "ROLE_" y los permisos se agregan directamente.
     * 
     * @param usuario Usuario del sistema
     * @return Collection de GrantedAuthority
     */
    private Collection<? extends GrantedAuthority> getAuthorities(Usuario usuario) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        
        Set<Rol> roles = usuario.getRoles();
        
        // Agregar roles
        for (Rol rol : roles) {
            // Spring Security espera que los roles tengan el prefijo "ROLE_"
            String roleName = rol.getNombre();
            if (!roleName.startsWith("ROLE_")) {
                roleName = "ROLE_" + roleName;
            }
            authorities.add(new SimpleGrantedAuthority(roleName));
            
            // Agregar permisos del rol
            for (Permiso permiso : rol.getPermisos()) {
                if (permiso.getActivo()) {
                    authorities.add(new SimpleGrantedAuthority(permiso.getNombre()));
                }
            }
        }
        
        return authorities;
    }
}
