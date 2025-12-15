package com.holding.holding_management_system.config;

import com.holding.holding_management_system.model.*;
import com.holding.holding_management_system.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Arrays;

/**
 * Inicializador de datos para el sistema.
 * Crea roles, permisos, usuarios de prueba y datos iniciales.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(
            RolRepository rolRepository,
            PermisoRepository permisoRepository,
            UsuarioRepository usuarioRepository,
            PaisRepository paisRepository,
            AreaRepository areaRepository,
            EmpresaRepository empresaRepository,
            VendedorRepository vendedorRepository,
            AsesorRepository asesorRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            // ========================================
            // 1. PERMISOS
            // ========================================
            if (permisoRepository.count() == 0) {
                // Permisos de Vendedor
                Permiso verVendedores = new Permiso("VER_VENDEDORES", "Visualizar vendedores", "VENDEDOR");
                Permiso crearVendedor = new Permiso("CREAR_VENDEDOR", "Crear nuevo vendedor", "VENDEDOR");
                Permiso editarVendedor = new Permiso("EDITAR_VENDEDOR", "Editar vendedor existente", "VENDEDOR");
                Permiso eliminarVendedor = new Permiso("ELIMINAR_VENDEDOR", "Eliminar vendedor", "VENDEDOR");
                
                // Permisos de Asesor
                Permiso verAsesores = new Permiso("VER_ASESORES", "Visualizar asesores", "ASESOR");
                Permiso crearAsesor = new Permiso("CREAR_ASESOR", "Crear nuevo asesor", "ASESOR");
                Permiso editarAsesor = new Permiso("EDITAR_ASESOR", "Editar asesor existente", "ASESOR");
                Permiso eliminarAsesor = new Permiso("ELIMINAR_ASESOR", "Eliminar asesor", "ASESOR");
                
                // Permisos de Empresa
                Permiso verEmpresas = new Permiso("VER_EMPRESAS", "Visualizar empresas", "EMPRESA");
                Permiso crearEmpresa = new Permiso("CREAR_EMPRESA", "Crear nueva empresa", "EMPRESA");
                Permiso editarEmpresa = new Permiso("EDITAR_EMPRESA", "Editar empresa existente", "EMPRESA");
                Permiso eliminarEmpresa = new Permiso("ELIMINAR_EMPRESA", "Eliminar empresa", "EMPRESA");
                
                // Permisos de País
                Permiso verPaises = new Permiso("VER_PAISES", "Visualizar países", "PAIS");
                Permiso crearPais = new Permiso("CREAR_PAIS", "Crear nuevo país", "PAIS");
                Permiso editarPais = new Permiso("EDITAR_PAIS", "Editar país existente", "PAIS");
                Permiso eliminarPais = new Permiso("ELIMINAR_PAIS", "Eliminar país", "PAIS");
                
                // Permisos de Área
                Permiso verAreas = new Permiso("VER_AREAS", "Visualizar áreas", "AREA");
                Permiso crearArea = new Permiso("CREAR_AREA", "Crear nueva área", "AREA");
                Permiso editarArea = new Permiso("EDITAR_AREA", "Editar área existente", "AREA");
                Permiso eliminarArea = new Permiso("ELIMINAR_AREA", "Eliminar área", "AREA");
                
                // Permisos de Reportes
                Permiso verReportes = new Permiso("VER_REPORTES", "Visualizar reportes", "REPORTES");
                Permiso generarReportes = new Permiso("GENERAR_REPORTES", "Generar reportes", "REPORTES");
                
                // Permisos de Usuario
                Permiso verUsuarios = new Permiso("VER_USUARIOS", "Visualizar usuarios", "USUARIO");
                Permiso crearUsuario = new Permiso("CREAR_USUARIO", "Crear nuevo usuario", "USUARIO");
                Permiso editarUsuario = new Permiso("EDITAR_USUARIO", "Editar usuario existente", "USUARIO");
                Permiso eliminarUsuario = new Permiso("ELIMINAR_USUARIO", "Eliminar usuario", "USUARIO");
                Permiso gestionarRoles = new Permiso("GESTIONAR_ROLES", "Gestionar roles y permisos", "USUARIO");
                
                permisoRepository.saveAll(Arrays.asList(
                    verVendedores, crearVendedor, editarVendedor, eliminarVendedor,
                    verAsesores, crearAsesor, editarAsesor, eliminarAsesor,
                    verEmpresas, crearEmpresa, editarEmpresa, eliminarEmpresa,
                    verPaises, crearPais, editarPais, eliminarPais,
                    verAreas, crearArea, editarArea, eliminarArea,
                    verReportes, generarReportes,
                    verUsuarios, crearUsuario, editarUsuario, eliminarUsuario, gestionarRoles
                ));
                
                System.out.println("✅ Permisos iniciales creados");
            }

            // ========================================
            // 2. ROLES
            // ========================================
            if (rolRepository.count() == 0) {
                // Rol ADMIN - Acceso total
                Rol rolAdmin = new Rol("ROLE_ADMIN", "Administrador del sistema con acceso completo");
                permisoRepository.findAll().forEach(rolAdmin::agregarPermiso);
                rolRepository.save(rolAdmin);
                
                // Rol VENDEDOR - Permisos limitados
                Rol rolVendedor = new Rol("ROLE_VENDEDOR", "Vendedor con permisos básicos");
                rolVendedor.agregarPermiso(permisoRepository.findByNombre("VER_VENDEDORES").get());
                rolVendedor.agregarPermiso(permisoRepository.findByNombre("VER_EMPRESAS").get());
                rolVendedor.agregarPermiso(permisoRepository.findByNombre("VER_REPORTES").get());
                rolRepository.save(rolVendedor);
                
                // Rol ASESOR - Permisos intermedios
                Rol rolAsesor = new Rol("ROLE_ASESOR", "Asesor con permisos de consulta y gestión limitada");
                rolAsesor.agregarPermiso(permisoRepository.findByNombre("VER_VENDEDORES").get());
                rolAsesor.agregarPermiso(permisoRepository.findByNombre("VER_ASESORES").get());
                rolAsesor.agregarPermiso(permisoRepository.findByNombre("VER_EMPRESAS").get());
                rolAsesor.agregarPermiso(permisoRepository.findByNombre("VER_AREAS").get());
                rolAsesor.agregarPermiso(permisoRepository.findByNombre("VER_REPORTES").get());
                rolAsesor.agregarPermiso(permisoRepository.findByNombre("GENERAR_REPORTES").get());
                rolRepository.save(rolAsesor);
                
                System.out.println("✅ Roles iniciales creados");
            }

            // ========================================
            // 3. USUARIOS
            // ========================================
            if (usuarioRepository.count() == 0) {
                Rol rolAdmin = rolRepository.findByNombre("ROLE_ADMIN").orElseThrow();
                Rol rolVendedor = rolRepository.findByNombre("ROLE_VENDEDOR").orElseThrow();
                Rol rolAsesor = rolRepository.findByNombre("ROLE_ASESOR").orElseThrow();

                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin"));
                admin.setEmail("admin@holding.com");
                admin.agregarRol(rolAdmin);
                usuarioRepository.save(admin);

                Usuario vendedor = new Usuario();
                vendedor.setUsername("vendedor");
                vendedor.setPassword(passwordEncoder.encode("vendedor"));
                vendedor.setEmail("vendedor@holding.com");
                vendedor.agregarRol(rolVendedor);
                usuarioRepository.save(vendedor);

                Usuario asesor = new Usuario();
                asesor.setUsername("asesor");
                asesor.setPassword(passwordEncoder.encode("asesor"));
                asesor.setEmail("asesor@holding.com");
                asesor.agregarRol(rolAsesor);
                usuarioRepository.save(asesor);

                System.out.println("✅ Usuarios iniciales creados");
            }

            // ========================================
            // 4. PAÍSES
            // ========================================
            if (paisRepository.count() == 0) {
                Pais argentina = new Pais();
                argentina.setNombre("Argentina");
                argentina.setCapital("Buenos Aires");
                argentina.setNumeroHabitantes(45000000L);
                argentina.setPib(487000000000.0);
                paisRepository.save(argentina);

                Pais brasil = new Pais();
                brasil.setNombre("Brasil");
                brasil.setCapital("Brasilia");
                brasil.setNumeroHabitantes(215000000L);
                brasil.setPib(1920000000000.0);
                paisRepository.save(brasil);

                Pais chile = new Pais();
                chile.setNombre("Chile");
                chile.setCapital("Santiago");
                chile.setNumeroHabitantes(19000000L);
                chile.setPib(317000000000.0);
                paisRepository.save(chile);

                System.out.println("✅ Países creados");
            }

            // ========================================
            // 5. ÁREAS
            // ========================================
            if (areaRepository.count() == 0) {
                Area tecnologia = new Area();
                tecnologia.setNombre("Tecnología");
                tecnologia.setDescripcion("Desarrollo y soporte técnico");
                areaRepository.save(tecnologia);

                Area marketing = new Area();
                marketing.setNombre("Marketing");
                marketing.setDescripcion("Estrategias de mercado");
                areaRepository.save(marketing);

                Area ventas = new Area();
                ventas.setNombre("Ventas");
                ventas.setDescripcion("Gestión comercial");
                areaRepository.save(ventas);

                System.out.println("✅ Áreas creadas");
            }

            // ========================================
            // 6. EMPRESAS
            // ========================================
            if (empresaRepository.count() == 0) {
                Pais argentina = paisRepository.findAll().get(0);

                Empresa empresa1 = new Empresa();
                empresa1.setNombre("CableVisión Argentina");
                empresa1.setFacturacionAnual(5000000.0);
                empresa1.setFechaEntrada(LocalDate.of(2020, 1, 15));
                empresa1.setNumeroVendedores(10);
                empresa1.setSede(argentina);
                empresaRepository.save(empresa1);

                System.out.println("✅ Empresas creadas");
            }

            System.out.println("✅ Inicialización de datos completada");
        };
    }
}
