package com.holding.holding_management_system.service;

import com.holding.holding_management_system.dto.AreaDTO;
import com.holding.holding_management_system.dto.EmpresaDTO;
import com.holding.holding_management_system.dto.VendedorDTO;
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

import org.springframework.stereotype.Service;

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

    public void asignarAreas(Long empresaId, List<Long> areaIds) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + empresaId));

        List<Area> areas = areaRepository.findAllById(areaIds);

        empresa.getAreas().addAll(areas);
        empresaRepository.save(empresa);
    }

    public List<AreaDTO> obtenerAreasDeEmpresa(Long id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + id));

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

    public List<VendedorDTO> obtenerVendedoresDeEmpresa(Long id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + id));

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

    public EmpresaDTO guardar(EmpresaDTO empresaDTO) {
        Empresa empresa = convertToEntity(empresaDTO);
        Empresa nuevaEmpresa = empresaRepository.save(empresa);
        return convertToDTO(nuevaEmpresa);
    }

    public EmpresaDTO actualizarEmpresa(Long id, EmpresaDTO empresaDTO) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + id));

        empresa.setNombre(empresaDTO.getNombre());
        empresa.setFacturacionAnual(empresaDTO.getFacturacionAnual());
        empresa.setNumeroVendedores(empresaDTO.getNumeroVendedores());
        empresa.setFechaEntrada(empresaDTO.getFechaEntrada());

        if (empresaDTO.getPais() != null) {
            Pais pais = paisRepository.findById(empresaDTO.getPais())
                    .orElseThrow(() -> new RuntimeException("País no encontrado con ID: " + empresaDTO.getPais()));
            empresa.setSede(pais);
        }

        Empresa empresaActualizada = empresaRepository.save(empresa);
        return convertToDTO(empresaActualizada);
    }

    public void eliminarEmpresa(Long id) {
        if (!empresaRepository.existsById(id)) {
            throw new RuntimeException("Empresa no encontrada con ID: " + id);
        }
        empresaRepository.deleteById(id);
    }

    public List<EmpresaDTO> obtenerTodas() {
        List<Empresa> empresas = empresaRepository.findAll();
        List<EmpresaDTO> empresaDTOs = new ArrayList<>();

        for (Empresa empresa : empresas) {
            try {
                empresaDTOs.add(convertToDTO(empresa));
            } catch (Exception e) {
                System.err.println("Error converting empresa with ID " + empresa.getId() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }

        return empresaDTOs;
    }

    public EmpresaDTO obtenerPorId(Long id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + id));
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
                    .orElseThrow(() -> new RuntimeException("País no encontrado con ID: " + empresaDTO.getPais()));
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