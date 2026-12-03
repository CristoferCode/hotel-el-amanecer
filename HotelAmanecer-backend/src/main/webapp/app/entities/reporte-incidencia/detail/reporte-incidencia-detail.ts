import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { Alert, AlertError } from 'app/shared/alert';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { IReporteIncidencia } from '../reporte-incidencia.model';

@Component({
  selector: 'jhi-reporte-incidencia-detail',
  templateUrl: './reporte-incidencia-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, RouterLink, FormatMediumDatetimePipe],
})
export class ReporteIncidenciaDetail {
  readonly reporteIncidencia = input<IReporteIncidencia | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
