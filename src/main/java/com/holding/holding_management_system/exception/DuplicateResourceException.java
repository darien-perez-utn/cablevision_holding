package com.holding.holding_management_system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Excepción lanzada cuando se intenta crear un recurso que ya existe.
 * Se mapea automáticamente a HTTP 409 Conflict.
 * 
 * Justificación técnica:
 * - Diferencia entre "no encontrado" (404) y "ya existe" (409)
 * - Evita violaciones de constraints únicos con mensaje claro
 * - Permite retry logic en clientes HTTP
 * 
 * Casos de uso típicos:
 * - Username/email duplicado
 * - Código de vendedor ya registrado
 * - Nombre de empresa duplicado
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateResourceException extends RuntimeException {
    
    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;
    
    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s con %s '%s' ya existe", resourceName, fieldName, fieldValue));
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
