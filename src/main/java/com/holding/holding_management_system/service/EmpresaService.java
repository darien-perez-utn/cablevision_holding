package com.holding.holding_management_system.service;

import com.holding.holding_management_system.dto.AreaDTO;
import com.holding.holding_management_system.dto.EmpresaDTO;
import com.holding.holding_management_system.dto.VendedorDTO;
import com.holding.holding_management_system.exception.ResourceNotFoundException;
import com.holding.holding_management_system.model.Area;
import com.holding.holding_management_system.model.Empresa;
import com.holding.holding_management_system.model.Pais;
import com.holding.holding_management_system.model.Vendedor;
import com.holding.holding_management_system.repository.AreaRepository;
import com.holding.holding_management_system.repository.EmpresaRepository;
import com.holding.holding_management_system.repository.PaisRepository;

import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio para gestión de empresas del holding.
 * 
 * Mejoras implementadas:
 * - @Transactional para integridad de datos
 * - Excepciones personalizadas (ResourceNotFoundException)
 * - Logging estructurado con SLF4J
 */
@Slf4j
@Service
public class EmpresaService {

    private final EmpresaRepository empresaRepository;
    private final PaisRepository paisRepository;
    private final AreaRepository areaRepository;

    public EmpresaService(EmpresaRepository empresaRepository, PaisRepository paisRepository,
            AreaRepository areaRepository) {
        this.empresaRepository = empresaRepository;
        this.paisRepository = paisRepository;
        this.areaRepository = areaRepository;
    }

    @Transactional
    @CacheEvict(value = "empresas", allEntries = true)
    public void asignarAreas(Long empresaId, List<Long> areaIds) {
        log.debug("Asignando {} áreas a empresa con ID: {}", areaIds.size(), empresaId);
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa", empresaId));

        List<Area> areas = areaRepository.findAllById(areaIds);

        empresa.getAreas().addAll(areas);
        empresaRepository.save(empresa);
        log.info("Áreas asignadas exitosamente a empresa: {}", empresa.getNombre());
    }

    @Transactional(readOnly = true)
    public List<AreaDTO> obtenerAreasDeEmpresa(Long id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa", id));

        List<Area> areas = empresa.getAreas();

        return areas.stream()
                .map(this::convertAreaToDTO)
                .collect(Collectors.toList());
    }

    private AreaDTO convertAreaToDTO(Area area) {
        AreaDTO areaDTO = new AreaDTO();
        areaDTO.setId(area.getId());
        areaDTO.setNombre(area.getNombre());
        areaDTO.setDescripcion(area.getDescripcion());
        return areaDTO;
    }

    @Transactional(readOnly = true)
    public List<VendedorDTO> obtenerVendedoresDeEmpresa(Long id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa", id));

        List<Vendedor> vendedores = empresa.getVendedores();

        return vendedores.stream()
                .map(this::convertVendedorToDTO)
                .collect(Collectors.toList());
    }

    private VendedorDTO convertVendedorToDTO(Vendedor vendedor) {
        VendedorDTO vendedorDTO = new VendedorDTO();
        vendedorDTO.setId(vendedor.getId());
        vendedorDTO.setCodigo(vendedor.getCodigo());
        vendedorDTO.setNombre(vendedor.getNombre());
        vendedorDTO.setDireccion(vendedor.getDireccion());
        return vendedorDTO;
    }

    @Transactional
    @CacheEvict(value = "empresas", allEntries = true)
    public EmpresaDTO guardar(EmpresaDTO empresaDTO) {
        log.info("Creando nueva empresa: {}", empresaDTO.getNombre());
        Empresa empresa = convertToEntity(empresaDTO);
        Empresa nuevaEmpresa = empresaRepository.save(empresa);
        log.debug("Empresa creada con ID: {}", nuevaEmpresa.getId());
        return convertToDTO(nuevaEmpresa);
    }

    @Transactional
    @Caching(evict = {
        @CacheEvict(value = "empresas", key = "#id"),
        @CacheEvict(value = "empresas", allEntries = true)
    })
    public EmpresaDTO actualizarEmpresa(Long id, EmpresaDTO empresaDTO) {
        log.info("Actualizando empresa con ID: {}", id);
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa", id));

        empresa.setNombre(empresaDTO.getNombre());
        empresa.setFacturacionAnual(empresaDTO.getFacturacionAnual());
        empresa.setNumeroVendedores(empresaDTO.getNumeroVendedores());
        empresa.setFechaEntrada(empresaDTO.getFechaEntrada());

        if (empresaDTO.getPais() != null) {
            Pais pais = paisRepository.findById(empresaDTO.getPais())
                    .orElseThrow(() -> new ResourceNotFoundException("País", empresaDTO.getPais()));
            empresa.setSede(pais);
        }

        Empresa empresaActualizada = empresaRepository.save(empresa);
        log.debug("Empresa actualizada: {}", empresaActualizada.getNombre());
        return convertToDTO(empresaActualizada);
    }

    @Transactional
    @CacheEvict(value = "empresas", allEntries = true)
    public void eliminarEmpresa(Long id) {
        log.warn("Eliminando empresa con ID: {}", id);
        if (!empresaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Empresa", id);
        }
        empresaRepository.deleteById(id);
        log.info("Empresa eliminada exitosamente: ID {}", id);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "empresas", key = "'all'")
    public List<EmpresaDTO> obtenerTodas() {
        log.debug("Obteniendo todas las empresas");
        List<Empresa> empresas = empresaRepository.findAll();
        List<EmpresaDTO> empresaDTOs = new ArrayList<>();

        for (Empresa empresa : empresas) {
            try {
                empresaDTOs.add(convertToDTO(empresa));
            } catch (Exception e) {
                log.error("Error convirtiendo empresa con ID {}: {}", empresa.getId(), e.getMessage(), e);
            }
        }

        log.debug("Se obtuvieron {} empresas", empresaDTOs.size());
        return empresaDTOs;
    }

    /**
     * Obtiene empresas con paginación.
     * 
     * Justificación técnica:
     * - Evita cargar todas las empresas en memoria
     * - BD ejecuta LIMIT/OFFSET para mejor performance
     * - Metadata útil para UI (totalPages, totalElements)
     * - Escalable: funciona con 10 o 10,000 registros
     * 
     * @param pageable Configuración de paginación y ordenamiento
     * @return Página de empresas con metadata
     */
    @Transactional(readOnly = true)
    public Page<EmpresaDTO> obtenerTodasPaginado(Pageable pageable) {
        log.debug("Obteniendo empresas paginadas: page={}, size={}", 
                  pageable.getPageNumber(), pageable.getPageSize());
        
        Page<Empresa> empresasPage = empresaRepository.findAll(pageable);
        
        log.debug("Se obtuvieron {} empresas de un total de {}", 
                  empresasPage.getNumberOfElements(), empresasPage.getTotalElements());
        
        return empresasPage.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public EmpresaDTO obtenerPorId(Long id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa", id));
        return convertToDTO(empresa);
    }

    private Empresa convertToEntity(EmpresaDTO empresaDTO) {
        Empresa empresa = new Empresa();
        empresa.setNombre(empresaDTO.getNombre());
        empresa.setFacturacionAnual(empresaDTO.getFacturacionAnual());
        empresa.setNumeroVendedores(empresaDTO.getNumeroVendedores());
        empresa.setFechaEntrada(empresaDTO.getFechaEntrada());

        if (empresaDTO.getPais() != null) {
            Pais pais = paisRepository.findById(empresaDTO.getPais())
                    .orElseThrow(() -> new ResourceNotFoundException("País", empresaDTO.getPais()));
            empresa.setSede(pais);
        }
        return empresa;
    }

    private EmpresaDTO convertToDTO(Empresa empresa) {
        EmpresaDTO empresaDTO = new EmpresaDTO();
        empresaDTO.setId(empresa.getId());
        empresaDTO.setNombre(empresa.getNombre());
        empresaDTO.setFacturacionAnual(empresa.getFacturacionAnual());
        empresaDTO.setNumeroVendedores(empresa.getNumeroVendedores());
        empresaDTO.setFechaEntrada(empresa.getFechaEntrada());
        empresaDTO.setPais(empresa.getSede() != null ? empresa.getSede().getId() : null);
        return empresaDTO;
    }
}