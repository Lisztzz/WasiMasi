import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatRadioModule } from '@angular/material/radio';
import { MatSnackBar } from '@angular/material/snack-bar';
import { finalize } from 'rxjs';
import { I18nService } from '../../../core/i18n/i18n.service';
import { TranslatePipe } from '../../../core/i18n/translate.pipe';
import { PerfilAnfitrion, TipoAnfitrion } from '../../../core/models/usuario.model';
import { UsuarioService } from '../../../core/services/usuario.service';
import { mensajeDeError } from '../../../core/utils/api-error';
import { HABITOS, HABITOS_EXCLUYENTES } from '../../../core/utils/habitos';

const MAX_HABITOS = 8;

/**
 * Validación TB4 - Perfil de convivencia del anfitrión. Nace de las entrevistas:
 * los estudiantes quieren saber si el anfitrión vive en el depa (busca roomie)
 * o solo alquila, cuáles son sus hábitos y tener otra vía de contacto (WhatsApp).
 */
@Component({
  selector: 'app-perfil-anfitrion',
  imports: [
    ReactiveFormsModule, MatButtonModule, MatFormFieldModule, MatIconModule, MatInputModule,
    MatProgressSpinnerModule, MatRadioModule, TranslatePipe,
  ],
  templateUrl: './perfil-anfitrion.html',
  styleUrl: './perfil-anfitrion.scss',
})
export class PerfilAnfitrionCard implements OnInit {
  private readonly usuarios = inject(UsuarioService);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly snack = inject(MatSnackBar);
  private readonly i18n = inject(I18nService);

  protected readonly habitosDisponibles = HABITOS;
  protected readonly tipos: TipoAnfitrion[] = ['ROOMIE', 'PROPIETARIO'];
  protected readonly habitos = signal<ReadonlySet<string>>(new Set());
  protected readonly limiteAlcanzado = computed(() => this.habitos().size >= MAX_HABITOS);
  protected readonly cargando = signal(true);
  protected readonly guardando = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = this.fb.group({
    tipoAnfitrion: this.fb.control<TipoAnfitrion | null>(null),
    sobreMi: ['', Validators.maxLength(300)],
    whatsapp: ['', Validators.pattern(/^9\d{8}$/)],
  });

  ngOnInit(): void {
    this.usuarios
      .obtenerPerfilAnfitrion()
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: (perfil) => this.cargar(perfil),
        error: (err) => this.error.set(mensajeDeError(err, this.i18n)),
      });
  }

  protected elegido(clave: string): boolean {
    return this.habitos().has(clave);
  }

  /** Activa o quita un hábito; si tiene un opuesto (fuma / no fuma), lo reemplaza. */
  protected alternarHabito(clave: string): void {
    const siguiente = new Set(this.habitos());
    if (siguiente.has(clave)) {
      siguiente.delete(clave);
    } else {
      const opuesto = HABITOS_EXCLUYENTES[clave];
      if (opuesto) siguiente.delete(opuesto);
      if (siguiente.size >= MAX_HABITOS) return;
      siguiente.add(clave);
    }
    this.habitos.set(siguiente);
  }

  guardar(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    const v = this.form.getRawValue();
    this.guardando.set(true);
    this.error.set(null);
    this.usuarios
      .guardarPerfilAnfitrion({
        tipoAnfitrion: v.tipoAnfitrion,
        habitos: HABITOS.map((h) => h.clave).filter((c) => this.habitos().has(c)),
        sobreMi: v.sobreMi.trim() || null,
        whatsapp: v.whatsapp.trim() || null,
      })
      .pipe(finalize(() => this.guardando.set(false)))
      .subscribe({
        next: (perfil) => {
          this.cargar(perfil);
          this.snack.open(this.i18n.t('perfilAnf.guardado'), this.i18n.t('comun.cerrar'), { duration: 4000 });
        },
        error: (err) => this.error.set(mensajeDeError(err, this.i18n)),
      });
  }

  private cargar(perfil: PerfilAnfitrion): void {
    this.form.reset({
      tipoAnfitrion: perfil.tipoAnfitrion,
      sobreMi: perfil.sobreMi ?? '',
      whatsapp: perfil.whatsapp ?? '',
    });
    this.habitos.set(new Set(perfil.habitos ?? []));
  }
}
