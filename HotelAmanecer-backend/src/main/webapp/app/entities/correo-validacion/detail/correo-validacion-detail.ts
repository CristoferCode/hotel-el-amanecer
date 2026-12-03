import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { Alert, AlertError } from 'app/shared/alert';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { ICorreoValidacion } from '../correo-validacion.model';

@Component({
  selector: 'jhi-correo-validacion-detail',
  templateUrl: './correo-validacion-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, RouterLink, FormatMediumDatetimePipe],
})
export class CorreoValidacionDetail {
  readonly correoValidacion = input<ICorreoValidacion | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
