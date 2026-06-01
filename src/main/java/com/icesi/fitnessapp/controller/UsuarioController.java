package com.icesi.fitnessapp.controller;

import com.icesi.fitnessapp.dto.UsuarioForm;
import com.icesi.fitnessapp.entity.Usuario;
import com.icesi.fitnessapp.service.RoleService;
import com.icesi.fitnessapp.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/usuarios")
    public String listUsuarios(
            @RequestParam(name = "rol", required = false) String rol,
            Model model) {
        List<Usuario> usuarios = (rol == null || rol.isBlank())
                ? usuarioService.findAll()
                : usuarioService.findByRole(rol);
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("roles", roleService.findAll());
        model.addAttribute("selectedRol", rol == null ? "" : rol);
        return "usuarios/list";
    }

    @GetMapping("/usuarios/nuevo")
    public String createForm(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        model.addAttribute("roles", roleService.findAll());
        model.addAttribute("editing", false);
        return "usuarios/form";
    }

    @PostMapping("/usuarios")
    public String createUsuario(
            @Valid @ModelAttribute("usuarioForm") UsuarioForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        validateForm(form, bindingResult, true);
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", roleService.findAll());
            model.addAttribute("editing", false);
            return "usuarios/form";
        }

        Usuario usuario = buildUsuarioFromForm(form, true);
        usuarioService.createUsuario(usuario, form.getRoleId());
        redirectAttributes.addFlashAttribute("successMessage", "Usuario creado correctamente.");
        return "redirect:/usuarios";
    }

    @GetMapping("/usuarios/{id}/editar")
    public String editForm(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.findById(id);
        UsuarioForm form = new UsuarioForm();
        form.setNombre(usuario.getNombre());
        form.setApellido(usuario.getApellido());
        form.setEmail(usuario.getEmail());
        form.setRoleId(usuario.getRole() != null ? usuario.getRole().getIdRole() : null);

        model.addAttribute("usuarioId", id);
        model.addAttribute("usuarioForm", form);
        model.addAttribute("roles", roleService.findAll());
        model.addAttribute("editing", true);
        return "usuarios/form";
    }

    @PostMapping("/usuarios/{id}/editar")
    public String updateUsuario(
            @PathVariable Long id,
            @Valid @ModelAttribute("usuarioForm") UsuarioForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        validateForm(form, bindingResult, false);
        if (bindingResult.hasErrors()) {
            model.addAttribute("usuarioId", id);
            model.addAttribute("roles", roleService.findAll());
            model.addAttribute("editing", true);
            return "usuarios/form";
        }

        Usuario existing = usuarioService.findById(id);
        Usuario updated = buildUsuarioFromForm(form, false);
        usuarioService.updateUsuario(id, updated);

        if (form.getRoleId() != null
                && (existing.getRole() == null || !existing.getRole().getIdRole().equals(form.getRoleId()))) {
            usuarioService.changeRole(id, form.getRoleId());
        }

        redirectAttributes.addFlashAttribute("successMessage", "Usuario actualizado correctamente.");
        return "redirect:/usuarios";
    }

    @PostMapping("/usuarios/{id}/eliminar")
    public String deleteUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.deleteUsuario(id);
        redirectAttributes.addFlashAttribute("successMessage", "Usuario eliminado correctamente.");
        return "redirect:/usuarios";
    }

    @PostMapping("/usuarios/{id}/rol")
    public String assignRole(
            @PathVariable Long id,
            @RequestParam("roleId") Long roleId,
            RedirectAttributes redirectAttributes) {
        usuarioService.changeRole(id, roleId);
        redirectAttributes.addFlashAttribute("successMessage", "Rol asignado correctamente al usuario.");
        return "redirect:/usuarios";
    }

    @PostMapping("/usuarios/{id}/rol/eliminar")
    public String removeRole(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.removeRole(id);
        redirectAttributes.addFlashAttribute("successMessage", "Rol removido del usuario.");
        return "redirect:/usuarios";
    }

    private void validateForm(UsuarioForm form, BindingResult bindingResult, boolean creating) {
        if (!isInstitutionalEmail(form.getEmail())) {
            bindingResult.rejectValue("email", "email.invalidDomain",
                    "Solo se permiten cuentas institucionales @icesi.edu.co.");
        }
        if (creating && (form.getPassword() == null || form.getPassword().isBlank())) {
            bindingResult.rejectValue("password", "password.blank",
                    "La contraseña es obligatoria para crear un usuario.");
        }
        if (form.getRoleId() == null) {
            bindingResult.rejectValue("roleId", "role.required",
                    "Debe seleccionar un rol.");
        }
    }

    private Usuario buildUsuarioFromForm(UsuarioForm form, boolean creating) {
        Usuario.UsuarioBuilder builder = Usuario.builder()
                .nombre(form.getNombre().trim())
                .apellido(form.getApellido().trim())
                .email(form.getEmail().trim().toLowerCase());

        if (creating) {
            builder.passwordHash(passwordEncoder.encode(form.getPassword()));
        } else {
            String password = form.getPassword();
            if (password != null && !password.isBlank()) {
                builder.passwordHash(passwordEncoder.encode(password));
            } else {
                builder.passwordHash("");
            }
        }
        return builder.build();
    }

    private boolean isInstitutionalEmail(String email) {
        if (email == null) {
            return false;
        }
        return email.trim().toLowerCase().endsWith("@icesi.edu.co");
    }
}
