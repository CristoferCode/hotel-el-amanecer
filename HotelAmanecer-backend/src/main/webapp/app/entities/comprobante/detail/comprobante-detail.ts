import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { Alert, AlertError } from 'app/shared/alert';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { IComprobante } from '../comprobante.model';

@Component({
  selector: 'jhi-comprobante-detail',
  templateUrl: './comprobante-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, RouterLink, FormatMediumDatetimePipe],
})
export class ComprobanteDetail {
  readonly comprobante = input<IComprobante | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
