import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { EstadoRevision } from 'app/entities/enumerations/estado-revision.model';
import { TipoIncidencia } from 'app/entities/enumerations/tipo-incidencia.model';
import { UsuarioService } from 'app/entities/usuario/service/usuario.service';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { UsuarioTemporalService } from 'app/entities/usuario-temporal/service/usuario-temporal.service';
import { IUsuarioTemporal } from 'app/entities/usuario-temporal/usuario-temporal.model';
import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';

import { IReporteIncidencia } from '../reporte-incidencia.model';
import { ReporteIncidenciaService } from '../service/reporte-incidencia.service';

import { ReporteIncidenciaFormGroup, ReporteIncidenciaFormService } from './reporte-incidencia-form.service';

@Component({
  selector: 'jhi-reporte-incidencia-update',
  templateUrl: './reporte-incidencia-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class ReporteIncidenciaUpdate implements OnInit {
  readonly isSaving = signal(false);
  reporteIncidencia: IReporteIncidencia | null = null;
  tipoIncidenciaValues = Object.keys(TipoIncidencia);
  estadoRevisionValues = Object.keys(EstadoRevision);

  usuarioTemporalsSharedCollection = signal<IUsuarioTemporal[]>([]);
  usuariosSharedCollection = signal<IUsuario[]>([]);

  protected reporteIncidenciaService = inject(ReporteIncidenciaService);
  protected reporteIncidenciaFormService = inject(ReporteIncidenciaFormService);
  protected usuarioTemporalService = inject(UsuarioTemporalService);
  protected usuarioService = inject(UsuarioService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ReporteIncidenciaFormGroup = this.reporteIncidenciaFormService.createReporteIncidenciaFormGroup();

  compareUsuarioTemporal = (o1: IUsuarioTemporal | null, o2: IUsuarioTemporal | null): boolean =>
    this.usuarioTemporalService.compareUsuarioTemporal(o1, o2);

  compareUsuario = (o1: IUsuario | null, o2: IUsuario | null): boolean => this.usuarioService.compareUsuario(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ reporteIncidencia }) => {
      this.reporteIncidencia = reporteIncidencia;
      if (reporteIncidencia) {
        this.updateForm(reporteIncidencia);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const reporteIncidencia = this.reporteIncidenciaFormService.getReporteIncidencia(this.editForm);
    if (reporteIncidencia.id === null) {
      this.subscribeToSaveResponse(this.reporteIncidenciaService.create(reporteIncidencia));
    } else {
      this.subscribeToSaveResponse(this.reporteIncidenciaService.update(reporteIncidencia));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IReporteIncidencia | null>): void {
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

  protected updateForm(reporteIncidencia: IReporteIncidencia): void {
    this.reporteIncidencia = reporteIncidencia;
    this.reporteIncidenciaFormService.resetForm(this.editForm, reporteIncidencia);

    this.usuarioTemporalsSharedCollection.update(usuarioTemporals =>
      this.usuarioTemporalService.addUsuarioTemporalToCollectionIfMissing<IUsuarioTemporal>(
        usuarioTemporals,
        reporteIncidencia.usuarioTemporal,
      ),
    );
    this.usuariosSharedCollection.update(usuarios =>
      this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(usuarios, reporteIncidencia.usuario),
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
            this.reporteIncidencia?.usuarioTemporal,
          ),
        ),
      )
      .subscribe((usuarioTemporals: IUsuarioTemporal[]) => this.usuarioTemporalsSharedCollection.set(usuarioTemporals));

    this.usuarioService
      .query()
      .pipe(map((res: HttpResponse<IUsuario[]>) => res.body ?? []))
      .pipe(
        map((usuarios: IUsuario[]) =>
          this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(usuarios, this.reporteIncidencia?.usuario),
        ),
      )
      .subscribe((usuarios: IUsuario[]) => this.usuariosSharedCollection.set(usuarios));
  }
}
