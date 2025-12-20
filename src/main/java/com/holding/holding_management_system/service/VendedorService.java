package com.holding.holding_management_system.service;

import com.holding.holding_management_system.dto.VendedorDTO;
import com.holding.holding_management_system.exception.BusinessException;
import com.holding.holding_management_system.exception.DuplicateResourceException;
import com.holding.holding_management_system.exception.ResourceNotFoundException;
import com.holding.holding_management_system.model.Empresa;
import com.holding.holding_management_system.model.Vendedor;
import com.holding.holding_management_system.model.Usuario;
import com.holding.holding_management_system.model.Rol;
import com.holding.holding_management_system.repository.EmpresaRepository;
import com.holding.holding_management_system.repository.VendedorRepository;
import com.holding.holding_management_system.repository.UsuarioRepository;
import com.holding.holding_management_system.repository.RolRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;
import java.util.List;
import java.util.Collections;

/**
 * Servicio para gestión de vendedores.
 * Crea automáticamente usuarios de login cuando se registra un nuevo vendedor.
 */
@Slf4j
@Service
public class VendedorService {

    private final VendedorRepository vendedorRepository;
    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor que inicializa los repositorios y el encoder
    public VendedorService(VendedorRepository vendedorRepository,
            EmpresaRepository empresaRepository,
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.vendedorRepository = vendedorRepository;
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Método para eliminar un vendedor
    @CacheEvict(value = "vendedores", allEntries = true)
    public void eliminarVendedor(Long id) {
        // Verifica si el vendedor existe
        Vendedor vendedor = vendedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendedor no encontrado con ID: " + id));

        // Elimina el vendedor
        vendedorRepository.delete(vendedor);
    }

    // Método para actualizar un vendedor
    @Caching(evict = {
        @CacheEvict(value = "vendedores", key = "#id"),
        @CacheEvict(value = "vendedores", allEntries = true)
    })
    public VendedorDTO actualizarVendedor(Long id, VendedorDTO vendedorDTO) {
        // Verifica si el vendedor existe
        Vendedor vendedor = vendedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendedor no encontrado con ID: " + id));

        // Actualiza los datos del vendedor
        vendedor.setCodigo(vendedorDTO.getCodigo());
        vendedor.setNombre(vendedorDTO.getNombre());
        vendedor.setDireccion(vendedorDTO.getDireccion());
        vendedor.setFechaCaptacion(vendedorDTO.getFechaCaptacion());

        // Si se proporciona un nuevo ID de empresa, verifica que la empresa exista
        if (vendedorDTO.getEmpresaId() != null) {
            Empresa empresa = empresaRepository.findById(vendedorDTO.getEmpresaId())
                    .orElseThrow(
                            () -> new RuntimeException("Empresa no encontrada con ID: " + vendedorDTO.getEmpresaId()));
            vendedor.setEmpresa(empresa);
        }

        // Si se proporciona un ID de captador, verifica que exista
        if (vendedorDTO.getCaptadorId() != null) {
            Vendedor captador = vendedorRepository.findById(vendedorDTO.getCaptadorId())
                    .orElseThrow(() -> new RuntimeException(
                            "Captador no encontrado con ID: " + vendedorDTO.getCaptadorId()));
            vendedor.setCaptador(captador);
        } else {
            vendedor.setCaptador(null);
        }

        // Guarda los cambios en la base de datos
        Vendedor vendedorActualizado = vendedorRepository.save(vendedor);

        // Convierte la entidad actualizada a DTO y la devuelve
        return convertToDTO(vendedorActualizado);
    }

    @Transactional
    @CacheEvict(value = "vendedores", allEntries = true)
    public VendedorDTO guardar(VendedorDTO vendedorDTO) {
        log.info("Creando nuevo vendedor con código: {}", vendedorDTO.getCodigo());
        
        // Verifica que el campo codigo no sea null o vacío
        if (vendedorDTO.getCodigo() == null || vendedorDTO.getCodigo().trim().isEmpty()) {
            throw new BusinessException("El código del vendedor es obligatorio");
        }
        
        // Validar longitud mínima para BCrypt (mínimo 4 caracteres recomendado)
        if (vendedorDTO.getCodigo().trim().length() < 4) {
            throw new BusinessException("El código del vendedor debe tener al menos 4 caracteres para seguridad");
        }
        
        // Verificar si ya existe un vendedor con ese código
        if (usuarioRepository.findByUsername(vendedorDTO.getCodigo()).isPresent()) {
            throw new DuplicateResourceException("Vendedor", "código", vendedorDTO.getCodigo());
        }

        // Verifica que la empresa exista
        Empresa empresa = empresaRepository.findById(vendedorDTO.getEmpresaId())
                .orElseThrow(() -> new ResourceNotFoundException("Empresa", vendedorDTO.getEmpresaId()));

        // Convierte el DTO a entidad
        Vendedor vendedor = new Vendedor();
        vendedor.setCodigo(vendedorDTO.getCodigo());
        vendedor.setNombre(vendedorDTO.getNombre());
        vendedor.setDireccion(vendedorDTO.getDireccion());
        vendedor.setFechaCaptacion(vendedorDTO.getFechaCaptacion());
        vendedor.setEmpresa(empresa);

        // Si se proporciona un ID de captador, verifica que exista
        if (vendedorDTO.getCaptadorId() != null) {
            Vendedor captador = vendedorRepository.findById(vendedorDTO.getCaptadorId())
                    .orElseThrow(() -> new RuntimeException(
                            "Captador no encontrado con ID: " + vendedorDTO.getCaptadorId()));
            vendedor.setCaptador(captador);
        }

        // Guarda el vendedor
        Vendedor nuevoVendedor = vendedorRepository.save(vendedor);

        // Crear usuario para login (username y password = codigo del vendedor)
        crearUsuarioParaVendedor(nuevoVendedor);

        // Convierte la entidad guardada a DTO
        return convertToDTO(nuevoVendedor);
    }

    // Método para obtener los vendedores captados por un vendedor
    public List<VendedorDTO> obtenerVendedoresCaptados(Long id) {
        Vendedor vendedor = vendedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendedor no encontrado con ID: " + id));

        List<Vendedor> vendedoresCaptados = vendedor.getVendedoresCaptados();

        // Si no hay vendedores captados, devuelve una lista vacía
        if (vendedoresCaptados.isEmpty()) {
            return Collections.emptyList();
        }

        return vendedoresCaptados.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Método para obtener todos los vendedores
    public List<VendedorDTO> obtenerTodos() {
        List<Vendedor> vendedores = vendedorRepository.findAll();
        return vendedores.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Método para obtener un vendedor por ID
    public VendedorDTO obtenerPorId(Long id) {
        Vendedor vendedor = vendedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendedor no encontrado con ID: " + id));
        return convertToDTO(vendedor);
    }

    public List<VendedorDTO> obtenerPiramidePorEmpresa(Long empresaId) {
        // Obtiene todos los vendedores de la empresa
        List<Vendedor> vendedores = vendedorRepository.findByEmpresaId(empresaId);

        // Filtra los vendedores que no tienen captador (nivel raíz de la pirámide)
        List<Vendedor> raiz = vendedores.stream()
                .filter(v -> v.getCaptador() == null)
                .collect(Collectors.toList());

        // Construye la pirámide recursivamente
        return raiz.stream()
                .map(this::convertirVendedorConCaptados)
                .collect(Collectors.toList());
    }

    private VendedorDTO convertirVendedorConCaptados(Vendedor vendedor) {
        VendedorDTO vendedorDTO = convertToDTO(vendedor);

        // Convierte los vendedores captados recursivamente
        List<VendedorDTO> captadosDTO = vendedor.getVendedoresCaptados().stream()
                .map(this::convertirVendedorConCaptados)
                .collect(Collectors.toList());

        vendedorDTO.setCaptados(captadosDTO);
        return vendedorDTO;
    }

    private VendedorDTO convertToDTO(Vendedor vendedor) {
        VendedorDTO vendedorDTO = new VendedorDTO();
        vendedorDTO.setId(vendedor.getId());
        vendedorDTO.setCodigo(vendedor.getCodigo());
        vendedorDTO.setNombre(vendedor.getNombre());
        vendedorDTO.setDireccion(vendedor.getDireccion());
        vendedorDTO.setFechaCaptacion(vendedor.getFechaCaptacion());
        vendedorDTO.setEmpresaId(vendedor.getEmpresa().getId());
        vendedorDTO.setCaptadorId(vendedor.getCaptador() != null ? vendedor.getCaptador().getId() : null);
        return vendedorDTO;
    }

    /**
     * Crea un usuario en la tabla Usuario para que el vendedor pueda hacer login.
     * Username y password inicial = codigo del vendedor (hasheado con BCrypt)
     * 
     * IMPORTANTE: El vendedor podrá iniciar sesión con:
     * - Username: su código de vendedor
     * - Password: su código de vendedor (debe cambiarse en primer login)
     */
    private void crearUsuarioParaVendedor(Vendedor vendedor) {
        log.debug("Intentando crear usuario para vendedor: {}", vendedor.getCodigo());
        
        // Verificar si ya existe un usuario con ese username
        if (usuarioRepository.findByUsername(vendedor.getCodigo()).isPresent()) {
            log.warn("Usuario con username '{}' ya existe, no se creará duplicado", vendedor.getCodigo());
            return;
        }

        try {
            // Buscar el rol VENDEDOR en la base de datos
            Rol rolVendedor = rolRepository.findByNombre("ROLE_VENDEDOR")
                    .orElseThrow(() -> new BusinessException(
                        "Rol VENDEDOR no encontrado en la base de datos. " +
                        "Asegúrate de ejecutar DataInitializer correctamente."));
            
            log.debug("Rol VENDEDOR encontrado con ID: {}", rolVendedor.getId());

            Usuario usuario = new Usuario();
            usuario.setUsername(vendedor.getCodigo());
            
            // Hashear password con BCrypt
            String passwordHasheada = passwordEncoder.encode(vendedor.getCodigo());
            usuario.setPassword(passwordHasheada);
            
            // Importante: NO usar agregarRol() que puede causar LazyInitializationException
            // Usar setRoles directamente
            usuario.getRoles().add(rolVendedor);
            
            // Guardar usuario
            Usuario usuarioGuardado = usuarioRepository.save(usuario);
            
            log.info("✅ Usuario creado exitosamente para vendedor '{}' con ID: {}. " +
                    "Puede iniciar sesión con username='{}' y password='{}' (su código)",
                    vendedor.getNombre(), usuarioGuardado.getId(), vendedor.getCodigo(), vendedor.getCodigo());
                    
        } catch (Exception e) {
            log.error("❌ Error al crear usuario para vendedor '{}': {}", 
                    vendedor.getCodigo(), e.getMessage(), e);
            throw new BusinessException(
                "Error al crear credenciales de login para el vendedor. " +
                "El vendedor fue creado pero no podrá iniciar sesión. " +
                "Contacte al administrador.");
        }
    }
}