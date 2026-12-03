import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { Alert, AlertError } from 'app/shared/alert';
import { FormatMediumDatePipe, FormatMediumDatetimePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { IDocumentoPersona } from '../documento-persona.model';

@Component({
  selector: 'jhi-documento-persona-detail',
  templateUrl: './documento-persona-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, RouterLink, FormatMediumDatetimePipe, FormatMediumDatePipe],
})
export class DocumentoPersonaDetail {
  readonly documentoPersona = input<IDocumentoPersona | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
