package com.holding.holding_management_system.controller;

import com.holding.holding_management_system.dto.AreaDTO;
import com.holding.holding_management_system.dto.EmpresaDTO;
import com.holding.holding_management_system.dto.VendedorDTO;
import com.holding.holding_management_system.service.EmpresaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestión de empresas.
 * 
 * Mejoras implementadas:
 * - @Valid para validación automática de DTOs
 * - Respuestas HTTP semánticas
 * - Paginación para evitar sobrecarga de memoria
 * - Documentación de endpoints
 */
@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }


    @PostMapping("/{id}/asignar-areas")
    public ResponseEntity<Void> asignarAreasAEmpresa(
            @PathVariable Long id,
            @RequestBody List<Long> areaIds) {
        empresaService.asignarAreas(id, areaIds);
        return ResponseEntity.ok().build();
    }

    // Endpoint para obtener las áreas de una empresa
    @GetMapping("/{id}/areas")
    public ResponseEntity<List<AreaDTO>> obtenerAreasDeEmpresa(@PathVariable Long id) {
        List<AreaDTO> areas = empresaService.obtenerAreasDeEmpresa(id);
        return ResponseEntity.ok(areas);
    }

    // Endpoint para eliminar una empresa
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarEmpresa(@PathVariable Long id) {
        empresaService.eliminarEmpresa(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Empresa eliminada correctamente");
        response.put("title", "Empresa eliminada");
        
        return ResponseEntity.ok(response);
    }

    // Endpoint para obtener los vendedores de una empresa
    @GetMapping("/{id}/vendedores")
    public ResponseEntity<List<VendedorDTO>> obtenerVendedoresDeEmpresa(@PathVariable Long id) {
        List<VendedorDTO> vendedores = empresaService.obtenerVendedoresDeEmpresa(id);
        return ResponseEntity.ok(vendedores);
    }

    // Endpoint para actualizar una empresa
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarEmpresa(
            @PathVariable Long id, 
            @Valid @RequestBody EmpresaDTO empresaDTO) {
        EmpresaDTO empresaActualizada = empresaService.actualizarEmpresa(id, empresaDTO);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Empresa actualizada exitosamente");
        response.put("title", "Actualización exitosa");
        response.put("data", empresaActualizada);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene todas las empresas con paginación.
     * 
     * Ejemplo: GET /api/empresas?page=0&size=20&sort=nombre,asc
     * 
     * @param page Número de página (base 0)
     * @param size Tamaño de página (default 20)
     * @param sortBy Campo para ordenar (default: nombre)
     * @param sortDir Dirección de ordenamiento: asc o desc
     * @return Página de empresas con metadata (totalElements, totalPages, etc.)
     */
    @GetMapping
    public ResponseEntity<Page<EmpresaDTO>> obtenerEmpresas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "nombre") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
            ? Sort.by(sortBy).ascending() 
            : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<EmpresaDTO> empresas = empresaService.obtenerTodasPaginado(pageable);
        
        return ResponseEntity.ok(empresas);
    }

    @GetMapping("/{id}")
    public EmpresaDTO obtenerEmpresaPorId(@PathVariable Long id) {
        return empresaService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crearEmpresa(@Valid @RequestBody EmpresaDTO empresaDTO) {
        EmpresaDTO nuevaEmpresa = empresaService.guardar(empresaDTO);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Empresa creada exitosamente");
        response.put("title", "Operación exitosa");
        response.put("data", nuevaEmpresa);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
