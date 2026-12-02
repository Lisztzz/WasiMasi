import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';
import { I18nService } from '../../../core/i18n/i18n.service';
import { TranslatePipe } from '../../../core/i18n/translate.pipe';
import { Visita } from '../../../core/models/visita.model';
import { VisitaService } from '../../../core/services/visita.service';
import { mensajeDeError } from '../../../core/utils/api-error';

/** Un paso de la línea de tiempo de una solicitud. */
export interface PasoSolicitud {
  clave: string;
  icono: string;
  hecho: boolean;
  fecha: string | null;
}

/**
 * Validación TB4 - El estudiante sigue sus solicitudes de visita:
 * enviada → vista por el anfitrión → respondida (confirmada o rechazada).
 */
export function pasosDeSolicitud(v: Visita): PasoSolicitud[] {
  const respondida = v.estado !== 'PENDIENTE';
  return [
    { clave: 'solicitudes.paso.enviada', icono: 'send', hecho: true, fecha: v.creadaEn },
    {
      clave: v.vistaEn ? 'solicitudes.paso.vista' : 'solicitudes.paso.noVista',
      icono: 'visibility', hecho: !!v.vistaEn, fecha: v.vistaEn ?? null,
    },
    {
      clave: respondida ? 'solicitudes.estado.' + v.estado : 'solicitudes.paso.esperando',
      icono: v.estado === 'RECHAZADA' || v.estado === 'CANCELADA' ? 'cancel' : 'event_available',
      hecho: respondida, fecha: respondida ? v.actualizadaEn : null,
    },
  ];
}

@Component({
  selector: 'app-mis-solicitudes',
  imports: [DecimalPipe, RouterLink, MatButtonModule, MatIconModule, MatProgressSpinnerModule, TranslatePipe],
  templateUrl: './mis-solicitudes.html',
  styleUrl: './mis-solicitudes.scss',
})
export class MisSolicitudes implements OnInit {
  private readonly visitas = inject(VisitaService);
  private readonly i18n = inject(I18nService);

  protected readonly solicitudes = signal<Visita[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly pasos = pasosDeSolicitud;

  /** Fecha y hora legibles en el idioma elegido (sin registrar locales de Angular). */
  protected fecha(iso: string | null | undefined): string {
    if (!iso) return '';
    return new Intl.DateTimeFormat(this.i18n.lang() === 'en' ? 'en-US' : 'es-PE', {
      day: 'numeric', month: 'short', hour: 'numeric', minute: '2-digit',
    }).format(new Date(iso));
  }

  ngOnInit(): void {
    this.visitas
      .misSolicitudes()
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: (lista) => this.solicitudes.set(lista),
        error: (err) => this.error.set(mensajeDeError(err, this.i18n)),
      });
  }
}
