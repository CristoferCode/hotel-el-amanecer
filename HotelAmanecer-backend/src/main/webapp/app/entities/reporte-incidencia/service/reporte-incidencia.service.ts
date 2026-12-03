import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { serverApiUrl } from 'app/config';
import { createRequestOption } from 'app/core/request';
import { IReporteIncidencia, NewReporteIncidencia } from '../reporte-incidencia.model';

export type PartialUpdateReporteIncidencia = Partial<IReporteIncidencia> & Pick<IReporteIncidencia, 'id'>;

type RestOf<T extends IReporteIncidencia | NewReporteIncidencia> = Omit<T, 'fechaCreacion' | 'fechaModificacion'> & {
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

export type RestReporteIncidencia = RestOf<IReporteIncidencia>;

export type NewRestReporteIncidencia = RestOf<NewReporteIncidencia>;

export type PartialUpdateRestReporteIncidencia = RestOf<PartialUpdateReporteIncidencia>;

@Service()
export class ReporteIncidenciasService {
  readonly reporteIncidenciasParams = signal<
    Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined
  >(undefined);
  readonly reporteIncidenciasResource = httpResource<RestReporteIncidencia[]>(() => {
    const params = this.reporteIncidenciasParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of reporteIncidencia that have been fetched. It is updated when the reporteIncidenciasResource emits a new value.
   * In case of error while fetching the reporteIncidencias, the signal is set to an empty array.
   */
  readonly reporteIncidencias = computed(() =>
    (this.reporteIncidenciasResource.hasValue() ? this.reporteIncidenciasResource.value() : []).map(item =>
      this.convertValueFromServer(item),
    ),
  );
  protected readonly resourceUrl = `${serverApiUrl}api/reporte-incidencias`;

  protected convertValueFromServer(restReporteIncidencia: RestReporteIncidencia): IReporteIncidencia {
    return {
      ...restReporteIncidencia,
      fechaCreacion: restReporteIncidencia.fechaCreacion ? dayjs(restReporteIncidencia.fechaCreacion) : undefined,
      fechaModificacion: restReporteIncidencia.fechaModificacion ? dayjs(restReporteIncidencia.fechaModificacion) : undefined,
    };
  }
}

@Service()
export class ReporteIncidenciaService extends ReporteIncidenciasService {
  protected readonly http = inject(HttpClient);

  create(reporteIncidencia: NewReporteIncidencia): Observable<IReporteIncidencia> {
    const copy = this.convertValueFromClient(reporteIncidencia);
    return this.http.post<RestReporteIncidencia>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(reporteIncidencia: IReporteIncidencia): Observable<IReporteIncidencia> {
    const copy = this.convertValueFromClient(reporteIncidencia);
    return this.http
      .put<RestReporteIncidencia>(`${this.resourceUrl}/${encodeURIComponent(this.getReporteIncidenciaIdentifier(reporteIncidencia))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(reporteIncidencia: PartialUpdateReporteIncidencia): Observable<IReporteIncidencia> {
    const copy = this.convertValueFromClient(reporteIncidencia);
    return this.http
      .patch<RestReporteIncidencia>(
        `${this.resourceUrl}/${encodeURIComponent(this.getReporteIncidenciaIdentifier(reporteIncidencia))}`,
        copy,
      )
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IReporteIncidencia> {
    return this.http
      .get<RestReporteIncidencia>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IReporteIncidencia[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestReporteIncidencia[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getReporteIncidenciaIdentifier(reporteIncidencia: Pick<IReporteIncidencia, 'id'>): number {
    return reporteIncidencia.id;
  }

  compareReporteIncidencia(o1: Pick<IReporteIncidencia, 'id'> | null, o2: Pick<IReporteIncidencia, 'id'> | null): boolean {
    return o1 && o2 ? this.getReporteIncidenciaIdentifier(o1) === this.getReporteIncidenciaIdentifier(o2) : o1 === o2;
  }

  addReporteIncidenciaToCollectionIfMissing<Type extends Pick<IReporteIncidencia, 'id'>>(
    reporteIncidenciaCollection: Type[],
    ...reporteIncidenciasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const reporteIncidencias: Type[] = reporteIncidenciasToCheck.filter(
      reporteIncidenciaItem => reporteIncidenciaItem !== null && reporteIncidenciaItem !== undefined,
    );
    if (reporteIncidencias.length > 0) {
      const reporteIncidenciaCollectionIdentifiers = reporteIncidenciaCollection.map(reporteIncidenciaItem =>
        this.getReporteIncidenciaIdentifier(reporteIncidenciaItem),
      );
      const reporteIncidenciasToAdd = reporteIncidencias.filter(reporteIncidenciaItem => {
        const reporteIncidenciaIdentifier = this.getReporteIncidenciaIdentifier(reporteIncidenciaItem);
        if (reporteIncidenciaCollectionIdentifiers.includes(reporteIncidenciaIdentifier)) {
          return false;
        }
        reporteIncidenciaCollectionIdentifiers.push(reporteIncidenciaIdentifier);
        return true;
      });
      return [...reporteIncidenciasToAdd, ...reporteIncidenciaCollection];
    }
    return reporteIncidenciaCollection;
  }

  protected convertValueFromClient<T extends IReporteIncidencia | NewReporteIncidencia | PartialUpdateReporteIncidencia>(
    reporteIncidencia: T,
  ): RestOf<T> {
    return {
      ...reporteIncidencia,
      fechaCreacion: reporteIncidencia.fechaCreacion?.toJSON() ?? null,
      fechaModificacion: reporteIncidencia.fechaModificacion?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestReporteIncidencia): IReporteIncidencia {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestReporteIncidencia[]): IReporteIncidencia[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
