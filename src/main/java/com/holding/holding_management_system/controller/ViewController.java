package com.holding.holding_management_system.controller;

import com.holding.holding_management_system.dto.VendedorDTO;
import com.holding.holding_management_system.dto.AsesorDTO;
import com.holding.holding_management_system.dto.AreaDTO;
import com.holding.holding_management_system.model.Usuario;
import com.holding.holding_management_system.repository.UsuarioRepository;
import com.holding.holding_management_system.service.VendedorService;
import com.holding.holding_management_system.service.AsesorService;
import com.holding.holding_management_system.service.EmpresaService;
import com.holding.holding_management_system.service.AreaService;
import com.holding.holding_management_system.repository.PaisRepository;
import com.holding.holding_management_system.dto.EmpresaDTO;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ViewController {

    private final UsuarioRepository usuarioRepository;
    private final VendedorService vendedorService;
    private final AsesorService asesorService;
    private final EmpresaService empresaService;
    private final AreaService areaService;
    private final PaisRepository paisRepository;

    public ViewController(UsuarioRepository usuarioRepository,
            VendedorService vendedorService,
            AsesorService asesorService,
            EmpresaService empresaService,
            AreaService areaService,
            PaisRepository paisRepository) {
        this.usuarioRepository = usuarioRepository;
        this.vendedorService = vendedorService;
        this.asesorService = asesorService;
        this.empresaService = empresaService;
        this.areaService = areaService;
        this.paisRepository = paisRepository;
    }

    @GetMapping("/auth/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/home")
    public String home(Authentication authentication) {
        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        } else if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_VENDEDOR"))) {
            return "redirect:/vendedor/dashboard";
        } else if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ASESOR"))) {
            return "redirect:/asesor/dashboard";
        }
        return "redirect:/auth/login";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        try {
            // Cargar datos reales desde la base de datos
            var empresas = empresaService.obtenerTodas();
            var vendedores = vendedorService.obtenerTodos();
            var asesores = asesorService.obtenerTodos();

            // Pasar datos al modelo
            model.addAttribute("empresasCount", empresas != null ? empresas.size() : 0);
            model.addAttribute("vendedoresCount", vendedores != null ? vendedores.size() : 0);
            model.addAttribute("asesoresCount", asesores != null ? asesores.size() : 0);

            // Calcular facturación total
            double facturacionTotal = 0;
            if (empresas != null) {
                facturacionTotal = empresas.stream()
                        .mapToDouble(e -> e.getFacturacionAnual() != null ? e.getFacturacionAnual() : 0)
                        .sum();
            }
            model.addAttribute("facturacionTotal", String.format("$%.2f", facturacionTotal));

        } catch (Exception e) {
            // En caso de error, mostrar valores por defecto
            System.err.println("Error loading admin dashboard data: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("empresasCount", 0);
            model.addAttribute("vendedoresCount", 0);
            model.addAttribute("asesoresCount", 0);
            model.addAttribute("facturacionTotal", "$0.00");
        }

        return "admin/dashboard";
    }

    @GetMapping("/vendedor/dashboard")
    public String vendedorDashboard(Authentication authentication, Model model) {
        // Valores por defecto
        model.addAttribute("captadosCount", 0);

        try {
            String username = authentication.getName();
            Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);

            if (usuario != null) {
                // Buscar el vendedor por código
                VendedorDTO vendedor = vendedorService.obtenerTodos().stream()
                        .filter(v -> v.getCodigo().equals(usuario.getUsername()))
                        .findFirst()
                        .orElse(null);

                if (vendedor != null) {
                    // Contar vendedores captados
                    List<VendedorDTO> captados = vendedorService.obtenerTodos().stream()
                            .filter(v -> v.getCaptadorId() != null && v.getCaptadorId().equals(vendedor.getId()))
                            .collect(Collectors.toList());

                    // Obtener datos de la empresa
                    if (vendedor.getEmpresaId() != null) {
                        EmpresaDTO empresa = empresaService.obtenerPorId(vendedor.getEmpresaId());
                        model.addAttribute("empresa", empresa);
                    }

                    model.addAttribute("vendedor", vendedor);
                    model.addAttribute("captados", captados);
                    model.addAttribute("captadosCount", captados.size());
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading vendedor dashboard: " + e.getMessage());
            e.printStackTrace();
        }

        return "vendedor/dashboard";
    }

    @GetMapping("/asesor/dashboard")
    public String asesorDashboard(Authentication authentication, Model model) {
        // Valores por defecto
        model.addAttribute("empresasCount", 0);
        model.addAttribute("areasCount", 0);
        model.addAttribute("asignacionesCount", 0);

        try {
            String username = authentication.getName();
            Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);

            if (usuario != null) {
                // Buscar el asesor por código
                AsesorDTO asesor = asesorService.obtenerTodos().stream()
                        .filter(a -> a.getCodigo().equals(usuario.getUsername()))
                        .findFirst()
                        .orElse(null);

                if (asesor != null) {
                    // Obtener detalles de empresas
                    List<EmpresaDTO> empresas = new ArrayList<>();
                    if (asesor.getEmpresas() != null) {
                        for (Long empresaId : asesor.getEmpresas()) {
                            try {
                                empresas.add(empresaService.obtenerPorId(empresaId));
                            } catch (Exception e) {
                                // Ignorar si no se encuentra
                            }
                        }
                    }

                    // Obtener detalles de áreas
                    List<AreaDTO> areas = new ArrayList<>();
                    if (asesor.getAreas() != null) {
                        for (Long areaId : asesor.getAreas()) {
                            try {
                                areas.add(areaService.obtenerPorId(areaId));
                            } catch (Exception e) {
                                // Ignorar
                            }
                        }
                    }

                    model.addAttribute("asesor", asesor);
                    model.addAttribute("empresas", empresas);
                    model.addAttribute("areas", areas);
                    model.addAttribute("empresasCount", empresas.size());
                    model.addAttribute("areasCount", areas.size());
                    model.addAttribute("asignacionesCount", 0); // TODO: Implementar conteo real
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading asesor dashboard: " + e.getMessage());
            e.printStackTrace();
        }

        return "asesor/dashboard";
    }
}