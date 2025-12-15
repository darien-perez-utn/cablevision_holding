package com.holding.holding_management_system.controller;

import com.holding.holding_management_system.dto.PaisDTO;
import com.holding.holding_management_system.service.PaisService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/paises")
public class AdminPaisController {

    private final PaisService paisService;

    public AdminPaisController(PaisService paisService) {
        this.paisService = paisService;
    }

    @GetMapping
    public String listarPaises(Model model) {
        model.addAttribute("paises", paisService.obtenerTodos());
        return "admin/pais-list";
    }

    @GetMapping("/new")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("pais", new PaisDTO());
        model.addAttribute("esNuevo", true);
        return "admin/pais-form";
    }

    @GetMapping("/edit/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("pais", paisService.obtenerPorId(id));
        model.addAttribute("esNuevo", false);
        return "admin/pais-form";
    }

    @PostMapping("/save")
    public String guardarPais(@ModelAttribute PaisDTO paisDTO) {
        if (paisDTO.getId() == null) {
            paisService.guardar(paisDTO);
        } else {
            paisService.actualizar(paisDTO.getId(), paisDTO);
        }
        return "redirect:/admin/paises";
    }

    @GetMapping("/delete/{id}")
    public String eliminarPais(@PathVariable Long id) {
        paisService.eliminar(id);
        return "redirect:/admin/paises";
    }
}
