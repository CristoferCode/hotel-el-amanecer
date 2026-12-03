import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { Observable, finalize } from 'rxjs';

import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';
import { ICorreoValidacion } from '../correo-validacion.model';
import { CorreoValidacionService } from '../service/correo-validacion.service';

import { CorreoValidacionFormGroup, CorreoValidacionFormService } from './correo-validacion-form.service';

@Component({
  selector: 'jhi-correo-validacion-update',
  templateUrl: './correo-validacion-update.html',
  imports: [TranslateDirective, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class CorreoValidacionUpdate implements OnInit {
  readonly isSaving = signal(false);
  correoValidacion: ICorreoValidacion | null = null;

  protected correoValidacionService = inject(CorreoValidacionService);
  protected correoValidacionFormService = inject(CorreoValidacionFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: CorreoValidacionFormGroup = this.correoValidacionFormService.createCorreoValidacionFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ correoValidacion }) => {
      this.correoValidacion = correoValidacion;
      if (correoValidacion) {
        this.updateForm(correoValidacion);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const correoValidacion = this.correoValidacionFormService.getCorreoValidacion(this.editForm);
    if (correoValidacion.id === null) {
      this.subscribeToSaveResponse(this.correoValidacionService.create(correoValidacion));
    } else {
      this.subscribeToSaveResponse(this.correoValidacionService.update(correoValidacion));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ICorreoValidacion | null>): void {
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

  protected updateForm(correoValidacion: ICorreoValidacion): void {
    this.correoValidacion = correoValidacion;
    this.correoValidacionFormService.resetForm(this.editForm, correoValidacion);
  }
}
