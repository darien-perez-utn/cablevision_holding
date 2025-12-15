package com.holding.holding_management_system.repository;

import com.holding.holding_management_system.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio para la entidad Rol.
 * Permite operaciones CRUD y consultas personalizadas sobre roles.
 */
@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {

    /**
     * Busca un rol por su nombre.
     * @param nombre Nombre del rol (ej: "ROLE_ADMIN")
     * @return Optional con el rol si existe
     */
    Optional<Rol> findByNombre(String nombre);

    /**
     * Verifica si existe un rol con el nombre especificado.
     * @param nombre Nombre del rol
     * @return true si existe, false en caso contrario
     */
    boolean existsByNombre(String nombre);

    /**
     * Obtiene un rol con sus permisos cargados.
     * @param nombre Nombre del rol
     * @return Optional con el rol y sus permisos
     */
    @Query("SELECT r FROM Rol r LEFT JOIN FETCH r.permisos WHERE r.nombre = :nombre")
    Optional<Rol> findByNombreWithPermisos(String nombre);

    /**
     * Busca roles activos.
     * @param activo Estado del rol
     * @return Lista de roles
     */
    java.util.List<Rol> findByActivo(Boolean activo);
}
