export type UserRole = 'ADMIN' | 'ENTRENADOR' | 'USUARIO' | 'SIN_ROL'

export interface LoginRequest {
  email: string
  password: string
}

export interface LoginResponse {
  token: string
  email: string
  roles: string[]
  issuedAt: string
  expiration: string
}

export interface Usuario {
  idUsuario: number
  nombre: string
  apellido: string
  email: string
  fechaRegistro: string
  roleName: string
}

export interface UsuarioRequest {
  nombre: string
  apellido: string
  email: string
  password: string
  roleId: number
}

export interface Role {
  idRole: number
  name: string
  description: string
  permissions: string[]
}

export interface RoleRequest {
  name: string
  description: string
  permissionIds: number[]
}

export interface Permission {
  idPermission: number
  name: string
  description: string
}

export interface PermissionRequest {
  name: string
  description: string
}

export interface ApiError {
  status?: number
  error?: string
  message?: string
  fieldErrors?: Record<string, string>
}

export interface ActivityMessage {
  type: string
  message: string
  timestamp: string
}

export interface Ejercicio {
  idEjercicio: number
  nombre: string
  tipo: 'cardio' | 'fuerza' | 'movilidad' | string
  descripcion: string
  duracionMinutos: number
  dificultad: string
  urlVideo: string | null
  esPredefinido: boolean
  creadoPor: number | null
}

export interface EjercicioRequest {
  nombre: string
  tipo: string
  descripcion: string
  duracionMinutos: number
  dificultad: string
  urlVideo: string
  esPredefinido: boolean
}

export interface RutinaEjercicio {
  idRutinaEjercicio: number
  idEjercicio: number
  ejercicioNombre: string
  orden: number
  series: number | null
  repeticiones: number | null
  duracionSegundos: number | null
  notas: string | null
}

export interface Rutina {
  idRutina: number
  idUsuario: number
  usuarioNombre: string
  idEntrenador: number | null
  entrenadorNombre: string | null
  nombre: string
  descripcion: string
  fechaCreacion: string
  esPlantilla: boolean
  ejercicios: RutinaEjercicio[]
}

export interface RutinaRequest {
  idUsuario?: number | null
  idEntrenador?: number | null
  nombre: string
  descripcion: string
  esPlantilla: boolean
  ejercicios: Array<{
    idEjercicio: number
    orden: number
    series: number
    repeticiones: number
    duracionSegundos: number
    notas: string
  }>
}

export interface Progreso {
  idRegistro: number
  idUsuario: number
  idRutina: number
  rutinaNombre: string
  fecha: string
  nivelEsfuerzo: number
  minutosCompletados: number
  notas: string | null
}

export interface ProgresoRequest {
  idRutina: number
  fecha: string
  nivelEsfuerzo: number
  minutosCompletados: number
  notas: string
  detalles: Array<{
    idEjercicio: number
    seriesRealizadas: number
    repeticionesRealizadas: number
    duracionRealizadaSeg: number
  }>
}

export interface StatsPoint {
  fecha: string
  minutos: number
}

export interface StatsResponse {
  periodo: string
  sesiones: number
  minutos: number
  esfuerzoPromedio: number
  puntos: StatsPoint[]
}

export interface Evento {
  idEvento: number
  nombre: string
  descripcion: string
  lugar: string
  fechaInicio: string
  fechaFin: string
  capacidadMax: number
  creadoPor: number | null
}

export interface EventoRequest {
  nombre: string
  descripcion: string
  lugar: string
  fechaInicio: string
  fechaFin: string
  capacidadMax: number
}

export interface UsuarioAsignado {
  idAsignacion: number
  idUsuario: number
  nombre: string
  apellido: string
  email: string
  idEntrenador: number
  entrenadorNombre: string
}

export interface Recomendacion {
  idRecomendacion: number
  idEntrenador: number
  entrenadorNombre: string
  idUsuario: number
  contenido: string
  fechaHora: string
  activa: boolean
}

export interface Notificacion {
  idNotificacion: number
  tipo: string
  mensaje: string
  fechaHora: string
  leida: boolean
  referenciaId: number | null
}

export interface AuthState {
  token: string | null
  email: string | null
  role: UserRole | null
  permissions: string[]
  isAuthenticated: boolean
}
