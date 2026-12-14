import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { ProductApi } from '../../core/api.service';
import { apiErrorMessage } from '../../core/api-error';
import { AuthService } from '../../core/auth.service';
import { ConfirmService } from '../../core/confirm.service';
import { Product } from '../../core/models';
import { NotificationService } from '../../core/notification.service';
import { Icon } from '../../shared/icon';
import { Pagination } from '../../shared/pagination';

@Component({
  selector: 'app-product-list',
  imports: [RouterLink, Icon, Pagination],
  template: `
    <header class="page-header">
      <div>
        <p class="eyebrow">Référentiel</p>
        <h1>Produits</h1>
      </div>
      @if (auth.canManage()) {
        <a routerLink="/products/new" class="btn btn--primary"><app-icon name="plus" /> Nouveau produit</a>
      }
    </header>

    <section class="card">
      <div class="toolbar">
        <label class="search-input">
          <app-icon name="search" />
          <input
            type="search"
            placeholder="Rechercher (référence, nom, description)…"
            [value]="searchText()"
            (input)="onSearch($any($event.target).value)"
            aria-label="Rechercher un produit"
          />
        </label>
      </div>

      @if (products.error()) {
        <div class="card__body"><div class="alert alert--danger">Impossible de charger les produits.</div></div>
      } @else {
        <div class="table-wrap" [class.is-loading]="products.isLoading()">
          <table class="table">
            <thead>
              <tr>
                <th>Référence</th>
                <th>Nom</th>
                <th>Description</th>
                <th class="actions"></th>
              </tr>
            </thead>
            <tbody>
              @for (p of products.value()?.content; track p.id) {
                <tr>
                  <td><code class="ref">{{ p.reference }}</code></td>
                  <td><strong>{{ p.nom }}</strong></td>
                  <td class="muted">{{ p.description || '—' }}</td>
                  <td class="actions">
                    @if (auth.canManage()) {
                      <a [routerLink]="['/products', p.id, 'edit']" class="icon-btn" title="Modifier" aria-label="Modifier">
                        <app-icon name="edit" />
                      </a>
                      <button
                        type="button"
                        class="icon-btn icon-btn--danger"
                        title="Supprimer"
                        aria-label="Supprimer"
                        [disabled]="deleting() === p.id"
                        (click)="remove(p)"
                      >
                        <app-icon name="trash" />
                      </button>
                    }
                  </td>
                </tr>
              } @empty {
                @if (!products.isLoading()) {
                  <tr>
                    <td colspan="4" class="empty">
                      {{ search() ? 'Aucun produit ne correspond à « ' + search() + ' ».' : 'Aucun produit.' }}
                    </td>
                  </tr>
                }
              }
            </tbody>
          </table>
        </div>
        <app-pagination [page]="products.value()" (pageChange)="page.set($event)" />
      }
    </section>
  `,
})
export class ProductList {
  private readonly api = inject(ProductApi);
  private readonly confirm = inject(ConfirmService);
  private readonly notifications = inject(NotificationService);
  protected readonly auth = inject(AuthService);

  protected readonly page = signal(0);
  protected readonly searchText = signal('');
  protected readonly search = signal('');
  protected readonly deleting = signal<number | null>(null);
  private searchTimer?: ReturnType<typeof setTimeout>;

  protected readonly products = rxResource({
    params: () => ({ page: this.page(), size: 15, sort: 'reference,asc', search: this.search() }),
    stream: ({ params }) => this.api.list(params),
  });

  protected onSearch(value: string): void {
    this.searchText.set(value);
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => {
      this.page.set(0);
      this.search.set(value.trim());
    }, 300);
  }

  protected async remove(product: Product): Promise<void> {
    const ok = await this.confirm.ask({
      title: `Supprimer le produit ${product.reference} ?`,
      message: 'Cette suppression est définitive. Un produit présent dans une commande ne peut pas être supprimé.',
      confirmLabel: 'Supprimer',
    });
    if (!ok) return;
    this.deleting.set(product.id);
    this.api.delete(product.id).subscribe({
      next: () => {
        this.deleting.set(null);
        this.notifications.success(`Produit ${product.reference} supprimé.`);
        if (this.products.value()?.content.length === 1 && this.page() > 0) {
          this.page.update((p) => p - 1);
        } else {
          this.products.reload();
        }
      },
      error: (err) => {
        this.deleting.set(null);
        this.notifications.error(apiErrorMessage(err));
      },
    });
  }
}
