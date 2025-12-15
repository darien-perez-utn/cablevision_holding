package com.holding.holding_management_system.service;

import com.holding.holding_management_system.model.Permiso;
import com.holding.holding_management_system.model.Rol;
import com.holding.holding_management_system.model.Usuario;
import com.holding.holding_management_system.repository.PermisoRepository;
import com.holding.holding_management_system.repository.RolRepository;
import com.holding.holding_management_system.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestión de roles y permisos.
 * Facilita la administración dinámica del sistema de autorización.
 */
@Service
public class RolService {

    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;
    private final UsuarioRepository usuarioRepository;

    public RolService(RolRepository rolRepository, 
                     PermisoRepository permisoRepository,
                     UsuarioRepository usuarioRepository) {
        this.rolRepository = rolRepository;
        this.permisoRepository = permisoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Crea un nuevo rol en el sistema.
     */
    @Transactional
    public Rol crearRol(String nombre, String descripcion) {
        if (rolRepository.existsByNombre(nombre)) {
            throw new RuntimeException("El rol " + nombre + " ya existe");
        }
        
        Rol rol = new Rol(nombre, descripcion);
        return rolRepository.save(rol);
    }

    /**
     * Asigna un permiso a un rol.
     */
    @Transactional
    public Rol asignarPermisoARol(Long rolId, Long permisoId) {
        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        
        Permiso permiso = permisoRepository.findById(permisoId)
                .orElseThrow(() -> new RuntimeException("Permiso no encontrado"));
        
        rol.agregarPermiso(permiso);
        return rolRepository.save(rol);
    }

    /**
     * Remueve un permiso de un rol.
     */
    @Transactional
    public Rol removerPermisoDeRol(Long rolId, Long permisoId) {
        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        
        Permiso permiso = permisoRepository.findById(permisoId)
                .orElseThrow(() -> new RuntimeException("Permiso no encontrado"));
        
        rol.removerPermiso(permiso);
        return rolRepository.save(rol);
    }

    /**
     * Asigna un rol a un usuario.
     */
    @Transactional
    public Usuario asignarRolAUsuario(Long usuarioId, Long rolId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        
        usuario.agregarRol(rol);
        return usuarioRepository.save(usuario);
    }

    /**
     * Remueve un rol de un usuario.
     */
    @Transactional
    public Usuario removerRolDeUsuario(Long usuarioId, Long rolId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        
        usuario.removerRol(rol);
        return usuarioRepository.save(usuario);
    }

    /**
     * Obtiene todos los roles del sistema.
     */
    public List<Rol> obtenerTodosLosRoles() {
        return rolRepository.findAll();
    }

    /**
     * Obtiene todos los permisos del sistema.
     */
    public List<Permiso> obtenerTodosLosPermisos() {
        return permisoRepository.findAll();
    }

    /**
     * Busca un rol por nombre.
     */
    public Optional<Rol> buscarRolPorNombre(String nombre) {
        return rolRepository.findByNombre(nombre);
    }

    /**
     * Crea un nuevo permiso en el sistema.
     */
    @Transactional
    public Permiso crearPermiso(String nombre, String descripcion, String categoria) {
        if (permisoRepository.existsByNombre(nombre)) {
            throw new RuntimeException("El permiso " + nombre + " ya existe");
        }
        
        Permiso permiso = new Permiso(nombre, descripcion, categoria);
        return permisoRepository.save(permiso);
    }

    /**
     * Desactiva un rol (soft delete).
     */
    @Transactional
    public Rol desactivarRol(Long rolId) {
        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        
        rol.setActivo(false);
        return rolRepository.save(rol);
    }

    /**
     * Activa un rol previamente desactivado.
     */
    @Transactional
    public Rol activarRol(Long rolId) {
        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        
        rol.setActivo(true);
        return rolRepository.save(rol);
    }
}
