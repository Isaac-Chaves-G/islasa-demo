package com.icesi.fitnessapp.controller;

import com.icesi.fitnessapp.dto.RegisterForm;
import com.icesi.fitnessapp.entity.Role;
import com.icesi.fitnessapp.entity.Usuario;
import com.icesi.fitnessapp.repository.RoleRepository;
import com.icesi.fitnessapp.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (!isInstitutionalEmail(form.getEmail())) {
            bindingResult.rejectValue("email", "email.invalidDomain",
                    "Solo se permiten cuentas institucionales @icesi.edu.co.");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        Role defaultRole = roleRepository.findByName("USUARIO")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("USUARIO")
                                .description("Rol base de estudiante o colaborador")
                                .build()));

        Usuario usuario = Usuario.builder()
                .nombre(form.getNombre().trim())
                .apellido(form.getApellido().trim())
                .email(form.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(form.getPassword()))
                .build();

        usuarioService.createUsuario(usuario, defaultRole.getIdRole());
        redirectAttributes.addFlashAttribute("successMessage",
                "Registro exitoso. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }

    private boolean isInstitutionalEmail(String email) {
        if (email == null) {
            return false;
        }
        return email.trim().toLowerCase().endsWith("@icesi.edu.co");
    }
}
