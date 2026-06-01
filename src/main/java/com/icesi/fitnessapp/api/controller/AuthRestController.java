package com.icesi.fitnessapp.api.controller;

import com.icesi.fitnessapp.api.dto.LoginRequestDTO;
import com.icesi.fitnessapp.api.dto.LoginResponseDTO;
import com.icesi.fitnessapp.api.dto.UsuarioRequestDTO;
import com.icesi.fitnessapp.api.dto.UsuarioResponseDTO;
import com.icesi.fitnessapp.api.mapper.UsuarioMapper;
import com.icesi.fitnessapp.api.security.JwtUtils;
import com.icesi.fitnessapp.config.CustomUserDetailsService;
import com.icesi.fitnessapp.entity.Role;
import com.icesi.fitnessapp.entity.Usuario;
import com.icesi.fitnessapp.exception.BusinessException;
import com.icesi.fitnessapp.repository.RoleRepository;
import com.icesi.fitnessapp.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación REST", description = "Endpoints públicos de registro e inicio de sesión")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtils jwtUtils;
    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login exitoso, retorna JWT"),
        @ApiResponse(responseCode = "401", description = "Credenciales inválidas",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Credenciales inválidas\"}"))),
        @ApiResponse(responseCode = "400", description = "Campos faltantes o inválidos",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":400,\"error\":\"Bad Request\",\"fieldErrors\":{\"email\":\"must not be blank\",\"password\":\"must not be blank\"}}")))
    })
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        validateInstitutionalEmail(request.getEmail());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtUtils.generateToken(userDetails);

        return ResponseEntity.ok(new LoginResponseDTO(
                token,
                request.getEmail(),
                jwtUtils.extractRoles(token),
                jwtUtils.extractIssuedAt(token),
                jwtUtils.extractExpiration(token)
        ));
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
        @ApiResponse(responseCode = "409", description = "El email ya está registrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":409,\"error\":\"Conflict\",\"message\":\"El email ya existe\"}"))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":400,\"error\":\"Bad Request\",\"fieldErrors\":{\"nombre\":\"must not be blank\"}}")))
    })
    public ResponseEntity<UsuarioResponseDTO> register(@Valid @RequestBody UsuarioRequestDTO dto) {
        validateInstitutionalEmail(dto.getEmail());

        Role defaultRole = roleRepository.findByName("USUARIO")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("USUARIO")
                                .description("Rol base de usuario")
                                .build()));

        Usuario usuario = usuarioMapper.dtoToEntity(dto);
        usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        Usuario saved = usuarioService.createUsuario(usuario, defaultRole.getIdRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioMapper.entityToDto(saved));
    }

    private void validateInstitutionalEmail(String email) {
        if (email == null || !email.toLowerCase().endsWith("@icesi.edu.co")) {
            throw new BusinessException("Debes usar una cuenta institucional @icesi.edu.co.");
        }
    }
}
