import { beforeEach, describe, expect, it, vi } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IReserva } from 'app/entities/reserva/reserva.model';
import { ReservaService } from 'app/entities/reserva/service/reserva.service';
import { IComprobante } from '../comprobante.model';
import { ComprobanteService } from '../service/comprobante.service';

import { ComprobanteFormService } from './comprobante-form.service';
import { ComprobanteUpdate } from './comprobante-update';

describe('Comprobante Management Update Component', () => {
  let comp: ComprobanteUpdate;
  let fixture: ComponentFixture<ComprobanteUpdate>;
  let activatedRoute: ActivatedRoute;
  let comprobanteFormService: ComprobanteFormService;
  let comprobanteService: ComprobanteService;
  let reservaService: ReservaService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideTranslateService(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(ComprobanteUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    comprobanteFormService = TestBed.inject(ComprobanteFormService);
    comprobanteService = TestBed.inject(ComprobanteService);
    reservaService = TestBed.inject(ReservaService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call reserva query and add missing value', () => {
      const comprobante: IComprobante = { id: 9034 };
      const reserva: IReserva = { id: 15097 };
      comprobante.reserva = reserva;

      const reservaCollection: IReserva[] = [{ id: 15097 }];
      vi.spyOn(reservaService, 'query').mockReturnValue(of(new HttpResponse({ body: reservaCollection })));
      const expectedCollection: IReserva[] = [reserva, ...reservaCollection];
      vi.spyOn(reservaService, 'addReservaToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ comprobante });
      comp.ngOnInit();

      expect(reservaService.query).toHaveBeenCalled();
      expect(reservaService.addReservaToCollectionIfMissing).toHaveBeenCalledWith(reservaCollection, reserva);
      expect(comp.reservasCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const comprobante: IComprobante = { id: 9034 };
      const reserva: IReserva = { id: 15097 };
      comprobante.reserva = reserva;

      activatedRoute.data = of({ comprobante });
      comp.ngOnInit();

      expect(comp.reservasCollection()).toContainEqual(reserva);
      expect(comp.comprobante).toEqual(comprobante);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IComprobante>();
      const comprobante = { id: 25288 };
      vi.spyOn(comprobanteFormService, 'getComprobante').mockReturnValue(comprobante);
      vi.spyOn(comprobanteService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ comprobante });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(comprobante);
      saveSubject.complete();

      // THEN
      expect(comprobanteFormService.getComprobante).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(comprobanteService.update).toHaveBeenCalledWith(expect.objectContaining(comprobante));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IComprobante>();
      const comprobante = { id: 25288 };
      vi.spyOn(comprobanteFormService, 'getComprobante').mockReturnValue({ id: null });
      vi.spyOn(comprobanteService, 'create').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ comprobante: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(comprobante);
      saveSubject.complete();

      // THEN
      expect(comprobanteFormService.getComprobante).toHaveBeenCalled();
      expect(comprobanteService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IComprobante>();
      const comprobante = { id: 25288 };
      vi.spyOn(comprobanteService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ comprobante });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(comprobanteService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareReserva', () => {
      it('should forward to reservaService', () => {
        const entity = { id: 15097 };
        const entity2 = { id: 8835 };
        vi.spyOn(reservaService, 'compareReserva');
        comp.compareReserva(entity, entity2);
        expect(reservaService.compareReserva).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
