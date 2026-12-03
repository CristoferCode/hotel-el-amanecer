import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT, serverApiUrl } from 'app/config';
import { createRequestOption } from 'app/core/request';
import { IDocumentoPersona, NewDocumentoPersona } from '../documento-persona.model';

export type PartialUpdateDocumentoPersona = Partial<IDocumentoPersona> & Pick<IDocumentoPersona, 'id'>;

type RestOf<T extends IDocumentoPersona | NewDocumentoPersona> = Omit<T, 'fechaVencimiento' | 'fechaCreacion' | 'fechaModificacion'> & {
  fechaVencimiento?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

export type RestDocumentoPersona = RestOf<IDocumentoPersona>;

export type NewRestDocumentoPersona = RestOf<NewDocumentoPersona>;

export type PartialUpdateRestDocumentoPersona = RestOf<PartialUpdateDocumentoPersona>;

@Service()
export class DocumentoPersonasService {
  readonly documentoPersonasParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly documentoPersonasResource = httpResource<RestDocumentoPersona[]>(() => {
    const params = this.documentoPersonasParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of documentoPersona that have been fetched. It is updated when the documentoPersonasResource emits a new value.
   * In case of error while fetching the documentoPersonas, the signal is set to an empty array.
   */
  readonly documentoPersonas = computed(() =>
    (this.documentoPersonasResource.hasValue() ? this.documentoPersonasResource.value() : []).map(item =>
      this.convertValueFromServer(item),
    ),
  );
  protected readonly resourceUrl = `${serverApiUrl}api/documento-personas`;

  protected convertValueFromServer(restDocumentoPersona: RestDocumentoPersona): IDocumentoPersona {
    return {
      ...restDocumentoPersona,
      fechaVencimiento: restDocumentoPersona.fechaVencimiento ? dayjs(restDocumentoPersona.fechaVencimiento) : undefined,
      fechaCreacion: restDocumentoPersona.fechaCreacion ? dayjs(restDocumentoPersona.fechaCreacion) : undefined,
      fechaModificacion: restDocumentoPersona.fechaModificacion ? dayjs(restDocumentoPersona.fechaModificacion) : undefined,
    };
  }
}

@Service()
export class DocumentoPersonaService extends DocumentoPersonasService {
  protected readonly http = inject(HttpClient);

  create(documentoPersona: NewDocumentoPersona): Observable<IDocumentoPersona> {
    const copy = this.convertValueFromClient(documentoPersona);
    return this.http.post<RestDocumentoPersona>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(documentoPersona: IDocumentoPersona): Observable<IDocumentoPersona> {
    const copy = this.convertValueFromClient(documentoPersona);
    return this.http
      .put<RestDocumentoPersona>(`${this.resourceUrl}/${encodeURIComponent(this.getDocumentoPersonaIdentifier(documentoPersona))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(documentoPersona: PartialUpdateDocumentoPersona): Observable<IDocumentoPersona> {
    const copy = this.convertValueFromClient(documentoPersona);
    return this.http
      .patch<RestDocumentoPersona>(`${this.resourceUrl}/${encodeURIComponent(this.getDocumentoPersonaIdentifier(documentoPersona))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IDocumentoPersona> {
    return this.http
      .get<RestDocumentoPersona>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IDocumentoPersona[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestDocumentoPersona[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getDocumentoPersonaIdentifier(documentoPersona: Pick<IDocumentoPersona, 'id'>): number {
    return documentoPersona.id;
  }

  compareDocumentoPersona(o1: Pick<IDocumentoPersona, 'id'> | null, o2: Pick<IDocumentoPersona, 'id'> | null): boolean {
    return o1 && o2 ? this.getDocumentoPersonaIdentifier(o1) === this.getDocumentoPersonaIdentifier(o2) : o1 === o2;
  }

  addDocumentoPersonaToCollectionIfMissing<Type extends Pick<IDocumentoPersona, 'id'>>(
    documentoPersonaCollection: Type[],
    ...documentoPersonasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const documentoPersonas: Type[] = documentoPersonasToCheck.filter(
      documentoPersonaItem => documentoPersonaItem !== null && documentoPersonaItem !== undefined,
    );
    if (documentoPersonas.length > 0) {
      const documentoPersonaCollectionIdentifiers = documentoPersonaCollection.map(documentoPersonaItem =>
        this.getDocumentoPersonaIdentifier(documentoPersonaItem),
      );
      const documentoPersonasToAdd = documentoPersonas.filter(documentoPersonaItem => {
        const documentoPersonaIdentifier = this.getDocumentoPersonaIdentifier(documentoPersonaItem);
        if (documentoPersonaCollectionIdentifiers.includes(documentoPersonaIdentifier)) {
          return false;
        }
        documentoPersonaCollectionIdentifiers.push(documentoPersonaIdentifier);
        return true;
      });
      return [...documentoPersonasToAdd, ...documentoPersonaCollection];
    }
    return documentoPersonaCollection;
  }

  protected convertValueFromClient<T extends IDocumentoPersona | NewDocumentoPersona | PartialUpdateDocumentoPersona>(
    documentoPersona: T,
  ): RestOf<T> {
    return {
      ...documentoPersona,
      fechaVencimiento: documentoPersona.fechaVencimiento?.format(DATE_FORMAT) ?? null,
      fechaCreacion: documentoPersona.fechaCreacion?.toJSON() ?? null,
      fechaModificacion: documentoPersona.fechaModificacion?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestDocumentoPersona): IDocumentoPersona {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestDocumentoPersona[]): IDocumentoPersona[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
