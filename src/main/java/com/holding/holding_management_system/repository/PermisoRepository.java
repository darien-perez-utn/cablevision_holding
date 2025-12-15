package com.holding.holding_management_system.repository;

import com.holding.holding_management_system.model.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * Repositorio para la entidad Permiso.
 * Permite operaciones CRUD y consultas personalizadas sobre permisos.
 */
@Repository
public interface PermisoRepository extends JpaRepository<Permiso, Long> {

    /**
     * Busca un permiso por su nombre.
     * @param nombre Nombre del permiso (ej: "CREAR_VENDEDOR")
     * @return Optional con el permiso si existe
     */
    Optional<Permiso> findByNombre(String nombre);

    /**
     * Verifica si existe un permiso con el nombre especificado.
     * @param nombre Nombre del permiso
     * @return true si existe, false en caso contrario
     */
    boolean existsByNombre(String nombre);

    /**
     * Busca permisos por categoría.
     * @param categoria Categoría del permiso
     * @return Lista de permisos
     */
    List<Permiso> findByCategoria(String categoria);

    /**
     * Busca permisos activos.
     * @param activo Estado del permiso
     * @return Lista de permisos
     */
    List<Permiso> findByActivo(Boolean activo);

    /**
     * Busca permisos por categoría y estado activo.
     * @param categoria Categoría del permiso
     * @param activo Estado del permiso
     * @return Lista de permisos
     */
    List<Permiso> findByCategoriaAndActivo(String categoria, Boolean activo);
}
