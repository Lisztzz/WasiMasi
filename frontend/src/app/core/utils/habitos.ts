/**
 * Validación TB4 - Hábitos de convivencia que un anfitrión puede mostrar.
 * Las claves coinciden con el enum HabitoConvivencia del backend.
 */
export interface Habito {
  clave: string;
  icono: string;
}

export const HABITOS: readonly Habito[] = [
  { clave: 'no_fuma', icono: 'smoke_free' },
  { clave: 'fuma', icono: 'smoking_rooms' },
  { clave: 'madrugador', icono: 'wb_sunny' },
  { clave: 'nocturno', icono: 'bedtime' },
  { clave: 'tranquilo', icono: 'volume_off' },
  { clave: 'sociable', icono: 'groups' },
  { clave: 'ordenado', icono: 'cleaning_services' },
  { clave: 'recibe_visitas', icono: 'door_open' },
  { clave: 'tiene_mascota', icono: 'pets' },
  { clave: 'trabaja_en_casa', icono: 'laptop' },
  { clave: 'cocina_seguido', icono: 'skillet' },
];

/** Pares que no pueden elegirse juntos (el backend también lo valida). */
export const HABITOS_EXCLUYENTES: Readonly<Record<string, string>> = {
  fuma: 'no_fuma',
  no_fuma: 'fuma',
  madrugador: 'nocturno',
  nocturno: 'madrugador',
};

export function iconoHabito(clave: string): string {
  return HABITOS.find((h) => h.clave === clave)?.icono ?? 'check';
}

/** Enlace de WhatsApp para un celular peruano de 9 dígitos, con un saludo ya escrito. */
export function enlaceWhatsapp(numero: string, mensaje: string): string {
  return `https://wa.me/51${numero}?text=${encodeURIComponent(mensaje)}`;
}
