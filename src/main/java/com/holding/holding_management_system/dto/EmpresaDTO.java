package com.holding.holding_management_system.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO para transferencia de datos de Empresa.
 * 
 * Mejoras implementadas:
 * - Bean Validation para validación declarativa
 * - Lombok para reducir boilerplate (getters/setters/constructores)
 * - Mensajes de error descriptivos en español
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaDTO {
    
    private Long id;
    
    @NotBlank(message = "El nombre de la empresa es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;
    
    @NotNull(message = "La facturación anual es obligatoria")
    @PositiveOrZero(message = "La facturación anual debe ser cero o positiva")
    @DecimalMin(value = "0.0", message = "La facturación no puede ser negativa")
    private Double facturacionAnual;
    
    @NotNull(message = "El número de vendedores es obligatorio")
    @PositiveOrZero(message = "El número de vendedores debe ser cero o positivo")
    @Max(value = 10000, message = "El número de vendedores no puede exceder 10,000")
    private Integer numeroVendedores;
    
    @Positive(message = "El ID del país debe ser positivo")
    private Long paisId;
    
    private List<String> areas;
    private List<String> vendedores;
    
    @NotNull(message = "La fecha de entrada es obligatoria")
    @PastOrPresent(message = "La fecha de entrada no puede ser futura")
    private LocalDate fechaEntrada;
    
    // Getters personalizados para compatibilidad con código existente
    public Long getPais() {
        return paisId;
    }
    
    public void setPais(Long paisId) {
        this.paisId = paisId;
    }
}
