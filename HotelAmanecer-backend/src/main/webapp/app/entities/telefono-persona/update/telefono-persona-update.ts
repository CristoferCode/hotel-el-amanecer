import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { Observable, finalize, map } from 'rxjs';

import { UsuarioService } from 'app/entities/usuario/service/usuario.service';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { UsuarioTemporalService } from 'app/entities/usuario-temporal/service/usuario-temporal.service';
import { IUsuarioTemporal } from 'app/entities/usuario-temporal/usuario-temporal.model';
import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';
import { TelefonoPersonaService } from '../service/telefono-persona.service';
import { ITelefonoPersona } from '../telefono-persona.model';

import { TelefonoPersonaFormGroup, TelefonoPersonaFormService } from './telefono-persona-form.service';

@Component({
  selector: 'jhi-telefono-persona-update',
  templateUrl: './telefono-persona-update.html',
  imports: [TranslateDirective, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class TelefonoPersonaUpdate implements OnInit {
  readonly isSaving = signal(false);
  telefonoPersona: ITelefonoPersona | null = null;

  usuarioTemporalsSharedCollection = signal<IUsuarioTemporal[]>([]);
  usuariosSharedCollection = signal<IUsuario[]>([]);

  protected telefonoPersonaService = inject(TelefonoPersonaService);
  protected telefonoPersonaFormService = inject(TelefonoPersonaFormService);
  protected usuarioTemporalService = inject(UsuarioTemporalService);
  protected usuarioService = inject(UsuarioService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: TelefonoPersonaFormGroup = this.telefonoPersonaFormService.createTelefonoPersonaFormGroup();

  compareUsuarioTemporal = (o1: IUsuarioTemporal | null, o2: IUsuarioTemporal | null): boolean =>
    this.usuarioTemporalService.compareUsuarioTemporal(o1, o2);

  compareUsuario = (o1: IUsuario | null, o2: IUsuario | null): boolean => this.usuarioService.compareUsuario(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ telefonoPersona }) => {
      this.telefonoPersona = telefonoPersona;
      if (telefonoPersona) {
        this.updateForm(telefonoPersona);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const telefonoPersona = this.telefonoPersonaFormService.getTelefonoPersona(this.editForm);
    if (telefonoPersona.id === null) {
      this.subscribeToSaveResponse(this.telefonoPersonaService.create(telefonoPersona));
    } else {
      this.subscribeToSaveResponse(this.telefonoPersonaService.update(telefonoPersona));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ITelefonoPersona | null>): void {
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

  protected updateForm(telefonoPersona: ITelefonoPersona): void {
    this.telefonoPersona = telefonoPersona;
    this.telefonoPersonaFormService.resetForm(this.editForm, telefonoPersona);

    this.usuarioTemporalsSharedCollection.update(usuarioTemporals =>
      this.usuarioTemporalService.addUsuarioTemporalToCollectionIfMissing<IUsuarioTemporal>(
        usuarioTemporals,
        telefonoPersona.usuarioTemporal,
      ),
    );
    this.usuariosSharedCollection.update(usuarios =>
      this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(usuarios, telefonoPersona.usuario),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.usuarioTemporalService
      .query()
      .pipe(map((res: HttpResponse<IUsuarioTemporal[]>) => res.body ?? []))
      .pipe(
        map((usuarioTemporals: IUsuarioTemporal[]) =>
          this.usuarioTemporalService.addUsuarioTemporalToCollectionIfMissing<IUsuarioTemporal>(
            usuarioTemporals,
            this.telefonoPersona?.usuarioTemporal,
          ),
        ),
      )
      .subscribe((usuarioTemporals: IUsuarioTemporal[]) => this.usuarioTemporalsSharedCollection.set(usuarioTemporals));

    this.usuarioService
      .query()
      .pipe(map((res: HttpResponse<IUsuario[]>) => res.body ?? []))
      .pipe(
        map((usuarios: IUsuario[]) =>
          this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(usuarios, this.telefonoPersona?.usuario),
        ),
      )
      .subscribe((usuarios: IUsuario[]) => this.usuariosSharedCollection.set(usuarios));
  }
}
