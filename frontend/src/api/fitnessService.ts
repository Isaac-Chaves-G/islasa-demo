import api from './axiosClient'
import type {
  Ejercicio,
  EjercicioRequest,
  Evento,
  EventoRequest,
  Notificacion,
  Progreso,
  ProgresoRequest,
  Recomendacion,
  Rutina,
  RutinaRequest,
  StatsResponse,
  UsuarioAsignado,
} from '@/types'

export const fitnessService = {
  ejercicios: () => api.get<Ejercicio[]>('/api/fitness/ejercicios'),
  crearEjercicio: (data: EjercicioRequest) =>
    api.post<Ejercicio>('/api/fitness/ejercicios', data),
  actualizarEjercicio: (id: number, data: EjercicioRequest) =>
    api.put<Ejercicio>(`/api/fitness/ejercicios/${id}`, data),
  eliminarEjercicio: (id: number) => api.delete(`/api/fitness/ejercicios/${id}`),

  rutinas: () => api.get<Rutina[]>('/api/fitness/rutinas'),
  plantillas: () => api.get<Rutina[]>('/api/fitness/rutinas/plantillas'),
  crearRutina: (data: RutinaRequest) => api.post<Rutina>('/api/fitness/rutinas', data),
  actualizarRutina: (id: number, data: RutinaRequest) =>
    api.put<Rutina>(`/api/fitness/rutinas/${id}`, data),
  eliminarRutina: (id: number) => api.delete(`/api/fitness/rutinas/${id}`),
  adoptarPlantilla: (id: number) => api.post<Rutina>(`/api/fitness/rutinas/${id}/adoptar`),

  progreso: (usuarioId?: number) =>
    api.get<Progreso[]>('/api/fitness/progreso', { params: { usuarioId } }),
  registrarProgreso: (data: ProgresoRequest) =>
    api.post<Progreso>('/api/fitness/progreso', data),
  estadisticas: (periodo: 'weekly' | 'monthly', usuarioId?: number) =>
    api.get<StatsResponse>('/api/fitness/progreso/estadisticas', {
      params: { periodo, usuarioId },
    }),
  descargarReporte: (usuarioId?: number) =>
    api.get<Blob>('/api/fitness/reportes/progreso.pdf', {
      params: { usuarioId },
      responseType: 'blob',
    }),

  eventos: () => api.get<Evento[]>('/api/fitness/eventos'),
  crearEvento: (data: EventoRequest) => api.post<Evento>('/api/fitness/eventos', data),
  actualizarEvento: (id: number, data: EventoRequest) =>
    api.put<Evento>(`/api/fitness/eventos/${id}`, data),
  eliminarEvento: (id: number) => api.delete(`/api/fitness/eventos/${id}`),

  asignados: () => api.get<UsuarioAsignado[]>('/api/fitness/entrenador/asignados'),
  recomendar: (idUsuario: number, contenido: string) =>
    api.post<Recomendacion>('/api/fitness/entrenador/recomendaciones', {
      idUsuario,
      contenido,
    }),
  recomendaciones: (usuarioId?: number) =>
    api.get<Recomendacion[]>('/api/fitness/recomendaciones', {
      params: { usuarioId },
    }),
  notificaciones: () => api.get<Notificacion[]>('/api/fitness/notificaciones'),
  marcarNotificacionLeida: (id: number) =>
    api.put<Notificacion>(`/api/fitness/notificaciones/${id}/leer`),
  asignarEntrenador: (idEntrenador: number, idUsuario: number) =>
    api.post<UsuarioAsignado>('/api/fitness/admin/asignaciones', {
      idEntrenador,
      idUsuario,
    }),
  eliminarAsignacion: (idAsignacion: number) =>
    api.delete(`/api/fitness/admin/asignaciones/${idAsignacion}`),
}
