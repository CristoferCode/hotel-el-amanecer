import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { serverApiUrl } from 'app/config';
import { createRequestOption } from 'app/core/request';
import { IUsuarioTemporal, NewUsuarioTemporal } from '../usuario-temporal.model';

export type PartialUpdateUsuarioTemporal = Partial<IUsuarioTemporal> & Pick<IUsuarioTemporal, 'id'>;

type RestOf<T extends IUsuarioTemporal | NewUsuarioTemporal> = Omit<T, 'fechaCreacion' | 'fechaModificacion'> & {
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

export type RestUsuarioTemporal = RestOf<IUsuarioTemporal>;

export type NewRestUsuarioTemporal = RestOf<NewUsuarioTemporal>;

export type PartialUpdateRestUsuarioTemporal = RestOf<PartialUpdateUsuarioTemporal>;

@Service()
export class UsuarioTemporalsService {
  readonly usuarioTemporalsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly usuarioTemporalsResource = httpResource<RestUsuarioTemporal[]>(() => {
    const params = this.usuarioTemporalsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of usuarioTemporal that have been fetched. It is updated when the usuarioTemporalsResource emits a new value.
   * In case of error while fetching the usuarioTemporals, the signal is set to an empty array.
   */
  readonly usuarioTemporals = computed(() =>
    (this.usuarioTemporalsResource.hasValue() ? this.usuarioTemporalsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly resourceUrl = `${serverApiUrl}api/usuario-temporals`;

  protected convertValueFromServer(restUsuarioTemporal: RestUsuarioTemporal): IUsuarioTemporal {
    return {
      ...restUsuarioTemporal,
      fechaCreacion: restUsuarioTemporal.fechaCreacion ? dayjs(restUsuarioTemporal.fechaCreacion) : undefined,
      fechaModificacion: restUsuarioTemporal.fechaModificacion ? dayjs(restUsuarioTemporal.fechaModificacion) : undefined,
    };
  }
}

@Service()
export class UsuarioTemporalService extends UsuarioTemporalsService {
  protected readonly http = inject(HttpClient);

  create(usuarioTemporal: NewUsuarioTemporal): Observable<IUsuarioTemporal> {
    const copy = this.convertValueFromClient(usuarioTemporal);
    return this.http.post<RestUsuarioTemporal>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(usuarioTemporal: IUsuarioTemporal): Observable<IUsuarioTemporal> {
    const copy = this.convertValueFromClient(usuarioTemporal);
    return this.http
      .put<RestUsuarioTemporal>(`${this.resourceUrl}/${encodeURIComponent(this.getUsuarioTemporalIdentifier(usuarioTemporal))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(usuarioTemporal: PartialUpdateUsuarioTemporal): Observable<IUsuarioTemporal> {
    const copy = this.convertValueFromClient(usuarioTemporal);
    return this.http
      .patch<RestUsuarioTemporal>(`${this.resourceUrl}/${encodeURIComponent(this.getUsuarioTemporalIdentifier(usuarioTemporal))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IUsuarioTemporal> {
    return this.http
      .get<RestUsuarioTemporal>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IUsuarioTemporal[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestUsuarioTemporal[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getUsuarioTemporalIdentifier(usuarioTemporal: Pick<IUsuarioTemporal, 'id'>): number {
    return usuarioTemporal.id;
  }

  compareUsuarioTemporal(o1: Pick<IUsuarioTemporal, 'id'> | null, o2: Pick<IUsuarioTemporal, 'id'> | null): boolean {
    return o1 && o2 ? this.getUsuarioTemporalIdentifier(o1) === this.getUsuarioTemporalIdentifier(o2) : o1 === o2;
  }

  addUsuarioTemporalToCollectionIfMissing<Type extends Pick<IUsuarioTemporal, 'id'>>(
    usuarioTemporalCollection: Type[],
    ...usuarioTemporalsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const usuarioTemporals: Type[] = usuarioTemporalsToCheck.filter(
      usuarioTemporalItem => usuarioTemporalItem !== null && usuarioTemporalItem !== undefined,
    );
    if (usuarioTemporals.length > 0) {
      const usuarioTemporalCollectionIdentifiers = usuarioTemporalCollection.map(usuarioTemporalItem =>
        this.getUsuarioTemporalIdentifier(usuarioTemporalItem),
      );
      const usuarioTemporalsToAdd = usuarioTemporals.filter(usuarioTemporalItem => {
        const usuarioTemporalIdentifier = this.getUsuarioTemporalIdentifier(usuarioTemporalItem);
        if (usuarioTemporalCollectionIdentifiers.includes(usuarioTemporalIdentifier)) {
          return false;
        }
        usuarioTemporalCollectionIdentifiers.push(usuarioTemporalIdentifier);
        return true;
      });
      return [...usuarioTemporalsToAdd, ...usuarioTemporalCollection];
    }
    return usuarioTemporalCollection;
  }

  protected convertValueFromClient<T extends IUsuarioTemporal | NewUsuarioTemporal | PartialUpdateUsuarioTemporal>(
    usuarioTemporal: T,
  ): RestOf<T> {
    return {
      ...usuarioTemporal,
      fechaCreacion: usuarioTemporal.fechaCreacion?.toJSON() ?? null,
      fechaModificacion: usuarioTemporal.fechaModificacion?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestUsuarioTemporal): IUsuarioTemporal {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestUsuarioTemporal[]): IUsuarioTemporal[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
