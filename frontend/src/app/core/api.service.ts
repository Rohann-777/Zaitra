import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import {
  Client,
  ClientRequest,
  CompleteStepRequest,
  CreateOrderRequest,
  CreateProductRequest,
  Order,
  OrderLineRequest,
  OrderStatus,
  Page,
  Priority,
  Product,
  QualityControlRequest,
  Statistics,
  StepType,
  UpdateOrderRequest,
  UpdateProductRequest,
} from './models';

export interface PageQuery {
  page?: number;
  size?: number;
  sort?: string; // ex : "dateCommande,desc"
  search?: string | null;
}

export interface OrderQuery extends PageQuery {
  status?: OrderStatus | null;
  priority?: Priority | null;
}

/**
 * Spring Data serialise une Page soit "a plat" (PageImpl : content, number, size, ...),
 * soit via PagedModel (content + objet "page"). On normalise les deux formes.
 */
function toPage<T>(raw: any): Page<T> {
  if (raw && raw.page) {
    return {
      content: raw.content ?? [],
      number: raw.page.number,
      size: raw.page.size,
      totalElements: raw.page.totalElements,
      totalPages: raw.page.totalPages,
    };
  }
  return {
    content: raw?.content ?? [],
    number: raw?.number ?? 0,
    size: raw?.size ?? 0,
    totalElements: raw?.totalElements ?? 0,
    totalPages: raw?.totalPages ?? 0,
  };
}

function buildParams(query: object): HttpParams {
  let params = new HttpParams();
  for (const [key, value] of Object.entries(query)) {
    if (value !== null && value !== undefined && value !== '') {
      params = params.set(key, String(value));
    }
  }
  return params;
}

@Injectable({ providedIn: 'root' })
export class ClientApi {
  private readonly http = inject(HttpClient);

  list(query: PageQuery = {}): Observable<Page<Client>> {
    return this.http.get<any>('/api/clients', { params: buildParams(query) }).pipe(map(toPage<Client>));
  }

  /** Tous les clients (listes deroulantes). */
  all(): Observable<Client[]> {
    return this.list({ size: 1000, sort: 'nom,asc' }).pipe(map((p) => p.content));
  }

  get(id: number): Observable<Client> {
    return this.http.get<Client>(`/api/clients/${id}`);
  }

  create(body: ClientRequest): Observable<Client> {
    return this.http.post<Client>('/api/clients', body);
  }

  update(id: number, body: ClientRequest): Observable<Client> {
    return this.http.put<Client>(`/api/clients/${id}`, body);
  }

  /** 409 si le client a des commandes */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/clients/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class ProductApi {
  private readonly http = inject(HttpClient);

  list(query: PageQuery = {}): Observable<Page<Product>> {
    return this.http.get<any>('/api/products', { params: buildParams(query) }).pipe(map(toPage<Product>));
  }

  all(): Observable<Product[]> {
    return this.list({ size: 1000, sort: 'nom,asc' }).pipe(map((p) => p.content));
  }

  get(id: number): Observable<Product> {
    return this.http.get<Product>(`/api/products/${id}`);
  }

  create(body: CreateProductRequest): Observable<Product> {
    return this.http.post<Product>('/api/products', body);
  }

  update(id: number, body: UpdateProductRequest): Observable<Product> {
    return this.http.put<Product>(`/api/products/${id}`, body);
  }

  /** 409 si le produit figure dans une commande */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/products/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class OrderApi {
  private readonly http = inject(HttpClient);

  list(query: OrderQuery = {}): Observable<Page<Order>> {
    return this.http.get<any>('/api/orders', { params: buildParams(query) }).pipe(map(toPage<Order>));
  }

  get(id: number): Observable<Order> {
    return this.http.get<Order>(`/api/orders/${id}`);
  }

  create(body: CreateOrderRequest): Observable<Order> {
    return this.http.post<Order>('/api/orders', body);
  }

  update(id: number, body: UpdateOrderRequest): Observable<Order> {
    return this.http.put<Order>(`/api/orders/${id}`, body);
  }

  /** Remplace toutes les lignes (commande CREEE uniquement) */
  updateLines(id: number, lignes: OrderLineRequest[]): Observable<Order> {
    return this.http.put<Order>(`/api/orders/${id}/lignes`, { lignes });
  }

  /** Passe la commande en ANNULEE (interdit si LIVREE) */
  cancel(id: number): Observable<Order> {
    return this.http.post<Order>(`/api/orders/${id}/cancel`, null);
  }

  /** Suppression definitive (commande CREEE uniquement) */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/orders/${id}`);
  }

  delayed(): Observable<Order[]> {
    return this.http.get<Order[]>('/api/orders/delayed');
  }

  /** Commandes en cours, les plus urgentes d'abord (tableau de bord) */
  inProgress(): Observable<Order[]> {
    return this.http.get<Order[]>('/api/orders/in-progress');
  }

  /** Commandes pas encore en retard mais susceptibles de l'etre */
  atRisk(): Observable<Order[]> {
    return this.http.get<Order[]>('/api/orders/at-risk');
  }

  // --- Workflow de production ---

  startProduction(id: number, responsable: string, dateFinPrevue: string | null = null): Observable<Order> {
    return this.http.post<Order>(`/api/orders/${id}/production/start`, { responsable, dateFinPrevue });
  }

  startStep(id: number, step: StepType, responsable: string, dateFinPrevue: string | null = null): Observable<Order> {
    return this.http.post<Order>(`/api/orders/${id}/production/steps/${step}/start`, { responsable, dateFinPrevue });
  }

  completeStep(id: number, step: StepType, body: CompleteStepRequest): Observable<Order> {
    return this.http.post<Order>(`/api/orders/${id}/production/steps/${step}/complete`, body);
  }

  qualityControl(id: number, body: QualityControlRequest): Observable<Order> {
    return this.http.post<Order>(`/api/orders/${id}/quality-control`, body);
  }

  deliver(id: number, dateLivraisonReelle: string | null = null): Observable<Order> {
    return this.http.post<Order>(`/api/orders/${id}/delivery`, { dateLivraisonReelle });
  }
}

@Injectable({ providedIn: 'root' })
export class StatisticsApi {
  private readonly http = inject(HttpClient);

  get(): Observable<Statistics> {
    return this.http.get<Statistics>('/api/statistics');
  }
}
