package com.holding.holding_management_system.controller;

import com.holding.holding_management_system.dto.VendedorDTO;
import com.holding.holding_management_system.model.Vendedor;
import com.holding.holding_management_system.service.VendedorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vendedores")
public class VendedorController {

    private final VendedorService vendedorService;

    public VendedorController(VendedorService vendedorService) {
        this.vendedorService = vendedorService;
    }

    // Endpoint para eliminar un vendedor
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarVendedor(@PathVariable Long id) {
        vendedorService.eliminarVendedor(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Vendedor eliminado correctamente");
        response.put("title", "Vendedor eliminado");
        
        return ResponseEntity.ok(response);
    }
    
    // Endpoint para actualizar un vendedor
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizarVendedor(@PathVariable Long id, @RequestBody VendedorDTO vendedorDTO) {
        VendedorDTO vendedorActualizado = vendedorService.actualizarVendedor(id, vendedorDTO);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Vendedor actualizado exitosamente");
        response.put("title", "Actualización exitosa");
        response.put("data", vendedorActualizado);
        
        return ResponseEntity.ok(response);
    }

    // Endpoint para consultar todos los vendedores
    @GetMapping
    public ResponseEntity<List<VendedorDTO>> obtenerTodos() {
        List<VendedorDTO> vendedores = vendedorService.obtenerTodos();
        return ResponseEntity.ok(vendedores);
    }

    // Endpoint para consultar los vendedores captados por un vendedor
    @GetMapping("/{id}/captados")
    public ResponseEntity<List<VendedorDTO>> obtenerVendedoresCaptados(@PathVariable Long id) {
        List<VendedorDTO> vendedoresCaptados = vendedorService.obtenerVendedoresCaptados(id);
        return ResponseEntity.ok(vendedoresCaptados);
    }

    // Endpoint para consultar un vendedor por ID
    @GetMapping("/{id}")
    public ResponseEntity<VendedorDTO> obtenerPorId(@PathVariable Long id) {
        VendedorDTO vendedorDTO = vendedorService.obtenerPorId(id);
        return ResponseEntity.ok(vendedorDTO);
    }

    @GetMapping("/empresa/{empresaId}/piramide")
    public ResponseEntity<List<VendedorDTO>> obtenerPiramidePorEmpresa(@PathVariable Long empresaId) {
        List<VendedorDTO> piramide = vendedorService.obtenerPiramidePorEmpresa(empresaId);
        return ResponseEntity.ok(piramide);
    }
    
    // Endpoint para crear un vendedor
    @PostMapping
    public ResponseEntity<Map<String, Object>> guardar(@RequestBody VendedorDTO vendedorDTO) {
        VendedorDTO nuevoVendedorDTO = vendedorService.guardar(vendedorDTO);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Vendedor creado exitosamente");
        response.put("title", "Operación exitosa");
        response.put("data", nuevoVendedorDTO);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}