import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { Alert, AlertError } from 'app/shared/alert';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { ITelefonoPersona } from '../telefono-persona.model';

@Component({
  selector: 'jhi-telefono-persona-detail',
  templateUrl: './telefono-persona-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, RouterLink, FormatMediumDatetimePipe],
})
export class TelefonoPersonaDetail {
  readonly telefonoPersona = input<ITelefonoPersona | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
