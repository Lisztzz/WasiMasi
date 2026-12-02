// Espejo de los DTO del backend (paquete com.wasimasi.api.dto / model).

export type RolUsuario = 'BUSCADOR' | 'ANFITRION';

export type EstadoVerificacion = 'PENDIENTE' | 'VERIFICADO' | 'RECHAZADO';

/** Validación TB4 - ROOMIE: vive ahí y busca roomie. PROPIETARIO: solo alquila. */
export type TipoAnfitrion = 'ROOMIE' | 'PROPIETARIO';

/** PerfilAnfitrionDTO (GET/PUT /usuarios/me/perfil-anfitrion). */
export interface PerfilAnfitrion {
  tipoAnfitrion: TipoAnfitrion | null;
  habitos: string[];
  sobreMi: string | null;
  whatsapp: string | null;
}

/** UsuarioResponseDTO */
export interface Usuario {
  id: number;
  nombre: string;
  correo: string;
  rol: RolUsuario;
  universidad: string | null;
  estadoVerificacion: EstadoVerificacion;
}
