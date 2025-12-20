package com.holding.holding_management_system.controller;

import com.holding.holding_management_system.exception.BusinessException;
import com.holding.holding_management_system.exception.DuplicateResourceException;
import com.holding.holding_management_system.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Manejar errores de validación
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Errores de validación");
        response.put("validationErrors", errores);
        
        return ResponseEntity.badRequest().body(response);
    }

    // Manejar recursos no encontrados (HTTP 404)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.NOT_FOUND.value());
        response.put("error", "Recurso no encontrado");
        response.put("message", ex.getMessage());
        response.put("resource", ex.getResourceName());
        response.put("field", ex.getFieldName());
        response.put("value", ex.getFieldValue());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // Manejar recursos duplicados (HTTP 409)
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateResource(DuplicateResourceException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.CONFLICT.value());
        response.put("error", "Recurso duplicado");
        response.put("message", ex.getMessage());
        response.put("resource", ex.getResourceName());
        response.put("field", ex.getFieldName());
        response.put("value", ex.getFieldValue());
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    // Manejar errores de lógica de negocio (HTTP 400)
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessException(BusinessException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Regla de negocio violada");
        response.put("message", ex.getMessage());
        response.put("code", ex.getCode());
        
        return ResponseEntity.badRequest().body(response);
    }

    // Manejar otras excepciones genéricas
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("error", "Error interno del servidor");
        // IMPORTANTE: En producción, NO exponer detalles internos
        response.put("message", "Ha ocurrido un error inesperado. Por favor contacte al administrador.");
        // response.put("debug", ex.getMessage()); // Solo en desarrollo
        
        // TODO: Agregar logging aquí cuando se implemente SLF4J
        // log.error("Error no manejado", ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}