import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faArrowLeft, faPencilAlt } from '@fortawesome/free-solid-svg-icons';
import { provideTranslateService } from '@ngx-translate/core';
import { of } from 'rxjs';

import { UsuarioTemporalDetail } from './usuario-temporal-detail';

describe('UsuarioTemporal Management Detail Component', () => {
  let comp: UsuarioTemporalDetail;
  let fixture: ComponentFixture<UsuarioTemporalDetail>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideTranslateService(),
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./usuario-temporal-detail').then(m => m.UsuarioTemporalDetail),
              resolve: { usuarioTemporal: () => of({ id: 11572 }) },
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
    fixture = TestBed.createComponent(UsuarioTemporalDetail);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load usuarioTemporal on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', UsuarioTemporalDetail);

      // THEN
      expect(instance.usuarioTemporal()).toEqual(expect.objectContaining({ id: 11572 }));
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
