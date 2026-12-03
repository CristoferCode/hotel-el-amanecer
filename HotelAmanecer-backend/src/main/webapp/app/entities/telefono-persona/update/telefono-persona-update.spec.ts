import { beforeEach, describe, expect, it, vi } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { UsuarioService } from 'app/entities/usuario/service/usuario.service';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { UsuarioTemporalService } from 'app/entities/usuario-temporal/service/usuario-temporal.service';
import { IUsuarioTemporal } from 'app/entities/usuario-temporal/usuario-temporal.model';
import { TelefonoPersonaService } from '../service/telefono-persona.service';
import { ITelefonoPersona } from '../telefono-persona.model';

import { TelefonoPersonaFormService } from './telefono-persona-form.service';
import { TelefonoPersonaUpdate } from './telefono-persona-update';

describe('TelefonoPersona Management Update Component', () => {
  let comp: TelefonoPersonaUpdate;
  let fixture: ComponentFixture<TelefonoPersonaUpdate>;
  let activatedRoute: ActivatedRoute;
  let telefonoPersonaFormService: TelefonoPersonaFormService;
  let telefonoPersonaService: TelefonoPersonaService;
  let usuarioTemporalService: UsuarioTemporalService;
  let usuarioService: UsuarioService;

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

    fixture = TestBed.createComponent(TelefonoPersonaUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    telefonoPersonaFormService = TestBed.inject(TelefonoPersonaFormService);
    telefonoPersonaService = TestBed.inject(TelefonoPersonaService);
    usuarioTemporalService = TestBed.inject(UsuarioTemporalService);
    usuarioService = TestBed.inject(UsuarioService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call UsuarioTemporal query and add missing value', () => {
      const telefonoPersona: ITelefonoPersona = { id: 13382 };
      const usuarioTemporal: IUsuarioTemporal = { id: 11572 };
      telefonoPersona.usuarioTemporal = usuarioTemporal;

      const usuarioTemporalCollection: IUsuarioTemporal[] = [{ id: 11572 }];
      vi.spyOn(usuarioTemporalService, 'query').mockReturnValue(of(new HttpResponse({ body: usuarioTemporalCollection })));
      const additionalUsuarioTemporals = [usuarioTemporal];
      const expectedCollection: IUsuarioTemporal[] = [...additionalUsuarioTemporals, ...usuarioTemporalCollection];
      vi.spyOn(usuarioTemporalService, 'addUsuarioTemporalToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ telefonoPersona });
      comp.ngOnInit();

      expect(usuarioTemporalService.query).toHaveBeenCalled();
      expect(usuarioTemporalService.addUsuarioTemporalToCollectionIfMissing).toHaveBeenCalledWith(
        usuarioTemporalCollection,
        ...additionalUsuarioTemporals.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usuarioTemporalsSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Usuario query and add missing value', () => {
      const telefonoPersona: ITelefonoPersona = { id: 13382 };
      const usuario: IUsuario = { id: 544 };
      telefonoPersona.usuario = usuario;

      const usuarioCollection: IUsuario[] = [{ id: 544 }];
      vi.spyOn(usuarioService, 'query').mockReturnValue(of(new HttpResponse({ body: usuarioCollection })));
      const additionalUsuarios = [usuario];
      const expectedCollection: IUsuario[] = [...additionalUsuarios, ...usuarioCollection];
      vi.spyOn(usuarioService, 'addUsuarioToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ telefonoPersona });
      comp.ngOnInit();

      expect(usuarioService.query).toHaveBeenCalled();
      expect(usuarioService.addUsuarioToCollectionIfMissing).toHaveBeenCalledWith(
        usuarioCollection,
        ...additionalUsuarios.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usuariosSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const telefonoPersona: ITelefonoPersona = { id: 13382 };
      const usuarioTemporal: IUsuarioTemporal = { id: 11572 };
      telefonoPersona.usuarioTemporal = usuarioTemporal;
      const usuario: IUsuario = { id: 544 };
      telefonoPersona.usuario = usuario;

      activatedRoute.data = of({ telefonoPersona });
      comp.ngOnInit();

      expect(comp.usuarioTemporalsSharedCollection()).toContainEqual(usuarioTemporal);
      expect(comp.usuariosSharedCollection()).toContainEqual(usuario);
      expect(comp.telefonoPersona).toEqual(telefonoPersona);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITelefonoPersona>();
      const telefonoPersona = { id: 7587 };
      vi.spyOn(telefonoPersonaFormService, 'getTelefonoPersona').mockReturnValue(telefonoPersona);
      vi.spyOn(telefonoPersonaService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ telefonoPersona });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(telefonoPersona);
      saveSubject.complete();

      // THEN
      expect(telefonoPersonaFormService.getTelefonoPersona).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(telefonoPersonaService.update).toHaveBeenCalledWith(expect.objectContaining(telefonoPersona));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITelefonoPersona>();
      const telefonoPersona = { id: 7587 };
      vi.spyOn(telefonoPersonaFormService, 'getTelefonoPersona').mockReturnValue({ id: null });
      vi.spyOn(telefonoPersonaService, 'create').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ telefonoPersona: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(telefonoPersona);
      saveSubject.complete();

      // THEN
      expect(telefonoPersonaFormService.getTelefonoPersona).toHaveBeenCalled();
      expect(telefonoPersonaService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ITelefonoPersona>();
      const telefonoPersona = { id: 7587 };
      vi.spyOn(telefonoPersonaService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ telefonoPersona });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(telefonoPersonaService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUsuarioTemporal', () => {
      it('should forward to usuarioTemporalService', () => {
        const entity = { id: 11572 };
        const entity2 = { id: 379 };
        vi.spyOn(usuarioTemporalService, 'compareUsuarioTemporal');
        comp.compareUsuarioTemporal(entity, entity2);
        expect(usuarioTemporalService.compareUsuarioTemporal).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareUsuario', () => {
      it('should forward to usuarioService', () => {
        const entity = { id: 544 };
        const entity2 = { id: 13162 };
        vi.spyOn(usuarioService, 'compareUsuario');
        comp.compareUsuario(entity, entity2);
        expect(usuarioService.compareUsuario).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
