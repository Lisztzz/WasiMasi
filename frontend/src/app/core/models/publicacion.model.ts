export type EstadoPublicacion = 'BORRADOR' | 'ACTIVA' | 'PAUSADA' | 'OCUPADA';
export type EstadoGestionPublicacion = Exclude<EstadoPublicacion, 'BORRADOR'>;

/** US09 - Condiciones que se pueden marcar como no negociables al publicar. */
export type ClaveCondicion = 'mascotas' | 'genero' | 'servicios';

/** PublicacionRequestDTO (POST /publicaciones). El anfitrión sale del JWT. */
export interface PublicacionRequest {
  zona: string;
  precio: number;
  descripcion: string;
  fotos: string[];
  /** US09 - Condiciones negociables/no negociables. */
  mascotasPermitidas?: boolean;
  generoPreferido?: 'M' | 'F' | 'Any';
  servicios?: string; // Coma-separado: "agua,electricidad,wifi"
  /** US09 - Condiciones que el anfitrión no acepta cambiar. */
  condicionesNoNegociables?: ClaveCondicion[];
  /** US10 - Coordenadas para el mapa (opcionales, van juntas). */
  latitud?: number;
  longitud?: number;
}

/** EditarPublicacionRequestDTO (PUT /publicaciones/{id}). */
export interface EditarPublicacionRequest extends PublicacionRequest {
  titulo: string | null;
}

/** PublicacionResponseDTO */
export interface Publicacion {
  id: number;
  anfitrionId: number;
  viviendaId?: number;
  anfitrionNombre: string;
  anfitrionVerificado: boolean;
  /** Validación TB4 - Perfil de convivencia del anfitrión. */
  anfitrionTipo?: 'ROOMIE' | 'PROPIETARIO';
  anfitrionHabitos?: string[];
  anfitrionSobreMi?: string;
  anfitrionTieneWhatsapp?: boolean;
  /** Solo llega en el detalle y solo para usuarios verificados. */
  anfitrionWhatsapp?: string;
  titulo?: string | null;
  zona: string;
  precio: number;
  descripcion: string | null;
  fotos: string[];
  estado: EstadoPublicacion;
  fechaPublicacion: string;
  /** Solo llega cuando el anfitrión no está verificado y la publicación queda en BORRADOR. */
  advertencia: string | null;
  /** US09 - Condiciones negociables/no negociables. */
  mascotasPermitidas?: boolean;
  generoPreferido?: 'M' | 'F' | 'Any';
  servicios?: string; // Coma-separado: "agua,electricidad,wifi"
  /** US09 - Null = publicación anterior a US09 (todas las condiciones eran rígidas). */
  condicionesNoNegociables?: ClaveCondicion[] | null;
  /** US09 - Condiciones negociables que no coinciden con la búsqueda (solo en resultados). */
  condicionesNegociablesIncumplidas?: ClaveCondicion[];
  /** US10 - Coordenadas del mapa. */
  latitud?: number;
  longitud?: number;
}

export interface Vivienda {
  id: number;
  nombre: string;
}

/** Filtros de GET /publicaciones (los tres son obligatorios, los de US09 son opcionales). */
export interface FiltrosBusqueda {
  zona: string;
  precioMin: number;
  precioMax: number;
  /** US09 - Filtros opcionales; si no llegan, el backend no filtra por ellos. */
  mascotas?: boolean;
  genero?: 'M' | 'F' | 'Any';
  servicios?: string;
}
