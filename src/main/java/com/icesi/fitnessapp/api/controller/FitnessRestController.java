package com.icesi.fitnessapp.api.controller;

import com.icesi.fitnessapp.api.websocket.ActivityNotificationService;
import com.icesi.fitnessapp.entity.Asignacion;
import com.icesi.fitnessapp.entity.DetalleProgreso;
import com.icesi.fitnessapp.entity.Ejercicio;
import com.icesi.fitnessapp.entity.Evento;
import com.icesi.fitnessapp.entity.Notificacion;
import com.icesi.fitnessapp.entity.Recomendacion;
import com.icesi.fitnessapp.entity.RegistroProgreso;
import com.icesi.fitnessapp.entity.Rutina;
import com.icesi.fitnessapp.entity.RutinaEjercicio;
import com.icesi.fitnessapp.entity.Usuario;
import com.icesi.fitnessapp.exception.BusinessException;
import com.icesi.fitnessapp.exception.ResourceNotFoundException;
import com.icesi.fitnessapp.repository.AsignacionRepository;
import com.icesi.fitnessapp.repository.EjercicioRepository;
import com.icesi.fitnessapp.repository.EventoRepository;
import com.icesi.fitnessapp.repository.NotificacionRepository;
import com.icesi.fitnessapp.repository.RecomendacionRepository;
import com.icesi.fitnessapp.repository.RegistroProgresoRepository;
import com.icesi.fitnessapp.repository.RutinaRepository;
import com.icesi.fitnessapp.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/fitness")
@RequiredArgsConstructor
@Tag(name = "Fitness", description = "Rutinas, progreso, eventos, entrenadores y reportes")
@SecurityRequirement(name = "bearerAuth")
public class FitnessRestController {

    private final EjercicioRepository ejercicioRepository;
    private final RutinaRepository rutinaRepository;
    private final RegistroProgresoRepository progresoRepository;
    private final EventoRepository eventoRepository;
    private final AsignacionRepository asignacionRepository;
    private final RecomendacionRepository recomendacionRepository;
    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ActivityNotificationService notificationService;

    @GetMapping("/ejercicios")
    public List<EjercicioResponse> ejercicios(@RequestParam(required = false) String tipo) {
        List<Ejercicio> ejercicios = tipo == null || tipo.isBlank()
                ? ejercicioRepository.findAll()
                : ejercicioRepository.findByTipo(tipo);
        return ejercicios.stream()
                .sorted(Comparator.comparing(Ejercicio::getNombre))
                .map(this::toEjercicioResponse)
                .toList();
    }

    @PostMapping("/ejercicios")
    public EjercicioResponse crearEjercicio(@Valid @RequestBody EjercicioRequest request,
                                            Authentication authentication) {
        Usuario actual = currentUser(authentication);
        validateEjercicioRequest(request);
        boolean puedeCrearPredefinido = hasAnyRole(authentication, "ADMIN", "ENTRENADOR");
        Ejercicio ejercicio = Ejercicio.builder()
                .nombre(request.nombre())
                .tipo(request.tipo())
                .descripcion(request.descripcion())
                .duracionMinutos(request.duracionMinutos())
                .dificultad(request.dificultad())
                .urlVideo(request.urlVideo())
                .esPredefinido(puedeCrearPredefinido && Boolean.TRUE.equals(request.esPredefinido()))
                .creadoPor(actual.getIdUsuario())
                .build();
        return toEjercicioResponse(ejercicioRepository.save(ejercicio));
    }

    @PutMapping("/ejercicios/{id}")
    public EjercicioResponse actualizarEjercicio(@PathVariable Long id,
                                                 @Valid @RequestBody EjercicioRequest request,
                                                 Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Ejercicio ejercicio = ejercicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ejercicio no encontrado con id: " + id));
        if (!canManageEjercicio(authentication, actual, ejercicio)) {
            throw new BusinessException("No tienes permiso para editar este ejercicio.");
        }
        validateEjercicioRequest(request);
        ejercicio.setNombre(request.nombre());
        ejercicio.setTipo(request.tipo());
        ejercicio.setDescripcion(request.descripcion());
        ejercicio.setDuracionMinutos(request.duracionMinutos());
        ejercicio.setDificultad(request.dificultad());
        ejercicio.setUrlVideo(request.urlVideo());
        if (hasAnyRole(authentication, "ADMIN", "ENTRENADOR")) {
            ejercicio.setEsPredefinido(Boolean.TRUE.equals(request.esPredefinido()));
        }
        return toEjercicioResponse(ejercicioRepository.save(ejercicio));
    }

    @DeleteMapping("/ejercicios/{id}")
    public ResponseEntity<Void> eliminarEjercicio(@PathVariable Long id, Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Ejercicio ejercicio = ejercicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ejercicio no encontrado con id: " + id));
        if (!canManageEjercicio(authentication, actual, ejercicio)) {
            throw new BusinessException("No tienes permiso para eliminar este ejercicio.");
        }
        ejercicioRepository.delete(ejercicio);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rutinas")
    @Transactional(readOnly = true)
    public List<RutinaResponse> rutinas(Authentication authentication) {
        Usuario actual = currentUser(authentication);
        List<Rutina> rutinas;
        if (hasAnyRole(authentication, "ADMIN")) {
            rutinas = rutinaRepository.findAll();
        } else if (hasAnyRole(authentication, "ENTRENADOR")) {
            List<Long> assignedUserIds = asignacionRepository.findByEntrenador_IdUsuario(actual.getIdUsuario())
                    .stream()
                    .map(a -> a.getUsuario().getIdUsuario())
                    .toList();
            rutinas = assignedUserIds.isEmpty()
                    ? List.of()
                    : rutinaRepository.findByUsuario_IdUsuarioIn(assignedUserIds);
        } else {
            rutinas = rutinaRepository.findByUsuario_IdUsuario(actual.getIdUsuario());
        }
        return rutinas.stream()
                .sorted(Comparator.comparing(Rutina::getFechaCreacion,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toRutinaResponse)
                .toList();
    }

    @GetMapping("/rutinas/plantillas")
    @Transactional(readOnly = true)
    public List<RutinaResponse> plantillas() {
        return rutinaRepository.findByEsPlantillaTrue().stream()
                .map(this::toRutinaResponse)
                .toList();
    }

    @PostMapping("/rutinas")
    @Transactional
    public RutinaResponse crearRutina(@Valid @RequestBody RutinaRequest request,
                                      Authentication authentication) {
        Usuario actual = currentUser(authentication);
        validateRutinaRequest(request);
        Usuario usuario = resolveRoutineOwner(request.idUsuario(), actual, authentication);
        Usuario entrenador = resolveTrainer(request.idEntrenador(), actual, authentication);
        boolean esPlantilla = Boolean.TRUE.equals(request.esPlantilla())
                && hasAnyRole(authentication, "ADMIN", "ENTRENADOR");

        Rutina rutina = Rutina.builder()
                .usuario(usuario)
                .entrenador(entrenador)
                .nombre(request.nombre())
                .descripcion(request.descripcion())
                .fechaCreacion(LocalDate.now())
                .esPlantilla(esPlantilla)
                .build();
        applyRutinaEjercicios(rutina, request.ejercicios());
        Rutina saved = rutinaRepository.save(rutina);
        if (entrenador != null && !Objects.equals(entrenador.getIdUsuario(), usuario.getIdUsuario())) {
            persistUserNotification(usuario, "RUTINA",
                    "Tu entrenador publico una rutina para ti: " + saved.getNombre(), saved.getIdRutina());
            notificationService.sendToUser(
                    usuario.getEmail(),
                    "RUTINA",
                    "Tu entrenador publico una rutina para ti: " + saved.getNombre());
        } else if (Boolean.TRUE.equals(saved.getEsPlantilla())) {
            persistAllUserNotifications("RUTINA",
                    "Nueva rutina prediseñada disponible: " + saved.getNombre(), saved.getIdRutina());
            notificationService.broadcast("RUTINA", "Nueva rutina prediseñada disponible: " + saved.getNombre());
        }
        return toRutinaResponse(saved);
    }

    @PutMapping("/rutinas/{id}")
    @Transactional
    public RutinaResponse actualizarRutina(@PathVariable Long id,
                                           @Valid @RequestBody RutinaRequest request,
                                           Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Rutina rutina = rutinaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rutina no encontrada con id: " + id));
        if (!canAccessUser(authentication, actual, rutina.getUsuario().getIdUsuario())) {
            throw new BusinessException("No tienes permiso para editar esta rutina.");
        }
        validateRutinaRequest(request);
        rutina.setNombre(request.nombre());
        rutina.setDescripcion(request.descripcion());
        if (hasAnyRole(authentication, "ADMIN", "ENTRENADOR")) {
            rutina.setEsPlantilla(Boolean.TRUE.equals(request.esPlantilla()));
        }
        rutina.getRutinaEjercicios().clear();
        applyRutinaEjercicios(rutina, request.ejercicios());
        return toRutinaResponse(rutinaRepository.save(rutina));
    }

    @DeleteMapping("/rutinas/{id}")
    public ResponseEntity<Void> eliminarRutina(@PathVariable Long id, Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Rutina rutina = rutinaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rutina no encontrada con id: " + id));
        if (!canAccessUser(authentication, actual, rutina.getUsuario().getIdUsuario())) {
            throw new BusinessException("No tienes permiso para eliminar esta rutina.");
        }
        rutinaRepository.delete(rutina);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/rutinas/{id}/adoptar")
    @Transactional
    public RutinaResponse adoptarPlantilla(@PathVariable Long id, Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Rutina plantilla = rutinaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plantilla no encontrada con id: " + id));
        if (!Boolean.TRUE.equals(plantilla.getEsPlantilla())) {
            throw new BusinessException("La rutina seleccionada no es una plantilla.");
        }
        requireRole(authentication, "USUARIO");
        Rutina copia = Rutina.builder()
                .usuario(actual)
                .entrenador(plantilla.getEntrenador())
                .nombre(plantilla.getNombre() + " (adoptada)")
                .descripcion(plantilla.getDescripcion())
                .fechaCreacion(LocalDate.now())
                .esPlantilla(false)
                .build();
        plantilla.getRutinaEjercicios().forEach(item -> copia.getRutinaEjercicios().add(
                RutinaEjercicio.builder()
                        .rutina(copia)
                        .ejercicio(item.getEjercicio())
                        .orden(item.getOrden())
                        .series(item.getSeries())
                        .repeticiones(item.getRepeticiones())
                        .duracionSegundos(item.getDuracionSegundos())
                        .notas(item.getNotas())
                        .build()));
        return toRutinaResponse(rutinaRepository.save(copia));
    }

    @GetMapping("/progreso")
    @Transactional(readOnly = true)
    public List<ProgresoResponse> progreso(@RequestParam(required = false) Long usuarioId,
                                           Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Long targetUserId = usuarioId == null ? actual.getIdUsuario() : usuarioId;
        if (!canAccessUser(authentication, actual, targetUserId)) {
            throw new BusinessException("No tienes permiso para consultar este progreso.");
        }
        return progresoRepository.findByUsuario_IdUsuario(targetUserId).stream()
                .sorted(Comparator.comparing(RegistroProgreso::getFecha).reversed())
                .map(this::toProgresoResponse)
                .toList();
    }

    @PostMapping("/progreso")
    @Transactional
    public ProgresoResponse registrarProgreso(@Valid @RequestBody ProgresoRequest request,
                                             Authentication authentication) {
        Usuario actual = currentUser(authentication);
        requireRole(authentication, "USUARIO");
        validateProgresoRequest(request);
        Rutina rutina = rutinaRepository.findById(request.idRutina())
                .orElseThrow(() -> new ResourceNotFoundException("Rutina no encontrada con id: " + request.idRutina()));
        if (!Objects.equals(actual.getIdUsuario(), rutina.getUsuario().getIdUsuario())) {
            throw new BusinessException("Solo puedes registrar progreso sobre tus propias rutinas.");
        }
        RegistroProgreso progreso = RegistroProgreso.builder()
                .usuario(rutina.getUsuario())
                .rutina(rutina)
                .fecha(request.fecha() == null ? LocalDate.now() : request.fecha())
                .nivelEsfuerzo(request.nivelEsfuerzo())
                .minutosCompletados(request.minutosCompletados())
                .notas(request.notas())
                .build();
        if (request.detalles() != null) {
            request.detalles().forEach(detalle -> {
                Ejercicio ejercicio = ejercicioRepository.findById(detalle.idEjercicio())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Ejercicio no encontrado con id: " + detalle.idEjercicio()));
                progreso.getDetalles().add(DetalleProgreso.builder()
                        .registroProgreso(progreso)
                        .ejercicio(ejercicio)
                        .seriesRealizadas(detalle.seriesRealizadas())
                        .repeticionesRealizadas(detalle.repeticionesRealizadas())
                        .duracionRealizadaSeg(detalle.duracionRealizadaSeg())
                        .build());
            });
        }
        RegistroProgreso saved = progresoRepository.save(progreso);
        asignacionRepository.findByUsuario_IdUsuario(rutina.getUsuario().getIdUsuario())
                .forEach(a -> {
                    String mensaje = rutina.getUsuario().getNombre() + " " + rutina.getUsuario().getApellido()
                            + " registro progreso en " + rutina.getNombre();
                    persistUserNotification(a.getEntrenador(), "PROGRESO", mensaje, saved.getIdRegistro());
                    notificationService.sendToUser(a.getEntrenador().getEmail(), "PROGRESO", mensaje);
                });
        return toProgresoResponse(saved);
    }

    @GetMapping("/progreso/estadisticas")
    @Transactional(readOnly = true)
    public StatsResponse estadisticas(@RequestParam(required = false) Long usuarioId,
                                      @RequestParam(defaultValue = "monthly") String periodo,
                                      Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Long targetUserId = usuarioId == null ? actual.getIdUsuario() : usuarioId;
        if (!canAccessUser(authentication, actual, targetUserId)) {
            throw new BusinessException("No tienes permiso para consultar estas estadisticas.");
        }
        LocalDate hasta = LocalDate.now();
        LocalDate desde = "weekly".equalsIgnoreCase(periodo) ? hasta.minusDays(6) : hasta.minusDays(29);
        List<RegistroProgreso> registros = progresoRepository
                .findByUsuario_IdUsuarioAndFechaBetween(targetUserId, desde, hasta);
        int minutos = registros.stream().map(RegistroProgreso::getMinutosCompletados)
                .filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
        double esfuerzo = registros.stream().map(RegistroProgreso::getNivelEsfuerzo)
                .filter(Objects::nonNull).mapToInt(Integer::intValue).average().orElse(0);
        Map<LocalDate, Integer> minutosPorDia = new LinkedHashMap<>();
        for (LocalDate d = desde; !d.isAfter(hasta); d = d.plusDays(1)) {
            minutosPorDia.put(d, 0);
        }
        registros.forEach(r -> minutosPorDia.merge(
                r.getFecha(),
                r.getMinutosCompletados() == null ? 0 : r.getMinutosCompletados(),
                Integer::sum));
        return new StatsResponse(
                periodo,
                registros.size(),
                minutos,
                Math.round(esfuerzo * 10.0) / 10.0,
                minutosPorDia.entrySet().stream()
                        .map(e -> new StatsPoint(e.getKey(), e.getValue()))
                        .toList());
    }

    @GetMapping("/eventos")
    public List<EventoResponse> eventos() {
        return eventoRepository.findAll().stream()
                .sorted(Comparator.comparing(Evento::getFechaInicio,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toEventoResponse)
                .toList();
    }

    @PostMapping("/eventos")
    public EventoResponse crearEvento(@Valid @RequestBody EventoRequest request,
                                      Authentication authentication) {
        requireRole(authentication, "ADMIN", "ENTRENADOR");
        validateEventoRequest(request);
        Usuario actual = currentUser(authentication);
        Evento evento = Evento.builder()
                .nombre(request.nombre())
                .descripcion(request.descripcion())
                .lugar(request.lugar())
                .fechaInicio(request.fechaInicio())
                .fechaFin(request.fechaFin())
                .capacidadMax(request.capacidadMax())
                .creadoPor(actual.getIdUsuario())
                .build();
        Evento saved = eventoRepository.save(evento);
        persistAllUserNotifications("EVENTO", "Nuevo evento o espacio disponible: " + saved.getNombre(),
                saved.getIdEvento());
        notificationService.broadcast("EVENTO", "Nuevo evento o espacio disponible: " + saved.getNombre());
        return toEventoResponse(saved);
    }

    @PutMapping("/eventos/{id}")
    public EventoResponse actualizarEvento(@PathVariable Long id,
                                           @Valid @RequestBody EventoRequest request,
                                           Authentication authentication) {
        requireRole(authentication, "ADMIN", "ENTRENADOR");
        validateEventoRequest(request);
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento no encontrado con id: " + id));
        evento.setNombre(request.nombre());
        evento.setDescripcion(request.descripcion());
        evento.setLugar(request.lugar());
        evento.setFechaInicio(request.fechaInicio());
        evento.setFechaFin(request.fechaFin());
        evento.setCapacidadMax(request.capacidadMax());
        Evento saved = eventoRepository.save(evento);
        persistAllUserNotifications("EVENTO", "Evento actualizado: " + saved.getNombre(), saved.getIdEvento());
        notificationService.broadcast("EVENTO", "Evento actualizado: " + saved.getNombre());
        return toEventoResponse(saved);
    }

    @DeleteMapping("/eventos/{id}")
    public ResponseEntity<Void> eliminarEvento(@PathVariable Long id, Authentication authentication) {
        requireRole(authentication, "ADMIN", "ENTRENADOR");
        eventoRepository.deleteById(id);
        persistAllUserNotifications("EVENTO", "Evento eliminado (id=" + id + ")", id);
        notificationService.broadcast("EVENTO", "Evento eliminado (id=" + id + ")");
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/entrenador/asignados")
    @Transactional(readOnly = true)
    public List<UsuarioAsignadoResponse> usuariosAsignados(Authentication authentication) {
        Usuario actual = currentUser(authentication);
        requireRole(authentication, "ADMIN", "ENTRENADOR");
        List<Asignacion> asignaciones = hasAnyRole(authentication, "ADMIN")
                ? asignacionRepository.findAll()
                : asignacionRepository.findByEntrenador_IdUsuario(actual.getIdUsuario());
        return asignaciones.stream()
                .map(a -> new UsuarioAsignadoResponse(
                        a.getIdAsignacion(),
                        a.getUsuario().getIdUsuario(),
                        a.getUsuario().getNombre(),
                        a.getUsuario().getApellido(),
                        a.getUsuario().getEmail(),
                        a.getEntrenador().getIdUsuario(),
                        a.getEntrenador().getNombre() + " " + a.getEntrenador().getApellido()))
                .toList();
    }

    @PostMapping("/entrenador/recomendaciones")
    public RecomendacionResponse crearRecomendacion(@Valid @RequestBody RecomendacionRequest request,
                                                    Authentication authentication) {
        Usuario entrenador = currentUser(authentication);
        requireRole(authentication, "ADMIN", "ENTRENADOR");
        if (!hasAnyRole(authentication, "ADMIN")
                && !asignacionRepository.existsByEntrenador_IdUsuarioAndUsuario_IdUsuario(
                        entrenador.getIdUsuario(), request.idUsuario())) {
            throw new BusinessException("Solo puedes recomendar a usuarios asignados.");
        }
        Usuario usuario = usuarioRepository.findById(request.idUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + request.idUsuario()));
        Recomendacion recomendacion = recomendacionRepository.save(Recomendacion.builder()
                .entrenador(entrenador)
                .usuario(usuario)
                .contenido(request.contenido())
                .fechaHora(LocalDateTime.now())
                .activa(true)
                .build());
        persistUserNotification(
                usuario,
                "RECOMENDACION",
                "Nueva recomendacion de " + entrenador.getNombre() + " " + entrenador.getApellido()
                        + ": " + request.contenido(),
                recomendacion.getIdRecomendacion());
        notificationService.sendToUser(
                usuario.getEmail(),
                "RECOMENDACION",
                "Nueva recomendacion de " + entrenador.getNombre() + " " + entrenador.getApellido()
                        + ": " + request.contenido());
        return toRecomendacionResponse(recomendacion);
    }

    @GetMapping("/recomendaciones")
    @Transactional(readOnly = true)
    public List<RecomendacionResponse> recomendaciones(@RequestParam(required = false) Long usuarioId,
                                                       Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Long targetUserId = usuarioId == null ? actual.getIdUsuario() : usuarioId;
        if (!canAccessUser(authentication, actual, targetUserId)) {
            throw new BusinessException("No tienes permiso para consultar estas recomendaciones.");
        }
        return recomendacionRepository.findByUsuario_IdUsuario(targetUserId).stream()
                .sorted(Comparator.comparing(Recomendacion::getFechaHora,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toRecomendacionResponse)
                .toList();
    }

    @GetMapping("/notificaciones")
    @Transactional(readOnly = true)
    public List<NotificacionResponse> notificaciones(Authentication authentication) {
        Usuario actual = currentUser(authentication);
        return notificacionRepository.findByUsuario_IdUsuarioOrderByFechaHoraDesc(actual.getIdUsuario()).stream()
                .map(this::toNotificacionResponse)
                .toList();
    }

    @PutMapping("/notificaciones/{id}/leer")
    public NotificacionResponse marcarNotificacionLeida(@PathVariable Long id, Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Notificacion notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notificacion no encontrada con id: " + id));
        if (!Objects.equals(notificacion.getUsuario().getIdUsuario(), actual.getIdUsuario())) {
            throw new BusinessException("No tienes permiso para actualizar esta notificacion.");
        }
        notificacion.setLeida(true);
        return toNotificacionResponse(notificacionRepository.save(notificacion));
    }

    @PostMapping("/admin/asignaciones")
    public UsuarioAsignadoResponse asignarEntrenador(@Valid @RequestBody AsignacionRequest request,
                                                     Authentication authentication) {
        requireRole(authentication, "ADMIN");
        if (asignacionRepository.existsByEntrenador_IdUsuarioAndUsuario_IdUsuario(
                request.idEntrenador(), request.idUsuario())) {
            throw new BusinessException("La asignacion ya existe.");
        }
        Usuario entrenador = usuarioRepository.findById(request.idEntrenador())
                .orElseThrow(() -> new ResourceNotFoundException("Entrenador no encontrado."));
        Usuario usuario = usuarioRepository.findById(request.idUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));
        if (entrenador.getRole() == null || !"ENTRENADOR".equals(entrenador.getRole().getName())) {
            throw new BusinessException("El usuario seleccionado como entrenador no tiene rol ENTRENADOR.");
        }
        if (usuario.getRole() == null || !"USUARIO".equals(usuario.getRole().getName())) {
            throw new BusinessException("El usuario asignado debe tener rol USUARIO.");
        }
        Asignacion saved = asignacionRepository.save(Asignacion.builder()
                .entrenador(entrenador)
                .usuario(usuario)
                .fechaAsignacion(LocalDate.now())
                .build());
        persistUserNotification(usuario, "ASIGNACION",
                "Tienes entrenador asignado: " + entrenador.getNombre() + " " + entrenador.getApellido(),
                saved.getIdAsignacion());
        notificationService.sendToUser(
                usuario.getEmail(),
                "ASIGNACION",
                "Tienes entrenador asignado: " + entrenador.getNombre() + " " + entrenador.getApellido());
        return new UsuarioAsignadoResponse(
                saved.getIdAsignacion(),
                saved.getUsuario().getIdUsuario(),
                saved.getUsuario().getNombre(),
                saved.getUsuario().getApellido(),
                saved.getUsuario().getEmail(),
                saved.getEntrenador().getIdUsuario(),
                saved.getEntrenador().getNombre() + " " + saved.getEntrenador().getApellido());
    }

    @DeleteMapping("/admin/asignaciones/{id}")
    public ResponseEntity<Void> eliminarAsignacion(@PathVariable Long id, Authentication authentication) {
        requireRole(authentication, "ADMIN");
        Asignacion asignacion = asignacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Asignacion no encontrada con id: " + id));
        asignacionRepository.delete(asignacion);
        persistUserNotification(asignacion.getUsuario(), "ASIGNACION",
                "Tu asignacion de entrenador fue actualizada.", id);
        notificationService.sendToUser(
                asignacion.getUsuario().getEmail(),
                "ASIGNACION",
                "Tu asignacion de entrenador fue actualizada.");
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reportes/progreso.pdf")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> reportePdf(@RequestParam(required = false) Long usuarioId,
                                             Authentication authentication) {
        Usuario actual = currentUser(authentication);
        Long targetUserId = usuarioId == null ? actual.getIdUsuario() : usuarioId;
        if (!canAccessUser(authentication, actual, targetUserId)) {
            throw new BusinessException("No tienes permiso para descargar este reporte.");
        }
        Usuario usuario = usuarioRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));
        List<RegistroProgreso> registros = progresoRepository.findByUsuario_IdUsuario(targetUserId);
        byte[] pdf = buildSimplePdf(usuario, registros);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("reporte-progreso-" + usuario.getIdUsuario() + ".pdf")
                .build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    private Usuario currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BusinessException("Usuario autenticado requerido.");
        }
        return usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado no encontrado."));
    }

    private boolean hasAnyRole(Authentication authentication, String... roles) {
        if (authentication == null) {
            return false;
        }
        for (String role : roles) {
            boolean found = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
            if (found) {
                return true;
            }
        }
        return false;
    }

    private void requireRole(Authentication authentication, String... roles) {
        if (!hasAnyRole(authentication, roles)) {
            throw new BusinessException("Rol no autorizado para esta operacion.");
        }
    }

    private void validateEjercicioRequest(EjercicioRequest request) {
        if (request.duracionMinutos() == null || request.duracionMinutos() <= 0) {
            throw new BusinessException("La duracion del ejercicio debe ser mayor a cero.");
        }
        if (request.tipo() == null
                || List.of("cardio", "fuerza", "movilidad").stream().noneMatch(request.tipo()::equalsIgnoreCase)) {
            throw new BusinessException("El tipo de ejercicio debe ser cardio, fuerza o movilidad.");
        }
    }

    private void validateRutinaRequest(RutinaRequest request) {
        if (request.ejercicios() == null || request.ejercicios().isEmpty()) {
            throw new BusinessException("La rutina debe tener al menos un ejercicio.");
        }
        for (RutinaEjercicioRequest item : request.ejercicios()) {
            if ((item.series() != null && item.series() < 0)
                    || (item.repeticiones() != null && item.repeticiones() < 0)
                    || (item.duracionSegundos() != null && item.duracionSegundos() < 0)) {
                throw new BusinessException("Los valores del plan de rutina no pueden ser negativos.");
            }
        }
    }

    private void validateProgresoRequest(ProgresoRequest request) {
        if (request.nivelEsfuerzo() == null || request.nivelEsfuerzo() < 1 || request.nivelEsfuerzo() > 10) {
            throw new BusinessException("El nivel de esfuerzo debe estar entre 1 y 10.");
        }
        if (request.minutosCompletados() == null || request.minutosCompletados() < 0) {
            throw new BusinessException("Los minutos completados no pueden ser negativos.");
        }
        if (request.detalles() != null) {
            for (DetalleProgresoRequest detalle : request.detalles()) {
                if ((detalle.seriesRealizadas() != null && detalle.seriesRealizadas() < 0)
                        || (detalle.repeticionesRealizadas() != null && detalle.repeticionesRealizadas() < 0)
                        || (detalle.duracionRealizadaSeg() != null && detalle.duracionRealizadaSeg() < 0)) {
                    throw new BusinessException("Los valores del detalle de progreso no pueden ser negativos.");
                }
            }
        }
    }

    private void validateEventoRequest(EventoRequest request) {
        if (request.fechaInicio() == null || request.fechaFin() == null) {
            throw new BusinessException("El evento debe tener fecha de inicio y fin.");
        }
        if (!request.fechaFin().isAfter(request.fechaInicio())) {
            throw new BusinessException("La fecha de fin debe ser posterior a la fecha de inicio.");
        }
        if (request.capacidadMax() == null || request.capacidadMax() <= 0) {
            throw new BusinessException("La capacidad maxima debe ser mayor a cero.");
        }
    }

    private void persistUserNotification(Usuario usuario, String tipo, String mensaje, Long referenciaId) {
        notificacionRepository.save(Notificacion.builder()
                .usuario(usuario)
                .tipo(tipo)
                .mensaje(mensaje)
                .fechaHora(LocalDateTime.now())
                .leida(false)
                .referenciaId(referenciaId)
                .build());
    }

    private void persistAllUserNotifications(String tipo, String mensaje, Long referenciaId) {
        usuarioRepository.findByRole_Name("USUARIO")
                .forEach(usuario -> persistUserNotification(usuario, tipo, mensaje, referenciaId));
    }

    private boolean canAccessUser(Authentication authentication, Usuario actual, Long targetUserId) {
        if (Objects.equals(actual.getIdUsuario(), targetUserId) || hasAnyRole(authentication, "ADMIN")) {
            return true;
        }
        return hasAnyRole(authentication, "ENTRENADOR")
                && asignacionRepository.existsByEntrenador_IdUsuarioAndUsuario_IdUsuario(
                        actual.getIdUsuario(), targetUserId);
    }

    private boolean canManageEjercicio(Authentication authentication, Usuario actual, Ejercicio ejercicio) {
        return hasAnyRole(authentication, "ADMIN", "ENTRENADOR")
                || Objects.equals(actual.getIdUsuario(), ejercicio.getCreadoPor());
    }

    private Usuario resolveRoutineOwner(Long requestUserId, Usuario actual, Authentication authentication) {
        if (requestUserId == null || !hasAnyRole(authentication, "ADMIN", "ENTRENADOR")) {
            return actual;
        }
        if (!canAccessUser(authentication, actual, requestUserId)) {
            throw new BusinessException("No puedes crear rutinas para este usuario.");
        }
        return usuarioRepository.findById(requestUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + requestUserId));
    }

    private Usuario resolveTrainer(Long requestTrainerId, Usuario actual, Authentication authentication) {
        if (requestTrainerId != null && hasAnyRole(authentication, "ADMIN")) {
            return usuarioRepository.findById(requestTrainerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Entrenador no encontrado."));
        }
        return hasAnyRole(authentication, "ENTRENADOR") ? actual : null;
    }

    private void applyRutinaEjercicios(Rutina rutina, List<RutinaEjercicioRequest> items) {
        if (items == null) {
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            RutinaEjercicioRequest item = items.get(i);
            Ejercicio ejercicio = ejercicioRepository.findById(item.idEjercicio())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Ejercicio no encontrado con id: " + item.idEjercicio()));
            rutina.getRutinaEjercicios().add(RutinaEjercicio.builder()
                    .rutina(rutina)
                    .ejercicio(ejercicio)
                    .orden(item.orden() == null ? i + 1 : item.orden())
                    .series(item.series())
                    .repeticiones(item.repeticiones())
                    .duracionSegundos(item.duracionSegundos())
                    .notas(item.notas())
                    .build());
        }
    }

    private EjercicioResponse toEjercicioResponse(Ejercicio e) {
        return new EjercicioResponse(
                e.getIdEjercicio(),
                e.getNombre(),
                e.getTipo(),
                e.getDescripcion(),
                e.getDuracionMinutos(),
                e.getDificultad(),
                e.getUrlVideo(),
                Boolean.TRUE.equals(e.getEsPredefinido()),
                e.getCreadoPor());
    }

    private RutinaResponse toRutinaResponse(Rutina r) {
        return new RutinaResponse(
                r.getIdRutina(),
                r.getUsuario().getIdUsuario(),
                r.getUsuario().getNombre() + " " + r.getUsuario().getApellido(),
                r.getEntrenador() == null ? null : r.getEntrenador().getIdUsuario(),
                r.getEntrenador() == null ? null : r.getEntrenador().getNombre() + " " + r.getEntrenador().getApellido(),
                r.getNombre(),
                r.getDescripcion(),
                r.getFechaCreacion(),
                Boolean.TRUE.equals(r.getEsPlantilla()),
                r.getRutinaEjercicios().stream()
                        .sorted(Comparator.comparing(RutinaEjercicio::getOrden,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                        .map(item -> new RutinaEjercicioResponse(
                                item.getIdRutinaEjercicio(),
                                item.getEjercicio().getIdEjercicio(),
                                item.getEjercicio().getNombre(),
                                item.getOrden(),
                                item.getSeries(),
                                item.getRepeticiones(),
                                item.getDuracionSegundos(),
                                item.getNotas()))
                        .toList());
    }

    private ProgresoResponse toProgresoResponse(RegistroProgreso p) {
        return new ProgresoResponse(
                p.getIdRegistro(),
                p.getUsuario().getIdUsuario(),
                p.getRutina().getIdRutina(),
                p.getRutina().getNombre(),
                p.getFecha(),
                p.getNivelEsfuerzo(),
                p.getMinutosCompletados(),
                p.getNotas(),
                p.getDetalles().stream()
                        .map(d -> new DetalleProgresoResponse(
                                d.getEjercicio().getIdEjercicio(),
                                d.getEjercicio().getNombre(),
                                d.getSeriesRealizadas(),
                                d.getRepeticionesRealizadas(),
                                d.getDuracionRealizadaSeg()))
                        .toList());
    }

    private EventoResponse toEventoResponse(Evento e) {
        return new EventoResponse(
                e.getIdEvento(),
                e.getNombre(),
                e.getDescripcion(),
                e.getLugar(),
                e.getFechaInicio(),
                e.getFechaFin(),
                e.getCapacidadMax(),
                e.getCreadoPor());
    }

    private RecomendacionResponse toRecomendacionResponse(Recomendacion r) {
        return new RecomendacionResponse(
                r.getIdRecomendacion(),
                r.getEntrenador().getIdUsuario(),
                r.getEntrenador().getNombre() + " " + r.getEntrenador().getApellido(),
                r.getUsuario().getIdUsuario(),
                r.getContenido(),
                r.getFechaHora(),
                Boolean.TRUE.equals(r.getActiva()));
    }

    private NotificacionResponse toNotificacionResponse(Notificacion n) {
        return new NotificacionResponse(
                n.getIdNotificacion(),
                n.getTipo(),
                n.getMensaje(),
                n.getFechaHora(),
                Boolean.TRUE.equals(n.getLeida()),
                n.getReferenciaId());
    }

    private byte[] buildSimplePdf(Usuario usuario, List<RegistroProgreso> registros) {
        List<RegistroProgreso> ordered = registros.stream()
                .sorted(Comparator.comparing(RegistroProgreso::getFecha).reversed())
                .toList();
        int totalMinutos = registros.stream()
                .map(RegistroProgreso::getMinutosCompletados)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
        double esfuerzoPromedio = registros.stream()
                .map(RegistroProgreso::getNivelEsfuerzo)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
        StringBuilder content = new StringBuilder()
                .append("q 0.95 0.98 1 rg 36 666 540 86 re f Q ")
                .append("q 0.05 0.28 0.63 rg 36 748 540 4 re f Q ");
        appendPdfText(content, 50, 724, 22, "Reporte de progreso");
        appendPdfText(content, 50, 700, 11, "Fitness Icesi - generado "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        appendPdfText(content, 50, 650, 12, "Usuario: " + usuario.getNombre() + " " + usuario.getApellido());
        appendPdfText(content, 50, 632, 12, "Email: " + usuario.getEmail());
        appendPdfText(content, 50, 602, 12, "Registros: " + registros.size());
        appendPdfText(content, 50, 584, 12, "Minutos acumulados: " + totalMinutos);
        appendPdfText(content, 50, 566, 12,
                "Esfuerzo promedio: " + Math.round(esfuerzoPromedio * 10.0) / 10.0 + "/10");
        appendPdfText(content, 50, 526, 14, "Historial reciente");
        appendPdfText(content, 50, 500, 10, "Fecha");
        appendPdfText(content, 140, 500, 10, "Rutina");
        appendPdfText(content, 390, 500, 10, "Minutos");
        appendPdfText(content, 470, 500, 10, "Esfuerzo");
        content.append("q 0.75 0.78 0.82 RG 50 490 m 545 490 l S Q ");
        int y = 470;
        for (RegistroProgreso registro : ordered.stream().limit(14).toList()) {
            appendPdfText(content, 50, y, 10, String.valueOf(registro.getFecha()));
            appendPdfText(content, 140, y, 10, truncate(registro.getRutina().getNombre(), 34));
            appendPdfText(content, 390, y, 10,
                    String.valueOf(registro.getMinutosCompletados() == null ? 0 : registro.getMinutosCompletados()));
            appendPdfText(content, 470, y, 10,
                    (registro.getNivelEsfuerzo() == null ? 0 : registro.getNivelEsfuerzo()) + "/10");
            y -= 22;
        }
        if (ordered.isEmpty()) {
            appendPdfText(content, 50, 470, 11, "Aun no hay registros de progreso para este usuario.");
        }
        byte[] stream = content.toString().getBytes(StandardCharsets.ISO_8859_1);
        List<String> objects = List.of(
                "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n",
                "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n",
                "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n",
                "4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n",
                "5 0 obj << /Length " + stream.length + " >> stream\n"
                        + new String(stream, StandardCharsets.ISO_8859_1)
                        + "\nendstream endobj\n"
        );

        StringBuilder pdf = new StringBuilder("%PDF-1.4\n");
        List<Integer> offsets = new ArrayList<>();
        for (String object : objects) {
            offsets.add(pdf.toString().getBytes(StandardCharsets.ISO_8859_1).length);
            pdf.append(object);
        }
        int xref = pdf.toString().getBytes(StandardCharsets.ISO_8859_1).length;
        pdf.append("xref\n0 6\n0000000000 65535 f \n");
        for (Integer offset : offsets) {
            pdf.append(String.format("%010d 00000 n \n", offset));
        }
        pdf.append("trailer << /Size 6 /Root 1 0 R >>\nstartxref\n")
                .append(xref)
                .append("\n%%EOF");
        return pdf.toString().getBytes(StandardCharsets.ISO_8859_1);
    }

    private void appendPdfText(StringBuilder content, int x, int y, int size, String text) {
        content.append("BT /F1 ").append(size).append(" Tf ")
                .append(x).append(" ").append(y).append(" Td (")
                .append(escapePdfText(text))
                .append(") Tj ET ");
    }

    private String escapePdfText(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replaceAll("[^\\x20-\\x7E]", "?");
    }

    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text == null ? "" : text;
        }
        return text.substring(0, Math.max(0, maxLength - 3)) + "...";
    }

    public record EjercicioRequest(
            @NotBlank String nombre,
            String tipo,
            String descripcion,
            Integer duracionMinutos,
            String dificultad,
            String urlVideo,
            Boolean esPredefinido) {
    }

    public record EjercicioResponse(
            Long idEjercicio,
            String nombre,
            String tipo,
            String descripcion,
            Integer duracionMinutos,
            String dificultad,
            String urlVideo,
            Boolean esPredefinido,
            Long creadoPor) {
    }

    public record RutinaRequest(
            Long idUsuario,
            Long idEntrenador,
            @NotBlank String nombre,
            String descripcion,
            Boolean esPlantilla,
            List<RutinaEjercicioRequest> ejercicios) {
    }

    public record RutinaEjercicioRequest(
            @NotNull Long idEjercicio,
            Integer orden,
            Integer series,
            Integer repeticiones,
            Integer duracionSegundos,
            String notas) {
    }

    public record RutinaResponse(
            Long idRutina,
            Long idUsuario,
            String usuarioNombre,
            Long idEntrenador,
            String entrenadorNombre,
            String nombre,
            String descripcion,
            LocalDate fechaCreacion,
            Boolean esPlantilla,
            List<RutinaEjercicioResponse> ejercicios) {
    }

    public record RutinaEjercicioResponse(
            Long idRutinaEjercicio,
            Long idEjercicio,
            String ejercicioNombre,
            Integer orden,
            Integer series,
            Integer repeticiones,
            Integer duracionSegundos,
            String notas) {
    }

    public record ProgresoRequest(
            @NotNull Long idRutina,
            LocalDate fecha,
            Integer nivelEsfuerzo,
            Integer minutosCompletados,
            String notas,
            List<DetalleProgresoRequest> detalles) {
    }

    public record DetalleProgresoRequest(
            @NotNull Long idEjercicio,
            Integer seriesRealizadas,
            Integer repeticionesRealizadas,
            Integer duracionRealizadaSeg) {
    }

    public record ProgresoResponse(
            Long idRegistro,
            Long idUsuario,
            Long idRutina,
            String rutinaNombre,
            LocalDate fecha,
            Integer nivelEsfuerzo,
            Integer minutosCompletados,
            String notas,
            List<DetalleProgresoResponse> detalles) {
    }

    public record DetalleProgresoResponse(
            Long idEjercicio,
            String ejercicioNombre,
            Integer seriesRealizadas,
            Integer repeticionesRealizadas,
            Integer duracionRealizadaSeg) {
    }

    public record StatsResponse(
            String periodo,
            Integer sesiones,
            Integer minutos,
            Double esfuerzoPromedio,
            List<StatsPoint> puntos) {
    }

    public record StatsPoint(LocalDate fecha, Integer minutos) {
    }

    public record EventoRequest(
            @NotBlank String nombre,
            String descripcion,
            String lugar,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            Integer capacidadMax) {
    }

    public record EventoResponse(
            Long idEvento,
            String nombre,
            String descripcion,
            String lugar,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            Integer capacidadMax,
            Long creadoPor) {
    }

    public record UsuarioAsignadoResponse(
            Long idAsignacion,
            Long idUsuario,
            String nombre,
            String apellido,
            String email,
            Long idEntrenador,
            String entrenadorNombre) {
    }

    public record RecomendacionRequest(@NotNull Long idUsuario, @NotBlank String contenido) {
    }

    public record RecomendacionResponse(
            Long idRecomendacion,
            Long idEntrenador,
            String entrenadorNombre,
            Long idUsuario,
            String contenido,
            LocalDateTime fechaHora,
            Boolean activa) {
    }

    public record NotificacionResponse(
            Long idNotificacion,
            String tipo,
            String mensaje,
            LocalDateTime fechaHora,
            Boolean leida,
            Long referenciaId) {
    }

    public record AsignacionRequest(@NotNull Long idEntrenador, @NotNull Long idUsuario) {
    }
}
