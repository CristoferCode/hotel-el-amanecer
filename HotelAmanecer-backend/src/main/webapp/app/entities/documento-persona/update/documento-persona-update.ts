import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { TipoDocumento } from 'app/entities/enumerations/tipo-documento.model';
import { UsuarioService } from 'app/entities/usuario/service/usuario.service';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { UsuarioTemporalService } from 'app/entities/usuario-temporal/service/usuario-temporal.service';
import { IUsuarioTemporal } from 'app/entities/usuario-temporal/usuario-temporal.model';
import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';

import { IDocumentoPersona } from '../documento-persona.model';
import { DocumentoPersonaService } from '../service/documento-persona.service';

import { DocumentoPersonaFormGroup, DocumentoPersonaFormService } from './documento-persona-form.service';

@Component({
  selector: 'jhi-documento-persona-update',
  templateUrl: './documento-persona-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class DocumentoPersonaUpdate implements OnInit {
  readonly isSaving = signal(false);
  documentoPersona: IDocumentoPersona | null = null;
  tipoDocumentoValues = Object.keys(TipoDocumento);

  usuarioTemporalsSharedCollection = signal<IUsuarioTemporal[]>([]);
  usuariosSharedCollection = signal<IUsuario[]>([]);

  protected documentoPersonaService = inject(DocumentoPersonaService);
  protected documentoPersonaFormService = inject(DocumentoPersonaFormService);
  protected usuarioTemporalService = inject(UsuarioTemporalService);
  protected usuarioService = inject(UsuarioService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: DocumentoPersonaFormGroup = this.documentoPersonaFormService.createDocumentoPersonaFormGroup();

  compareUsuarioTemporal = (o1: IUsuarioTemporal | null, o2: IUsuarioTemporal | null): boolean =>
    this.usuarioTemporalService.compareUsuarioTemporal(o1, o2);

  compareUsuario = (o1: IUsuario | null, o2: IUsuario | null): boolean => this.usuarioService.compareUsuario(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ documentoPersona }) => {
      this.documentoPersona = documentoPersona;
      if (documentoPersona) {
        this.updateForm(documentoPersona);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const documentoPersona = this.documentoPersonaFormService.getDocumentoPersona(this.editForm);
    if (documentoPersona.id === null) {
      this.subscribeToSaveResponse(this.documentoPersonaService.create(documentoPersona));
    } else {
      this.subscribeToSaveResponse(this.documentoPersonaService.update(documentoPersona));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IDocumentoPersona | null>): void {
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

  protected updateForm(documentoPersona: IDocumentoPersona): void {
    this.documentoPersona = documentoPersona;
    this.documentoPersonaFormService.resetForm(this.editForm, documentoPersona);

    this.usuarioTemporalsSharedCollection.update(usuarioTemporals =>
      this.usuarioTemporalService.addUsuarioTemporalToCollectionIfMissing<IUsuarioTemporal>(
        usuarioTemporals,
        documentoPersona.usuarioTemporal,
      ),
    );
    this.usuariosSharedCollection.update(usuarios =>
      this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(usuarios, documentoPersona.usuario),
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
            this.documentoPersona?.usuarioTemporal,
          ),
        ),
      )
      .subscribe((usuarioTemporals: IUsuarioTemporal[]) => this.usuarioTemporalsSharedCollection.set(usuarioTemporals));

    this.usuarioService
      .query()
      .pipe(map((res: HttpResponse<IUsuario[]>) => res.body ?? []))
      .pipe(
        map((usuarios: IUsuario[]) =>
          this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(usuarios, this.documentoPersona?.usuario),
        ),
      )
      .subscribe((usuarios: IUsuario[]) => this.usuariosSharedCollection.set(usuarios));
  }
}
