import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faArrowLeft, faPencilAlt } from '@fortawesome/free-solid-svg-icons';
import { provideTranslateService } from '@ngx-translate/core';
import { of } from 'rxjs';

import { TelefonoPersonaDetail } from './telefono-persona-detail';

describe('TelefonoPersona Management Detail Component', () => {
  let comp: TelefonoPersonaDetail;
  let fixture: ComponentFixture<TelefonoPersonaDetail>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideTranslateService(),
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./telefono-persona-detail').then(m => m.TelefonoPersonaDetail),
              resolve: { telefonoPersona: () => of({ id: 7587 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    });
    const library = TestBed.inject(FaIconLibrary);
    library.addIcons(faArrowLeft);
    library.addIcons(faPencilAlt);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TelefonoPersonaDetail);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load telefonoPersona on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', TelefonoPersonaDetail);

      // THEN
      expect(instance.telefonoPersona()).toEqual(expect.objectContaining({ id: 7587 }));
    });
  });

  describe('PreviousState', () => {
    it('should navigate to previous state', () => {
      vi.spyOn(globalThis.history, 'back');
      comp.previousState();
      expect(globalThis.history.back).toHaveBeenCalled();
    });
  });
});
