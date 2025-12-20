package com.holding.holding_management_system.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Configuración de cache con Caffeine para mejorar performance.
 * 
 * Estrategia:
 * - Cache en memoria (Caffeine) para datos consultados frecuentemente
 * - TTL de 10 minutos para datos que cambian poco (países, áreas)
 * - Invalidación automática al crear/actualizar/eliminar
 * - Máximo 500 entradas por cache para prevenir OutOfMemoryError
 */
@Slf4j
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        log.info("Configurando cache manager con Caffeine");
        
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "paises", 
                "areas", 
                "empresas", 
                "vendedores", 
                "asesores"
        );
        
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .recordStats() // Para monitorear hit/miss rate
        );
        
        log.info("✅ Cache configurado: 500 entradas máx, TTL 10min");
        return cacheManager;
    }
}
