import { beforeEach, describe, expect, it, vi } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IHabitacion } from 'app/entities/habitacion/habitacion.model';
import { HabitacionService } from 'app/entities/habitacion/service/habitacion.service';
import { IPromocion } from 'app/entities/promocion/promocion.model';
import { PromocionService } from 'app/entities/promocion/service/promocion.service';
import { UsuarioService } from 'app/entities/usuario/service/usuario.service';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { IReserva } from '../reserva.model';
import { ReservaService } from '../service/reserva.service';

import { ReservaFormService } from './reserva-form.service';
import { ReservaUpdate } from './reserva-update';

describe('Reserva Management Update Component', () => {
  let comp: ReservaUpdate;
  let fixture: ComponentFixture<ReservaUpdate>;
  let activatedRoute: ActivatedRoute;
  let reservaFormService: ReservaFormService;
  let reservaService: ReservaService;
  let usuarioService: UsuarioService;
  let habitacionService: HabitacionService;
  let promocionService: PromocionService;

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

    fixture = TestBed.createComponent(ReservaUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    reservaFormService = TestBed.inject(ReservaFormService);
    reservaService = TestBed.inject(ReservaService);
    usuarioService = TestBed.inject(UsuarioService);
    habitacionService = TestBed.inject(HabitacionService);
    promocionService = TestBed.inject(PromocionService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Usuario query and add missing value', () => {
      const reserva: IReserva = { id: 8835 };
      const usuario: IUsuario = { id: 544 };
      reserva.usuario = usuario;

      const usuarioCollection: IUsuario[] = [{ id: 544 }];
      vi.spyOn(usuarioService, 'query').mockReturnValue(of(new HttpResponse({ body: usuarioCollection })));
      const additionalUsuarios = [usuario];
      const expectedCollection: IUsuario[] = [...additionalUsuarios, ...usuarioCollection];
      vi.spyOn(usuarioService, 'addUsuarioToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ reserva });
      comp.ngOnInit();

      expect(usuarioService.query).toHaveBeenCalled();
      expect(usuarioService.addUsuarioToCollectionIfMissing).toHaveBeenCalledWith(
        usuarioCollection,
        ...additionalUsuarios.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usuariosSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Habitacion query and add missing value', () => {
      const reserva: IReserva = { id: 8835 };
      const habitacion: IHabitacion = { id: 22720 };
      reserva.habitacion = habitacion;

      const habitacionCollection: IHabitacion[] = [{ id: 22720 }];
      vi.spyOn(habitacionService, 'query').mockReturnValue(of(new HttpResponse({ body: habitacionCollection })));
      const additionalHabitacions = [habitacion];
      const expectedCollection: IHabitacion[] = [...additionalHabitacions, ...habitacionCollection];
      vi.spyOn(habitacionService, 'addHabitacionToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ reserva });
      comp.ngOnInit();

      expect(habitacionService.query).toHaveBeenCalled();
      expect(habitacionService.addHabitacionToCollectionIfMissing).toHaveBeenCalledWith(
        habitacionCollection,
        ...additionalHabitacions.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.habitacionsSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Promocion query and add missing value', () => {
      const reserva: IReserva = { id: 8835 };
      const promocion: IPromocion = { id: 28562 };
      reserva.promocion = promocion;

      const promocionCollection: IPromocion[] = [{ id: 28562 }];
      vi.spyOn(promocionService, 'query').mockReturnValue(of(new HttpResponse({ body: promocionCollection })));
      const additionalPromocions = [promocion];
      const expectedCollection: IPromocion[] = [...additionalPromocions, ...promocionCollection];
      vi.spyOn(promocionService, 'addPromocionToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ reserva });
      comp.ngOnInit();

      expect(promocionService.query).toHaveBeenCalled();
      expect(promocionService.addPromocionToCollectionIfMissing).toHaveBeenCalledWith(
        promocionCollection,
        ...additionalPromocions.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.promocionsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const reserva: IReserva = { id: 8835 };
      const usuario: IUsuario = { id: 544 };
      reserva.usuario = usuario;
      const habitacion: IHabitacion = { id: 22720 };
      reserva.habitacion = habitacion;
      const promocion: IPromocion = { id: 28562 };
      reserva.promocion = promocion;

      activatedRoute.data = of({ reserva });
      comp.ngOnInit();

      expect(comp.usuariosSharedCollection()).toContainEqual(usuario);
      expect(comp.habitacionsSharedCollection()).toContainEqual(habitacion);
      expect(comp.promocionsSharedCollection()).toContainEqual(promocion);
      expect(comp.reserva).toEqual(reserva);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IReserva>();
      const reserva = { id: 15097 };
      vi.spyOn(reservaFormService, 'getReserva').mockReturnValue(reserva);
      vi.spyOn(reservaService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ reserva });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(reserva);
      saveSubject.complete();

      // THEN
      expect(reservaFormService.getReserva).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(reservaService.update).toHaveBeenCalledWith(expect.objectContaining(reserva));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IReserva>();
      const reserva = { id: 15097 };
      vi.spyOn(reservaFormService, 'getReserva').mockReturnValue({ id: null });
      vi.spyOn(reservaService, 'create').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ reserva: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(reserva);
      saveSubject.complete();

      // THEN
      expect(reservaFormService.getReserva).toHaveBeenCalled();
      expect(reservaService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IReserva>();
      const reserva = { id: 15097 };
      vi.spyOn(reservaService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ reserva });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(reservaService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUsuario', () => {
      it('should forward to usuarioService', () => {
        const entity = { id: 544 };
        const entity2 = { id: 13162 };
        vi.spyOn(usuarioService, 'compareUsuario');
        comp.compareUsuario(entity, entity2);
        expect(usuarioService.compareUsuario).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareHabitacion', () => {
      it('should forward to habitacionService', () => {
        const entity = { id: 22720 };
        const entity2 = { id: 14358 };
        vi.spyOn(habitacionService, 'compareHabitacion');
        comp.compareHabitacion(entity, entity2);
        expect(habitacionService.compareHabitacion).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('comparePromocion', () => {
      it('should forward to promocionService', () => {
        const entity = { id: 28562 };
        const entity2 = { id: 14882 };
        vi.spyOn(promocionService, 'comparePromocion');
        comp.comparePromocion(entity, entity2);
        expect(promocionService.comparePromocion).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
