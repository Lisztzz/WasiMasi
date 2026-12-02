import { Visita } from '../../../core/models/visita.model';
import { pasosDeSolicitud } from './mis-solicitudes';

/** Validación TB4 - Línea de tiempo de una solicitud: enviada → vista → respondida. */
describe('pasosDeSolicitud', () => {
  const base: Visita = {
    id: 1, publicacionId: 2, zona: 'Miraflores', buscadorId: 3, buscadorNombre: 'Sofía', anfitrionNombre: 'Rosa',
    fechaHora: '2026-12-05T16:00:00', estado: 'PENDIENTE', comentario: null, motivoRespuesta: null,
    creadaEn: '2026-12-02T10:00:00', actualizadaEn: null, vistaEn: null,
  };

  it('una solicitud nueva solo tiene el primer paso hecho', () => {
    expect(pasosDeSolicitud(base).map((p) => p.hecho)).toEqual([true, false, false]);
    expect(pasosDeSolicitud(base)[1].clave).toBe('solicitudes.paso.noVista');
  });

  it('marca la solicitud como vista cuando el anfitrión la abrió', () => {
    const pasos = pasosDeSolicitud({ ...base, vistaEn: '2026-12-02T11:00:00' });
    expect(pasos[1]).toMatchObject({ hecho: true, clave: 'solicitudes.paso.vista', fecha: '2026-12-02T11:00:00' });
  });

  it('muestra el rechazo como último paso', () => {
    const pasos = pasosDeSolicitud({
      ...base, estado: 'RECHAZADA', vistaEn: '2026-12-02T11:00:00', actualizadaEn: '2026-12-02T12:00:00',
    });
    expect(pasos[2]).toMatchObject({ hecho: true, clave: 'solicitudes.estado.RECHAZADA', icono: 'cancel' });
  });
});
