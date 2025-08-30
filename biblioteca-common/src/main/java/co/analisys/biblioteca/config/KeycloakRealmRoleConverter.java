package co.analisys.biblioteca.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class KeycloakRealmRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        // Intentar diferentes ubicaciones donde Keycloak puede almacenar los roles
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        
        // 1. Intentar realm_access.roles (formato estándar)
        try {
            Object realmAccessObj = jwt.getClaim("realm_access");
            if (realmAccessObj instanceof Map) {
                Map<String, Object> realmAccess = (Map<String, Object>) realmAccessObj;
                Object rolesObj = realmAccess.get("roles");
                if (rolesObj instanceof List) {
                    List<String> roles = (List<String>) rolesObj;
                    authorities.addAll(roles.stream()
                            .map(role -> normalizeRole(role))
                            .collect(Collectors.toList()));
                }
            }
        } catch (Exception e) {
            // Ignorar y continuar con otros métodos
        }
        
        // 2. Intentar roles directamente en el token
        try {
            List<String> roles = jwt.getClaimAsStringList("roles");
            if (roles != null && !roles.isEmpty()) {
                authorities.addAll(roles.stream()
                        .map(role -> normalizeRole(role))
                        .collect(Collectors.toList()));
            }
        } catch (Exception e) {
            // Ignorar y continuar
        }
        
        // 3. Intentar resource_access (para roles específicos del cliente)
        try {
            Object resourceAccessObj = jwt.getClaim("resource_access");
            if (resourceAccessObj instanceof Map) {
                Map<String, Object> resourceAccess = (Map<String, Object>) resourceAccessObj;
                // Buscar en todos los recursos
                for (Object resourceObj : resourceAccess.values()) {
                    if (resourceObj instanceof Map) {
                        Map<String, Object> resource = (Map<String, Object>) resourceObj;
                        Object rolesObj = resource.get("roles");
                        if (rolesObj instanceof List) {
                            List<String> roles = (List<String>) rolesObj;
                            authorities.addAll(roles.stream()
                                    .map(role -> normalizeRole(role))
                                    .collect(Collectors.toList()));
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Ignorar y continuar
        }
        
        return authorities;
    }
    
    /**
     * Normaliza el nombre del rol para evitar duplicar el prefijo ROLE_
     */
    private SimpleGrantedAuthority normalizeRole(String role) {
        String normalizedRole = role.toUpperCase();
        if (normalizedRole.startsWith("ROLE_")) {
            return new SimpleGrantedAuthority(normalizedRole);
        } else {
            return new SimpleGrantedAuthority("ROLE_" + normalizedRole);
        }
    }
}
