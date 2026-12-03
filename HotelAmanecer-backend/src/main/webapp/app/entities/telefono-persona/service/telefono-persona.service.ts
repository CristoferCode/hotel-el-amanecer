import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { serverApiUrl } from 'app/config';
import { createRequestOption } from 'app/core/request';
import { ITelefonoPersona, NewTelefonoPersona } from '../telefono-persona.model';

export type PartialUpdateTelefonoPersona = Partial<ITelefonoPersona> & Pick<ITelefonoPersona, 'id'>;

type RestOf<T extends ITelefonoPersona | NewTelefonoPersona> = Omit<T, 'fechaCreacion' | 'fechaModificacion'> & {
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

export type RestTelefonoPersona = RestOf<ITelefonoPersona>;

export type NewRestTelefonoPersona = RestOf<NewTelefonoPersona>;

export type PartialUpdateRestTelefonoPersona = RestOf<PartialUpdateTelefonoPersona>;

@Service()
export class TelefonoPersonasService {
  readonly telefonoPersonasParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly telefonoPersonasResource = httpResource<RestTelefonoPersona[]>(() => {
    const params = this.telefonoPersonasParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of telefonoPersona that have been fetched. It is updated when the telefonoPersonasResource emits a new value.
   * In case of error while fetching the telefonoPersonas, the signal is set to an empty array.
   */
  readonly telefonoPersonas = computed(() =>
    (this.telefonoPersonasResource.hasValue() ? this.telefonoPersonasResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly resourceUrl = `${serverApiUrl}api/telefono-personas`;

  protected convertValueFromServer(restTelefonoPersona: RestTelefonoPersona): ITelefonoPersona {
    return {
      ...restTelefonoPersona,
      fechaCreacion: restTelefonoPersona.fechaCreacion ? dayjs(restTelefonoPersona.fechaCreacion) : undefined,
      fechaModificacion: restTelefonoPersona.fechaModificacion ? dayjs(restTelefonoPersona.fechaModificacion) : undefined,
    };
  }
}

@Service()
export class TelefonoPersonaService extends TelefonoPersonasService {
  protected readonly http = inject(HttpClient);

  create(telefonoPersona: NewTelefonoPersona): Observable<ITelefonoPersona> {
    const copy = this.convertValueFromClient(telefonoPersona);
    return this.http.post<RestTelefonoPersona>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(telefonoPersona: ITelefonoPersona): Observable<ITelefonoPersona> {
    const copy = this.convertValueFromClient(telefonoPersona);
    return this.http
      .put<RestTelefonoPersona>(`${this.resourceUrl}/${encodeURIComponent(this.getTelefonoPersonaIdentifier(telefonoPersona))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(telefonoPersona: PartialUpdateTelefonoPersona): Observable<ITelefonoPersona> {
    const copy = this.convertValueFromClient(telefonoPersona);
    return this.http
      .patch<RestTelefonoPersona>(`${this.resourceUrl}/${encodeURIComponent(this.getTelefonoPersonaIdentifier(telefonoPersona))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<ITelefonoPersona> {
    return this.http
      .get<RestTelefonoPersona>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<ITelefonoPersona[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTelefonoPersona[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getTelefonoPersonaIdentifier(telefonoPersona: Pick<ITelefonoPersona, 'id'>): number {
    return telefonoPersona.id;
  }

  compareTelefonoPersona(o1: Pick<ITelefonoPersona, 'id'> | null, o2: Pick<ITelefonoPersona, 'id'> | null): boolean {
    return o1 && o2 ? this.getTelefonoPersonaIdentifier(o1) === this.getTelefonoPersonaIdentifier(o2) : o1 === o2;
  }

  addTelefonoPersonaToCollectionIfMissing<Type extends Pick<ITelefonoPersona, 'id'>>(
    telefonoPersonaCollection: Type[],
    ...telefonoPersonasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const telefonoPersonas: Type[] = telefonoPersonasToCheck.filter(
      telefonoPersonaItem => telefonoPersonaItem !== null && telefonoPersonaItem !== undefined,
    );
    if (telefonoPersonas.length > 0) {
      const telefonoPersonaCollectionIdentifiers = telefonoPersonaCollection.map(telefonoPersonaItem =>
        this.getTelefonoPersonaIdentifier(telefonoPersonaItem),
      );
      const telefonoPersonasToAdd = telefonoPersonas.filter(telefonoPersonaItem => {
        const telefonoPersonaIdentifier = this.getTelefonoPersonaIdentifier(telefonoPersonaItem);
        if (telefonoPersonaCollectionIdentifiers.includes(telefonoPersonaIdentifier)) {
          return false;
        }
        telefonoPersonaCollectionIdentifiers.push(telefonoPersonaIdentifier);
        return true;
      });
      return [...telefonoPersonasToAdd, ...telefonoPersonaCollection];
    }
    return telefonoPersonaCollection;
  }

  protected convertValueFromClient<T extends ITelefonoPersona | NewTelefonoPersona | PartialUpdateTelefonoPersona>(
    telefonoPersona: T,
  ): RestOf<T> {
    return {
      ...telefonoPersona,
      fechaCreacion: telefonoPersona.fechaCreacion?.toJSON() ?? null,
      fechaModificacion: telefonoPersona.fechaModificacion?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestTelefonoPersona): ITelefonoPersona {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestTelefonoPersona[]): ITelefonoPersona[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
