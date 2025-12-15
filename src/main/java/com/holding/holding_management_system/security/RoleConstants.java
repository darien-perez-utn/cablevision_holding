package com.holding.holding_management_system.security;

/**
 * Constantes centralizadas para roles del sistema.
 * Esta clase evita hardcodear strings en múltiples lugares y facilita el mantenimiento.
 * 
 * Ventajas sobre usar índices numéricos:
 * - Auto-documentado y legible
 * - Type-safe con el compilador
 * - Refactoring seguro (cambiar nombre actualiza todas las referencias)
 * - Compatible con Spring Security
 * - No requiere mantener orden de arrays
 */
public final class RoleConstants {

    // Prevenir instanciación
    private RoleConstants() {
        throw new UnsupportedOperationException("Esta es una clase de utilidad y no debe ser instanciada");
    }

    // ============================================
    // ROLES BASE DEL SISTEMA
    // ============================================
    
    /**
     * Rol de administrador con acceso total al sistema.
     * Spring Security espera el prefijo "ROLE_" para roles.
     */
    public static final String ROLE_ADMIN = "ADMIN";
    
    /**
     * Rol de vendedor con permisos básicos de visualización.
     */
    public static final String ROLE_VENDEDOR = "VENDEDOR";
    
    /**
     * Rol de asesor con permisos intermedios de gestión.
     */
    public static final String ROLE_ASESOR = "ASESOR";
    
    // ============================================
    // ROLES ADICIONALES (agregar según necesidad)
    // ============================================
    
    /**
     * Rol de supervisor con permisos de supervisión.
     */
    public static final String ROLE_SUPERVISOR = "SUPERVISOR";
    
    /**
     * Rol de auditor con acceso de solo lectura.
     */
    public static final String ROLE_AUDITOR = "AUDITOR";
    
    // ============================================
    // NOMBRES COMPLETOS CON PREFIJO (para BD)
    // ============================================
    
    /**
     * Nombre completo del rol ADMIN en base de datos.
     * Incluye el prefijo "ROLE_" requerido por Spring Security.
     */
    public static final String ROLE_ADMIN_FULL = "ROLE_ADMIN";
    
    /**
     * Nombre completo del rol VENDEDOR en base de datos.
     */
    public static final String ROLE_VENDEDOR_FULL = "ROLE_VENDEDOR";
    
    /**
     * Nombre completo del rol ASESOR en base de datos.
     */
    public static final String ROLE_ASESOR_FULL = "ROLE_ASESOR";
    
    /**
     * Nombre completo del rol SUPERVISOR en base de datos.
     */
    public static final String ROLE_SUPERVISOR_FULL = "ROLE_SUPERVISOR";
    
    /**
     * Nombre completo del rol AUDITOR en base de datos.
     */
    public static final String ROLE_AUDITOR_FULL = "ROLE_AUDITOR";
    
    // ============================================
    // ARRAYS AUXILIARES (si realmente los necesitas)
    // ============================================
    
    /**
     * Array con todos los roles del sistema.
     * Útil para iteraciones o validaciones.
     */
    public static final String[] ALL_ROLES = {
        ROLE_ADMIN,
        ROLE_VENDEDOR,
        ROLE_ASESOR,
        ROLE_SUPERVISOR,
        ROLE_AUDITOR
    };
    
    /**
     * Array con roles administrativos.
     */
    public static final String[] ADMIN_ROLES = {
        ROLE_ADMIN,
        ROLE_SUPERVISOR
    };
    
    /**
     * Array con roles operativos.
     */
    public static final String[] OPERATIONAL_ROLES = {
        ROLE_VENDEDOR,
        ROLE_ASESOR
    };
    
    // ============================================
    // MÉTODOS DE UTILIDAD
    // ============================================
    
    /**
     * Verifica si un rol dado existe en el sistema.
     * @param roleName Nombre del rol a verificar
     * @return true si el rol existe, false en caso contrario
     */
    public static boolean isValidRole(String roleName) {
        if (roleName == null) {
            return false;
        }
        
        for (String role : ALL_ROLES) {
            if (role.equals(roleName) || ("ROLE_" + role).equals(roleName)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Agrega el prefijo "ROLE_" si no está presente.
     * @param roleName Nombre del rol
     * @return Nombre del rol con prefijo
     */
    public static String withPrefix(String roleName) {
        if (roleName == null) {
            return null;
        }
        return roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
    }
    
    /**
     * Remueve el prefijo "ROLE_" si está presente.
     * @param roleName Nombre del rol
     * @return Nombre del rol sin prefijo
     */
    public static String withoutPrefix(String roleName) {
        if (roleName == null) {
            return null;
        }
        return roleName.startsWith("ROLE_") ? roleName.substring(5) : roleName;
    }
}
