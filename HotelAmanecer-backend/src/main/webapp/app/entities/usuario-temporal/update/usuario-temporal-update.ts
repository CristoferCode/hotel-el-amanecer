import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { ICorreoValidacion } from 'app/entities/correo-validacion/correo-validacion.model';
import { CorreoValidacionService } from 'app/entities/correo-validacion/service/correo-validacion.service';
import { EstadoVerificacion } from 'app/entities/enumerations/estado-verificacion.model';
import { UsuarioService } from 'app/entities/usuario/service/usuario.service';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';
import { UsuarioTemporalService } from '../service/usuario-temporal.service';
import { IUsuarioTemporal } from '../usuario-temporal.model';

import { UsuarioTemporalFormGroup, UsuarioTemporalFormService } from './usuario-temporal-form.service';

@Component({
  selector: 'jhi-usuario-temporal-update',
  templateUrl: './usuario-temporal-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class UsuarioTemporalUpdate implements OnInit {
  readonly isSaving = signal(false);
  usuarioTemporal: IUsuarioTemporal | null = null;
  estadoVerificacionValues = Object.keys(EstadoVerificacion);

  usuariosCollection = signal<IUsuario[]>([]);
  correoValidacionsCollection = signal<ICorreoValidacion[]>([]);

  protected usuarioTemporalService = inject(UsuarioTemporalService);
  protected usuarioTemporalFormService = inject(UsuarioTemporalFormService);
  protected usuarioService = inject(UsuarioService);
  protected correoValidacionService = inject(CorreoValidacionService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: UsuarioTemporalFormGroup = this.usuarioTemporalFormService.createUsuarioTemporalFormGroup();

  compareUsuario = (o1: IUsuario | null, o2: IUsuario | null): boolean => this.usuarioService.compareUsuario(o1, o2);

  compareCorreoValidacion = (o1: ICorreoValidacion | null, o2: ICorreoValidacion | null): boolean =>
    this.correoValidacionService.compareCorreoValidacion(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ usuarioTemporal }) => {
      this.usuarioTemporal = usuarioTemporal;
      if (usuarioTemporal) {
        this.updateForm(usuarioTemporal);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const usuarioTemporal = this.usuarioTemporalFormService.getUsuarioTemporal(this.editForm);
    if (usuarioTemporal.id === null) {
      this.subscribeToSaveResponse(this.usuarioTemporalService.create(usuarioTemporal));
    } else {
      this.subscribeToSaveResponse(this.usuarioTemporalService.update(usuarioTemporal));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IUsuarioTemporal | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(usuarioTemporal: IUsuarioTemporal): void {
    this.usuarioTemporal = usuarioTemporal;
    this.usuarioTemporalFormService.resetForm(this.editForm, usuarioTemporal);

    this.usuariosCollection.set(
      this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(this.usuariosCollection(), usuarioTemporal.usuario),
    );
    this.correoValidacionsCollection.set(
      this.correoValidacionService.addCorreoValidacionToCollectionIfMissing<ICorreoValidacion>(
        this.correoValidacionsCollection(),
        usuarioTemporal.correoValidacion,
      ),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.usuarioService
      .query({ 'usuarioTemporalId.specified': 'false' })
      .pipe(map((res: HttpResponse<IUsuario[]>) => res.body ?? []))
      .pipe(
        map((usuarios: IUsuario[]) =>
          this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(usuarios, this.usuarioTemporal?.usuario),
        ),
      )
      .subscribe((usuarios: IUsuario[]) => this.usuariosCollection.set(usuarios));

    this.correoValidacionService
      .query({ filter: 'usuariotemporal-is-null' })
      .pipe(map((res: HttpResponse<ICorreoValidacion[]>) => res.body ?? []))
      .pipe(
        map((correoValidacions: ICorreoValidacion[]) =>
          this.correoValidacionService.addCorreoValidacionToCollectionIfMissing<ICorreoValidacion>(
            correoValidacions,
            this.usuarioTemporal?.correoValidacion,
          ),
        ),
      )
      .subscribe((correoValidacions: ICorreoValidacion[]) => this.correoValidacionsCollection.set(correoValidacions));
  }
}
