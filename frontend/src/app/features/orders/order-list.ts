import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { OrderApi } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { ORDER_STATUS_LABELS, PRIORITY_LABELS } from '../../core/labels';
import { ORDER_STATUSES, OrderStatus, PRIORITIES, Priority } from '../../core/models';
import { orderProgress, orderTotalAmount, orderTotalQuantity } from '../../core/format';
import { Badge } from '../../shared/badge';
import { Icon } from '../../shared/icon';
import { Pagination } from '../../shared/pagination';

const PAGE_SIZE = 10;

@Component({
  selector: 'app-order-list',
  imports: [RouterLink, DatePipe, DecimalPipe, Badge, Icon, Pagination],
  templateUrl: './order-list.html',
})
export class OrderList {
  private readonly api = inject(OrderApi);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  // Parametres d'URL (?status=...&priority=...&search=...&page=...&sort=...)
  readonly status = input<OrderStatus | undefined>();
  readonly priority = input<Priority | undefined>();
  readonly search = input<string | undefined>();
  readonly page = input<string | undefined>();
  readonly sort = input<string | undefined>();

  protected readonly statuses = ORDER_STATUSES;
  protected readonly priorities = PRIORITIES;
  protected readonly statusLabels = ORDER_STATUS_LABELS;
  protected readonly priorityLabels = PRIORITY_LABELS;

  protected readonly searchText = signal('');
  private searchTimer?: ReturnType<typeof setTimeout>;

  protected readonly sortValue = computed(() => this.sort() ?? 'id,desc');
  protected readonly sortField = computed(() => this.sortValue().split(',')[0]);
  protected readonly sortDir = computed(() => this.sortValue().split(',')[1] ?? 'asc');

  protected readonly orders = rxResource({
    params: () => ({
      status: this.status() ?? null,
      priority: this.priority() ?? null,
      search: this.search() ?? null,
      page: Number(this.page() ?? 0),
      size: PAGE_SIZE,
      sort: this.sortValue(),
    }),
    stream: ({ params }) => this.api.list(params),
  });

  protected readonly hasFilters = computed(() => !!(this.status() || this.priority() || this.search()));

  protected readonly progress = orderProgress;
  protected readonly totalQuantity = orderTotalQuantity;
  protected readonly totalAmount = orderTotalAmount;

  constructor() {
    // Le champ de recherche reflete l'URL (navigation arriere, lien partage...)
    effect(() => this.searchText.set(this.search() ?? ''));
  }

  protected onSearch(value: string): void {
    this.searchText.set(value);
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => this.navigate({ search: value.trim() || null, page: null }), 300);
  }

  protected setStatus(value: string): void {
    this.navigate({ status: value || null, page: null });
  }

  protected setPriority(value: string): void {
    this.navigate({ priority: value || null, page: null });
  }

  protected goToPage(page: number): void {
    this.navigate({ page: page || null });
  }

  protected toggleSort(field: string): void {
    const dir = this.sortField() === field && this.sortDir() === 'asc' ? 'desc' : 'asc';
    this.navigate({ sort: `${field},${dir}`, page: null });
  }

  protected sortIndicator(field: string): string {
    if (this.sortField() !== field) return '';
    return this.sortDir() === 'asc' ? '▲' : '▼';
  }

  protected resetFilters(): void {
    this.searchText.set('');
    this.router.navigate([], { queryParams: {} });
  }

  private navigate(queryParams: Record<string, string | number | null>): void {
    this.router.navigate([], { queryParams, queryParamsHandling: 'merge', replaceUrl: true });
  }
}
