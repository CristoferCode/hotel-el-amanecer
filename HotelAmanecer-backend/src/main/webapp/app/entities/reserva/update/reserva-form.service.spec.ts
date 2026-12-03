import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../reserva.test-samples';

import { ReservaFormService } from './reserva-form.service';

describe('Reserva Form Service', () => {
  let service: ReservaFormService;

  beforeEach(() => {
    service = TestBed.inject(ReservaFormService);
  });

  describe('Service methods', () => {
    describe('createReservaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createReservaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            codigoReserva: expect.any(Object),
            fechaEntrada: expect.any(Object),
            horaEntrada: expect.any(Object),
            fechaSalida: expect.any(Object),
            horaSalida: expect.any(Object),
            cantidadHuespedes: expect.any(Object),
            cantidadNoches: expect.any(Object),
            descuentoAplicado: expect.any(Object),
            importeTotal: expect.any(Object),
            estado: expect.any(Object),
            fechaHoraCheckIn: expect.any(Object),
            fechaHoraCheckOut: expect.any(Object),
            recordatorio2DiasEnviado: expect.any(Object),
            recordatorio1DiaEnviado: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            usuario: expect.any(Object),
            habitacion: expect.any(Object),
            promocion: expect.any(Object),
          }),
        );
      });

      it('passing IReserva should create a new form with FormGroup', () => {
        const formGroup = service.createReservaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            codigoReserva: expect.any(Object),
            fechaEntrada: expect.any(Object),
            horaEntrada: expect.any(Object),
            fechaSalida: expect.any(Object),
            horaSalida: expect.any(Object),
            cantidadHuespedes: expect.any(Object),
            cantidadNoches: expect.any(Object),
            descuentoAplicado: expect.any(Object),
            importeTotal: expect.any(Object),
            estado: expect.any(Object),
            fechaHoraCheckIn: expect.any(Object),
            fechaHoraCheckOut: expect.any(Object),
            recordatorio2DiasEnviado: expect.any(Object),
            recordatorio1DiaEnviado: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            usuario: expect.any(Object),
            habitacion: expect.any(Object),
            promocion: expect.any(Object),
          }),
        );
      });
    });

    describe('getReserva', () => {
      it('should return NewReserva for default Reserva initial value', () => {
        const formGroup = service.createReservaFormGroup(sampleWithNewData);

        const reserva = service.getReserva(formGroup);

        expect(reserva).toMatchObject(sampleWithNewData);
      });

      it('should return NewReserva for empty Reserva initial value', () => {
        const formGroup = service.createReservaFormGroup();

        const reserva = service.getReserva(formGroup);

        expect(reserva).toMatchObject({});
      });

      it('should return IReserva', () => {
        const formGroup = service.createReservaFormGroup(sampleWithRequiredData);

        const reserva = service.getReserva(formGroup);

        expect(reserva).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IReserva should not enable id FormControl', () => {
        const formGroup = service.createReservaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewReserva should disable id FormControl', () => {
        const formGroup = service.createReservaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
