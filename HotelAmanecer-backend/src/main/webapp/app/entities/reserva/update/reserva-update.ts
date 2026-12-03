import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { EstadoReserva } from 'app/entities/enumerations/estado-reserva.model';
import { IHabitacion } from 'app/entities/habitacion/habitacion.model';
import { UsuarioService } from 'app/entities/usuario/service/usuario.service';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';

import { IReserva } from '../reserva.model';
import { ReservaService } from '../service/reserva.service';

import { ReservaFormGroup, ReservaFormService } from './reserva-form.service';
import { HabitacionService } from 'app/entities/habitacion/service/habitacion.service';
import { IPromocion } from 'app/entities/promocion/promocion.model';
import { PromocionService } from 'app/entities/promocion/service/promocion.service';

@Component({
  selector: 'jhi-reserva-update',
  templateUrl: './reserva-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker, NgbTooltip],
})
export class ReservaUpdate implements OnInit {
  readonly isSaving = signal(false);
  reserva: IReserva | null = null;
  estadoReservaValues = Object.keys(EstadoReserva);

  usuariosSharedCollection = signal<IUsuario[]>([]);
  habitacionsSharedCollection = signal<IHabitacion[]>([]);
  promocionsSharedCollection = signal<IPromocion[]>([]);

  protected reservaService = inject(ReservaService);
  protected reservaFormService = inject(ReservaFormService);
  protected usuarioService = inject(UsuarioService);
  protected habitacionService = inject(HabitacionService);
  protected promocionService = inject(PromocionService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ReservaFormGroup = this.reservaFormService.createReservaFormGroup();

  compareUsuario = (o1: IUsuario | null, o2: IUsuario | null): boolean => this.usuarioService.compareUsuario(o1, o2);

  compareHabitacion = (o1: IHabitacion | null, o2: IHabitacion | null): boolean => this.habitacionService.compareHabitacion(o1, o2);

  comparePromocion = (o1: IPromocion | null, o2: IPromocion | null): boolean => this.promocionService.comparePromocion(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ reserva }) => {
      this.reserva = reserva;
      if (reserva) {
        this.updateForm(reserva);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const reserva = this.reservaFormService.getReserva(this.editForm);
    if (reserva.id === null) {
      this.subscribeToSaveResponse(this.reservaService.create(reserva));
    } else {
      this.subscribeToSaveResponse(this.reservaService.update(reserva));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IReserva | null>): void {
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

  protected updateForm(reserva: IReserva): void {
    this.reserva = reserva;
    this.reservaFormService.resetForm(this.editForm, reserva);

    this.usuariosSharedCollection.update(usuarios =>
      this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(usuarios, reserva.usuario),
    );
    this.habitacionsSharedCollection.update(habitacions =>
      this.habitacionService.addHabitacionToCollectionIfMissing<IHabitacion>(habitacions, reserva.habitacion),
    );
    this.promocionsSharedCollection.update(promocions =>
      this.promocionService.addPromocionToCollectionIfMissing<IPromocion>(promocions, reserva.promocion),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.usuarioService
      .query()
      .pipe(map((res: HttpResponse<IUsuario[]>) => res.body ?? []))
      .pipe(map((usuarios: IUsuario[]) => this.usuarioService.addUsuarioToCollectionIfMissing<IUsuario>(usuarios, this.reserva?.usuario)))
      .subscribe((usuarios: IUsuario[]) => this.usuariosSharedCollection.set(usuarios));

    this.habitacionService
      .query()
      .pipe(map((res: HttpResponse<IHabitacion[]>) => res.body ?? []))
      .pipe(
        map((habitacions: IHabitacion[]) =>
          this.habitacionService.addHabitacionToCollectionIfMissing<IHabitacion>(habitacions, this.reserva?.habitacion),
        ),
      )
      .subscribe((habitacions: IHabitacion[]) => this.habitacionsSharedCollection.set(habitacions));

    this.promocionService
      .query()
      .pipe(map((res: HttpResponse<IPromocion[]>) => res.body ?? []))
      .pipe(
        map((promocions: IPromocion[]) =>
          this.promocionService.addPromocionToCollectionIfMissing<IPromocion>(promocions, this.reserva?.promocion),
        ),
      )
      .subscribe((promocions: IPromocion[]) => this.promocionsSharedCollection.set(promocions));
  }
}
