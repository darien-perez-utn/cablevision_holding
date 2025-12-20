package com.holding.holding_management_system.service;

import com.holding.holding_management_system.dto.AsesorDTO;
import com.holding.holding_management_system.dto.AsignacionDTO;
import com.holding.holding_management_system.exception.BusinessException;
import com.holding.holding_management_system.exception.DuplicateResourceException;
import com.holding.holding_management_system.exception.ResourceNotFoundException;
import com.holding.holding_management_system.model.Asesor;
import com.holding.holding_management_system.model.Area;
import com.holding.holding_management_system.model.Asignacion;
import com.holding.holding_management_system.model.Empresa;
import com.holding.holding_management_system.model.Usuario;
import com.holding.holding_management_system.model.Rol;
import com.holding.holding_management_system.repository.AsesorRepository;
import com.holding.holding_management_system.repository.AreaRepository;
import com.holding.holding_management_system.repository.AsignacionRepository;
import com.holding.holding_management_system.repository.EmpresaRepository;
import com.holding.holding_management_system.repository.UsuarioRepository;
import com.holding.holding_management_system.repository.RolRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de asesores.
 * Crea automáticamente usuarios de login cuando se registra un nuevo asesor.
 */
@Slf4j
@Service
public class AsesorService {

    private final AsesorRepository asesorRepository;
    private final AreaRepository areaRepository;
    private final EmpresaRepository empresaRepository;
    private final AsignacionRepository asignacionRepository; // Inyección del repositorio AsignacionRepository
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public AsesorService(AsesorRepository asesorRepository,
            AreaRepository areaRepository,
            EmpresaRepository empresaRepository,
            AsignacionRepository asignacionRepository,
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.asesorRepository = asesorRepository;
        this.areaRepository = areaRepository;
        this.empresaRepository = empresaRepository;
        this.asignacionRepository = asignacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Obtener todos los asesores
    @Cacheable(value = "asesores", key = "'all'")
    public List<AsesorDTO> obtenerTodos() {
        List<Asesor> asesores = asesorRepository.findAll();
        return asesores.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    // Obtener un asesor por ID
    @Cacheable(value = "asesores", key = "#id")
    public AsesorDTO obtenerPorId(Long id) {
        Asesor asesor = asesorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asesor no encontrado con ID: " + id));
        return convertToDTO(asesor);
    }

    // Crear un nuevo asesor
    @Transactional
    @CacheEvict(value = "asesores", allEntries = true)
    public AsesorDTO guardar(AsesorDTO asesorDTO) {
        log.info("Creando nuevo asesor con código: {}", asesorDTO.getCodigo());
        
        if (asesorDTO.getCodigo() == null || asesorDTO.getCodigo().trim().isEmpty()) {
            throw new BusinessException("El código del asesor es obligatorio");
        }
        
        // Validar longitud mínima para BCrypt
        if (asesorDTO.getCodigo().trim().length() < 4) {
            throw new BusinessException("El código del asesor debe tener al menos 4 caracteres para seguridad");
        }
        
        // Verificar si ya existe un asesor con ese código
        if (usuarioRepository.findByUsername(asesorDTO.getCodigo()).isPresent()) {
            throw new DuplicateResourceException("Asesor", "código", asesorDTO.getCodigo());
        }

        Asesor asesor = convertToEntity(asesorDTO);
        Asesor nuevoAsesor = asesorRepository.save(asesor);

        // Crear usuario para login (username y password = codigo del asesor)
        crearUsuarioParaAsesor(nuevoAsesor);
        
        log.debug("Asesor creado con ID: {}", nuevoAsesor.getId());
        return convertToDTO(nuevoAsesor);
    }

    // Actualizar un asesor existente
    public AsesorDTO actualizar(Long id, AsesorDTO asesorDTO) {
        Asesor asesorExistente = asesorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asesor no encontrado con ID: " + id));

        asesorExistente.setCodigo(asesorDTO.getCodigo());
        asesorExistente.setNombre(asesorDTO.getNombre());
        asesorExistente.setDireccion(asesorDTO.getDireccion());
        asesorExistente.setTitulacion(asesorDTO.getTitulacion());

        if (asesorDTO.getAreas() != null) {
            List<Area> areas = asesorDTO.getAreas().stream()
                    .map(areaId -> areaRepository.findById(areaId)
                            .orElseThrow(() -> new RuntimeException("Área no encontrada con ID: " + areaId)))
                    .collect(Collectors.toList());
            asesorExistente.setAreas(areas);
        }

        if (asesorDTO.getEmpresas() != null) {
            List<Empresa> empresas = asesorDTO.getEmpresas().stream()
                    .map(empresaId -> empresaRepository.findById(empresaId)
                            .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + empresaId)))
                    .collect(Collectors.toList());
            asesorExistente.setEmpresas(empresas);
        }

        Asesor asesorActualizado = asesorRepository.save(asesorExistente);
        return convertToDTO(asesorActualizado);
    }

    // Eliminar un asesor
    public void eliminar(Long id) {
        asesorRepository.deleteById(id);
    }

    // Convertir de entidad a DTO
    private AsesorDTO convertToDTO(Asesor asesor) {
        return new AsesorDTO(
                asesor.getId(),
                asesor.getCodigo(),
                asesor.getNombre(),
                asesor.getDireccion(),
                asesor.getTitulacion(),
                asesor.getAreas() != null ? asesor.getAreas().stream().map(Area::getId).collect(Collectors.toList())
                        : null,
                asesor.getEmpresas() != null
                        ? asesor.getEmpresas().stream().map(Empresa::getId).collect(Collectors.toList())
                        : null);
    }

    // Convertir de DTO a entidad
    private Asesor convertToEntity(AsesorDTO asesorDTO) {
        Asesor asesor = new Asesor();
        asesor.setCodigo(asesorDTO.getCodigo());
        asesor.setNombre(asesorDTO.getNombre());
        asesor.setDireccion(asesorDTO.getDireccion());
        asesor.setTitulacion(asesorDTO.getTitulacion());

        if (asesorDTO.getAreas() != null) {
            List<Area> areas = asesorDTO.getAreas().stream()
                    .map(areaId -> areaRepository.findById(areaId)
                            .orElseThrow(() -> new RuntimeException("Área no encontrada con ID: " + areaId)))
                    .collect(Collectors.toList());
            asesor.setAreas(areas);
        }

        if (asesorDTO.getEmpresas() != null) {
            List<Empresa> empresas = asesorDTO.getEmpresas().stream()
                    .map(empresaId -> empresaRepository.findById(empresaId)
                            .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + empresaId)))
                    .collect(Collectors.toList());
            asesor.setEmpresas(empresas);
        }

        return asesor;
    }

    // Método para asignar un asesor a una empresa y un área
    public void asignarAEmpresaYArea(Long asesorId, AsignacionDTO asignacionDTO) {
        // Verifica si el asesor existe
        Asesor asesor = asesorRepository.findById(asesorId)
                .orElseThrow(() -> new RuntimeException("Asesor no encontrado con ID: " + asesorId));

        // Verifica si la empresa existe
        Empresa empresa = empresaRepository.findById(asignacionDTO.getEmpresaId())
                .orElseThrow(
                        () -> new RuntimeException("Empresa no encontrada con ID: " + asignacionDTO.getEmpresaId()));

        // Verifica si el área existe
        Area area = areaRepository.findById(asignacionDTO.getAreaId())
                .orElseThrow(() -> new RuntimeException("Área no encontrada con ID: " + asignacionDTO.getAreaId()));

        // Realiza la asignación
        Asignacion asignacion = new Asignacion();
        asignacion.setAsesor(asesor);
        asignacion.setEmpresa(empresa);
        asignacion.setArea(area);
        asignacion.setFechaInicio(asignacionDTO.getFechaInicio());

        // Guarda la asignación
        asignacionRepository.save(asignacion);
    }

    /**
     * Crea un usuario en la tabla Usuario para que el asesor pueda hacer login.
     * Username y password inicial = codigo del asesor (hasheado con BCrypt)
     * 
     * IMPORTANTE: El asesor podrá iniciar sesión con:
     * - Username: su código de asesor
     * - Password: su código de asesor (debe cambiarse en primer login)
     */
    private void crearUsuarioParaAsesor(Asesor asesor) {
        log.debug("Intentando crear usuario para asesor: {}", asesor.getCodigo());
        
        // Verificar si ya existe un usuario con ese username
        if (usuarioRepository.findByUsername(asesor.getCodigo()).isPresent()) {
            log.warn("Usuario con username '{}' ya existe, no se creará duplicado", asesor.getCodigo());
            return;
        }

        try {
            // Buscar el rol ASESOR en la base de datos
            Rol rolAsesor = rolRepository.findByNombre("ROLE_ASESOR")
                    .orElseThrow(() -> new BusinessException(
                        "Rol ASESOR no encontrado en la base de datos. " +
                        "Asegúrate de ejecutar DataInitializer correctamente."));
            
            log.debug("Rol ASESOR encontrado con ID: {}", rolAsesor.getId());

            Usuario usuario = new Usuario();
            usuario.setUsername(asesor.getCodigo());
            
            // Hashear password con BCrypt
            String passwordHasheada = passwordEncoder.encode(asesor.getCodigo());
            usuario.setPassword(passwordHasheada);
            
            // Importante: NO usar agregarRol() que puede causar LazyInitializationException
            // Usar getRoles().add() directamente
            usuario.getRoles().add(rolAsesor);
            
            // Guardar usuario
            Usuario usuarioGuardado = usuarioRepository.save(usuario);
            
            log.info("✅ Usuario creado exitosamente para asesor '{}' con ID: {}. " +
                    "Puede iniciar sesión con username='{}' y password='{}' (su código)",
                    asesor.getNombre(), usuarioGuardado.getId(), asesor.getCodigo(), asesor.getCodigo());
                    
        } catch (Exception e) {
            log.error("❌ Error al crear usuario para asesor '{}': {}", 
                    asesor.getCodigo(), e.getMessage(), e);
            throw new BusinessException(
                "Error al crear credenciales de login para el asesor. " +
                "El asesor fue creado pero no podrá iniciar sesión. " +
                "Contacte al administrador.");
        }
    }
}