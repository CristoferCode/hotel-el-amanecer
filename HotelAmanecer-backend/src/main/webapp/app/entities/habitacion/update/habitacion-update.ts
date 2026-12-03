import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { EstadoHabitacion } from 'app/entities/enumerations/estado-habitacion.model';
import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';
import { IHabitacion } from '../habitacion.model';
import { HabitacionService } from '../service/habitacion.service';

import { HabitacionFormGroup, HabitacionFormService } from './habitacion-form.service';

@Component({
  selector: 'jhi-habitacion-update',
  templateUrl: './habitacion-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class HabitacionUpdate implements OnInit {
  readonly isSaving = signal(false);
  habitacion: IHabitacion | null = null;
  estadoHabitacionValues = Object.keys(EstadoHabitacion);

  protected habitacionService = inject(HabitacionService);
  protected habitacionFormService = inject(HabitacionFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: HabitacionFormGroup = this.habitacionFormService.createHabitacionFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ habitacion }) => {
      this.habitacion = habitacion;
      if (habitacion) {
        this.updateForm(habitacion);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const habitacion = this.habitacionFormService.getHabitacion(this.editForm);
    if (habitacion.id === null) {
      this.subscribeToSaveResponse(this.habitacionService.create(habitacion));
    } else {
      this.subscribeToSaveResponse(this.habitacionService.update(habitacion));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IHabitacion | null>): void {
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

  protected updateForm(habitacion: IHabitacion): void {
    this.habitacion = habitacion;
    this.habitacionFormService.resetForm(this.editForm, habitacion);
  }
}
