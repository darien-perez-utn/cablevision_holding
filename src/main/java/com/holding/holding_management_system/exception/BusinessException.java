package com.holding.holding_management_system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Excepción lanzada cuando hay errores de lógica de negocio.
 * Se mapea a HTTP 400 Bad Request.
 * 
 * Justificación técnica:
 * - Diferencia errores de validación de sintaxis vs lógica de negocio
 * - Ejemplos: "No se puede eliminar empresa con vendedores activos"
 * - Permite mensajes de negocio personalizados al usuario
 * 
 * Diferencia con otras excepciones:
 * - ValidationException: formato incorrecto (email mal formado)
 * - BusinessException: regla de negocio violada (saldo insuficiente)
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {
    
    private final String code;
    
    public BusinessException(String message) {
        super(message);
        this.code = "BUSINESS_RULE_VIOLATION";
    }
    
    public BusinessException(String message, String code) {
        super(message);
        this.code = code;
    }
    
    public String getCode() {
        return code;
    }
}
