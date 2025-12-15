package com.holding.holding_management_system.security;

import org.springframework.stereotype.Component;

/**
 * Ejemplos de uso correcto de RoleConstants en diferentes partes de la aplicación.
 * Esta clase demuestra cómo usar constantes en lugar de strings hardcodeados o índices.
 */
@Component
public class RoleUsageExamples {

    // ============================================
    // EJEMPLO 1: Uso en Controladores REST
    // ============================================
    
    /**
     * Uso con @PreAuthorize en métodos de controlador.
     */
    public static class ControllerExample {
        
        // ✅ CORRECTO: Usando constantes con SpEL
        // @PreAuthorize("hasRole('" + RoleConstants.ROLE_ADMIN + "')")
        public void metodoAdmin() {
            // Solo ADMIN puede ejecutar
        }
        
        // ✅ CORRECTO: Múltiples roles
        // @PreAuthorize("hasAnyRole('" + RoleConstants.ROLE_ADMIN + "', '" + RoleConstants.ROLE_VENDEDOR + "')")
        public void metodoAdminOVendedor() {
            // ADMIN o VENDEDOR pueden ejecutar
        }
        
        // ❌ INCORRECTO: Hardcoded string
        // @PreAuthorize("hasRole('ADMIN')")
        public void metodoIncorrecto() {
            // No usar strings directamente
        }
        
        // ❌ INCORRECTO: Intentar usar índices
        // @PreAuthorize("hasRole(RoleConstants.ALL_ROLES[0])") // NO FUNCIONA CON @PreAuthorize
        public void metodoConIndice() {
            // SpEL no puede evaluar arrays así
        }
    }
    
    // ============================================
    // EJEMPLO 2: Uso en Servicios
    // ============================================
    
    /**
     * Uso en lógica de negocio para buscar roles en BD.
     */
    public static class ServiceExample {
        
        // Inyectar repositorios (ejemplo conceptual)
        // @Autowired
        // private RolRepository rolRepository;
        // @Autowired
        // private UsuarioRepository usuarioRepository;
        
        public void asignarRolVendedor(Long usuarioId) {
            // ✅ CORRECTO: Usar constante para buscar en BD
            /*
            Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
            Rol rolVendedor = rolRepository
                .findByNombre(RoleConstants.ROLE_VENDEDOR_FULL)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
            
            usuario.agregarRol(rolVendedor);
            usuarioRepository.save(usuario);
            */
        }
        
        public void validarRolUsuario(String username, String expectedRole) {
            // ✅ CORRECTO: Comparar con constantes
            /*
            Usuario usuario = usuarioRepository.findByUsername(username).orElseThrow();
            
            boolean tieneRol = usuario.getRoles().stream()
                .anyMatch(rol -> rol.getNombre().equals(RoleConstants.withPrefix(expectedRole)));
            
            if (!tieneRol) {
                throw new SecurityException("Usuario no tiene el rol requerido");
            }
            */
        }
    }
    
    // ============================================
    // EJEMPLO 3: Validación de Roles
    // ============================================
    
    /**
     * Validar si un rol es válido antes de procesarlo.
     */
    public boolean validarRol(String roleName) {
        // ✅ CORRECTO: Usar método de utilidad
        return RoleConstants.isValidRole(roleName);
        
        // ❌ INCORRECTO: Hardcodear comparaciones
        // return roleName.equals("ADMIN") || roleName.equals("VENDEDOR");
    }
    
    // ============================================
    // EJEMPLO 4: Iteración sobre Roles
    // ============================================
    
    /**
     * Inicializar roles en la base de datos.
     */
    public void inicializarRoles() {
        // ✅ CORRECTO: Usar array de constantes para iteración
        /*
        for (String roleName : RoleConstants.ALL_ROLES) {
            if (!rolRepository.existsByNombre(RoleConstants.withPrefix(roleName))) {
                Rol rol = new Rol();
                rol.setNombre(RoleConstants.withPrefix(roleName));
                rol.setDescripcion("Rol " + roleName);
                rol.setActivo(true);
                rolRepository.save(rol);
            }
        }
        */
    }
    
    // ============================================
    // EJEMPLO 5: Mensajes de Usuario
    // ============================================
    
    /**
     * Mostrar roles en mensajes al usuario.
     */
    public String generarMensajeBienvenida(String username) {
        // ✅ CORRECTO: Las constantes son legibles para el usuario
        /*
        Usuario usuario = usuarioRepository.findByUsername(username).orElseThrow();
        
        StringBuilder mensaje = new StringBuilder("Bienvenido " + username + "! Tus roles: ");
        
        usuario.getRoles().forEach(rol -> {
            String roleSinPrefijo = RoleConstants.withoutPrefix(rol.getNombre());
            mensaje.append(roleSinPrefijo).append(" ");
        });
        
        return mensaje.toString();
        */
        return "Ejemplo";
    }
    
    // ============================================
    // EJEMPLO 6: Tests Unitarios
    // ============================================
    
    /**
     * Usar constantes en tests para evitar strings mágicos.
     */
    public static class TestExample {
        
        // @Test
        // @WithMockUser(roles = {RoleConstants.ROLE_ADMIN}) // ✅ CORRECTO
        public void testAdminPuedeCrear() {
            // Test con rol ADMIN
        }
        
        // @Test
        // @WithMockUser(roles = {"ADMIN"}) // ❌ INCORRECTO (hardcoded)
        public void testIncorrecto() {
            // Evitar strings directos
        }
    }
    
    // ============================================
    // EJEMPLO 7: Configuración Condicional
    // ============================================
    
    /**
     * Configurar comportamiento según roles.
     */
    public String obtenerDashboardUrl(String roleName) {
        // ✅ CORRECTO: Switch con constantes
        return switch (RoleConstants.withoutPrefix(roleName)) {
            case "ADMIN" -> "/admin/dashboard";  // Usar el string directamente en cases
            case "VENDEDOR" -> "/vendedor/dashboard";
            case "ASESOR" -> "/asesor/dashboard";
            default -> "/home";
        };
        
        // Alternativa con if-else
        /*
        if (RoleConstants.ROLE_ADMIN.equals(roleName)) {
            return "/admin/dashboard";
        } else if (RoleConstants.ROLE_VENDEDOR.equals(roleName)) {
            return "/vendedor/dashboard";
        } else if (RoleConstants.ROLE_ASESOR.equals(roleName)) {
            return "/asesor/dashboard";
        }
        return "/home";
        */
    }
    
    // ============================================
    // EJEMPLO 8: DTO y Mappers
    // ============================================
    
    /**
     * Convertir entidad a DTO usando constantes.
     */
    public static class UsuarioDTO {
        private String username;
        private String[] roles;
        
        // ✅ CORRECTO: Constructor que usa constantes
        public UsuarioDTO(String username, java.util.Set<String> roleNames) {
            this.username = username;
            this.roles = roleNames.stream()
                .map(RoleConstants::withoutPrefix)  // Remover prefijo ROLE_
                .toArray(String[]::new);
        }
        
        public String[] getRoles() {
            return roles;
        }
    }
    
    // ============================================
    // COMPARATIVA: LO QUE NO DEBES HACER
    // ============================================
    
    /**
     * ANTI-PATRONES: No hacer esto
     */
    public static class AntiPatterns {
        
        // ❌ ANTI-PATRÓN 1: Usar índices numéricos
        private static final String[] ROLES = {"ADMIN", "VENDEDOR", "ASESOR"};
        private static final int ADMIN_IDX = 0;
        
        public void malUsoIndices() {
            // String rol = ROLES[ADMIN_IDX]; // Frágil, poco legible
        }
        
        // ❌ ANTI-PATRÓN 2: Strings mágicos dispersos
        public void malUsoStrings() {
            // if (rol.equals("ADMIN")) { ... } // Hardcoded, propenso a typos
            // if (rol.equals("ADMN")) { ... } // ¡Typo! El compilador no lo detecta
        }
        
        // ❌ ANTI-PATRÓN 3: Múltiples fuentes de verdad
        private static final String ADMIN = "ADMIN";
        private static final String ADMIN_ROLE = "ADMINISTRATOR";
        // Confuso: ¿Cuál es el correcto?
        
        // ❌ ANTI-PATRÓN 4: Enums cuando la BD es la fuente de verdad
        /*
        enum RolEnum {
            ADMIN, VENDEDOR, ASESOR
        }
        // Problema: Si agregas roles en BD, el enum queda desactualizado
        */
        
        // ✅ SOLUCIÓN: Usar RoleConstants
        public void usoCorrect() {
            // String rol = RoleConstants.ROLE_ADMIN;
            // Claro, type-safe, mantenible
        }
    }
}
