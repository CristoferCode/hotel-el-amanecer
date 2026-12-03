import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { Observable, finalize, map } from 'rxjs';

import { IReserva } from 'app/entities/reserva/reserva.model';
import { ReservaService } from 'app/entities/reserva/service/reserva.service';
import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';
import { IComprobante } from '../comprobante.model';
import { ComprobanteService } from '../service/comprobante.service';

import { ComprobanteFormGroup, ComprobanteFormService } from './comprobante-form.service';

@Component({
  selector: 'jhi-comprobante-update',
  templateUrl: './comprobante-update.html',
  imports: [TranslateDirective, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class ComprobanteUpdate implements OnInit {
  readonly isSaving = signal(false);
  comprobante: IComprobante | null = null;

  reservasCollection = signal<IReserva[]>([]);

  protected comprobanteService = inject(ComprobanteService);
  protected comprobanteFormService = inject(ComprobanteFormService);
  protected reservaService = inject(ReservaService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ComprobanteFormGroup = this.comprobanteFormService.createComprobanteFormGroup();

  compareReserva = (o1: IReserva | null, o2: IReserva | null): boolean => this.reservaService.compareReserva(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ comprobante }) => {
      this.comprobante = comprobante;
      if (comprobante) {
        this.updateForm(comprobante);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const comprobante = this.comprobanteFormService.getComprobante(this.editForm);
    if (comprobante.id === null) {
      this.subscribeToSaveResponse(this.comprobanteService.create(comprobante));
    } else {
      this.subscribeToSaveResponse(this.comprobanteService.update(comprobante));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IComprobante | null>): void {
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

  protected updateForm(comprobante: IComprobante): void {
    this.comprobante = comprobante;
    this.comprobanteFormService.resetForm(this.editForm, comprobante);

    this.reservasCollection.set(
      this.reservaService.addReservaToCollectionIfMissing<IReserva>(this.reservasCollection(), comprobante.reserva),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.reservaService
      .query({ 'comprobanteId.specified': 'false' })
      .pipe(map((res: HttpResponse<IReserva[]>) => res.body ?? []))
      .pipe(
        map((reservas: IReserva[]) => this.reservaService.addReservaToCollectionIfMissing<IReserva>(reservas, this.comprobante?.reserva)),
      )
      .subscribe((reservas: IReserva[]) => this.reservasCollection.set(reservas));
  }
}
