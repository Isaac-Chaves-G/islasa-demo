package com.icesi.fitnessapp.controller;

import com.icesi.fitnessapp.dto.RoleForm;
import com.icesi.fitnessapp.entity.Role;
import com.icesi.fitnessapp.service.PermissionService;
import com.icesi.fitnessapp.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    private final PermissionService permissionService;

    @GetMapping("/roles")
    public String listRoles(Model model) {
        model.addAttribute("roles", roleService.findAll());
        model.addAttribute("permissions", permissionService.findAll());
        return "roles/list";
    }

    @GetMapping("/roles/nuevo")
    public String createForm(Model model) {
        model.addAttribute("roleForm", new RoleForm());
        model.addAttribute("permissions", permissionService.findAll());
        return "roles/form";
    }

    @PostMapping("/roles")
    public String createRole(
            @Valid @ModelAttribute("roleForm") RoleForm roleForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (roleForm.getPermissionIds() == null || roleForm.getPermissionIds().isEmpty()) {
            bindingResult.rejectValue("permissionIds", "permission.required",
                    "Debe seleccionar al menos un permiso.");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("permissions", permissionService.findAll());
            return "roles/form";
        }

        Role role = Role.builder()
                .name(roleForm.getName().trim().toUpperCase())
                .description(roleForm.getDescription())
                .build();
        roleService.createRole(role, roleForm.getPermissionIds());
        redirectAttributes.addFlashAttribute("successMessage", "Rol creado correctamente.");
        return "redirect:/roles";
    }

    @PostMapping("/roles/{id}/permisos")
    public String addPermission(
            @PathVariable Long id,
            @RequestParam("permissionId") Long permissionId,
            RedirectAttributes redirectAttributes) {
        roleService.addPermission(id, permissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Permiso asociado correctamente.");
        return "redirect:/roles";
    }

    @PostMapping("/roles/{id}/permisos/{permissionId}/eliminar")
    public String removePermission(
            @PathVariable Long id,
            @PathVariable Long permissionId,
            RedirectAttributes redirectAttributes) {
        roleService.removePermission(id, permissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Permiso removido del rol.");
        return "redirect:/roles";
    }

    @PostMapping("/roles/{id}/eliminar")
    public String deleteRole(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        roleService.deleteRole(id);
        redirectAttributes.addFlashAttribute("successMessage", "Rol eliminado correctamente.");
        return "redirect:/roles";
    }
}
