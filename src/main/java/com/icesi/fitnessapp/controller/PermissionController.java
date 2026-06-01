package com.icesi.fitnessapp.controller;

import com.icesi.fitnessapp.dto.PermissionForm;
import com.icesi.fitnessapp.entity.Permission;
import com.icesi.fitnessapp.service.PermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping("/permisos")
    public String listPermissions(Model model) {
        model.addAttribute("permissions", permissionService.findAll());
        model.addAttribute("permissionForm", new PermissionForm());
        return "permisos/list";
    }

    @PostMapping("/permisos")
    public String createPermission(
            @Valid @ModelAttribute("permissionForm") PermissionForm permissionForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("permissions", permissionService.findAll());
            return "permisos/list";
        }

        Permission permission = Permission.builder()
                .name(permissionForm.getName().trim().toUpperCase())
                .description(permissionForm.getDescription())
                .build();
        permissionService.createPermission(permission);
        redirectAttributes.addFlashAttribute("successMessage", "Permiso creado correctamente.");
        return "redirect:/permisos";
    }

    @PostMapping("/permisos/{id}/actualizar")
    public String updatePermission(
            @PathVariable Long id,
            @ModelAttribute PermissionForm permissionForm,
            RedirectAttributes redirectAttributes) {
        Permission updated = Permission.builder()
                .name(permissionForm.getName().trim().toUpperCase())
                .description(permissionForm.getDescription())
                .build();
        permissionService.updatePermission(id, updated);
        redirectAttributes.addFlashAttribute("successMessage", "Permiso actualizado correctamente.");
        return "redirect:/permisos";
    }

    @PostMapping("/permisos/{id}/eliminar")
    public String deletePermission(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        permissionService.deletePermission(id);
        redirectAttributes.addFlashAttribute("successMessage", "Permiso eliminado correctamente.");
        return "redirect:/permisos";
    }
}
