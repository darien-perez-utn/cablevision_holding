package com.holding.holding_management_system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Excepción lanzada cuando un recurso no se encuentra en la base de datos.
 * Se mapea automáticamente a HTTP 404 Not Found.
 * 
 * Justificación técnica:
 * - Mejora la semántica de errores vs RuntimeException genérica
 * - Permite manejo diferenciado en GlobalExceptionHandler
 * - Facilita debugging con mensajes descriptivos
 * - Spring convierte automáticamente a respuesta HTTP 404
 * 
 * Ejemplo de uso:
 * <pre>
 * Empresa empresa = empresaRepository.findById(id)
 *     .orElseThrow(() -> new ResourceNotFoundException("Empresa", id));
 * </pre>
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    
    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;
    
    /**
     * Constructor para búsqueda por ID.
     * 
     * @param resourceName Nombre del recurso (ej: "Empresa", "Vendedor")
     * @param id Identificador que no fue encontrado
     */
    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s con ID %d no encontrado", resourceName, id));
        this.resourceName = resourceName;
        this.fieldName = "id";
        this.fieldValue = id;
    }
    
    /**
     * Constructor genérico para cualquier campo.
     * 
     * @param resourceName Nombre del recurso
     * @param fieldName Campo por el que se buscó
     * @param fieldValue Valor que no fue encontrado
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s no encontrado con %s: %s", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    
    public String getResourceName() {
        return resourceName;
    }
    
    public String getFieldName() {
        return fieldName;
    }
    
    public Object getFieldValue() {
        return fieldValue;
    }
}
