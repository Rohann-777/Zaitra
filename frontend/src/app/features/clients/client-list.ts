import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { ClientApi } from '../../core/api.service';
import { apiErrorMessage } from '../../core/api-error';
import { AuthService } from '../../core/auth.service';
import { ConfirmService } from '../../core/confirm.service';
import { Client } from '../../core/models';
import { NotificationService } from '../../core/notification.service';
import { Icon } from '../../shared/icon';
import { Pagination } from '../../shared/pagination';

@Component({
  selector: 'app-client-list',
  imports: [RouterLink, Icon, Pagination],
  template: `
    <header class="page-header">
      <div>
        <p class="eyebrow">Référentiel</p>
        <h1>Clients</h1>
      </div>
      @if (auth.canManage()) {
        <a routerLink="/clients/new" class="btn btn--primary"><app-icon name="plus" /> Nouveau client</a>
      }
    </header>

    <section class="card">
      <div class="toolbar">
        <label class="search-input">
          <app-icon name="search" />
          <input
            type="search"
            placeholder="Rechercher (nom, email, téléphone, ville)…"
            [value]="searchText()"
            (input)="onSearch($any($event.target).value)"
            aria-label="Rechercher un client"
          />
        </label>
      </div>

      @if (clients.error()) {
        <div class="card__body"><div class="alert alert--danger">Impossible de charger les clients.</div></div>
      } @else {
        <div class="table-wrap" [class.is-loading]="clients.isLoading()">
          <table class="table">
            <thead>
              <tr>
                <th>Nom</th>
                <th>Email</th>
                <th>Téléphone</th>
                <th>Adresse</th>
                <th class="actions"></th>
              </tr>
            </thead>
            <tbody>
              @for (c of clients.value()?.content; track c.id) {
                <tr>
                  <td>
                    <span class="cell-with-avatar">
                      <span class="avatar avatar--sm">{{ c.nom.slice(0, 2).toUpperCase() }}</span>
                      <strong>{{ c.nom }}</strong>
                    </span>
                  </td>
                  <td><a [href]="'mailto:' + c.email" class="link">{{ c.email }}</a></td>
                  <td>{{ c.telephone || '—' }}</td>
                  <td>{{ c.adresse || '—' }}</td>
                  <td class="actions">
                    <a routerLink="/orders" [queryParams]="{ search: c.nom }" class="btn btn--ghost btn--sm">Commandes</a>
                    @if (auth.canManage()) {
                      <a [routerLink]="['/clients', c.id, 'edit']" class="icon-btn" title="Modifier" aria-label="Modifier">
                        <app-icon name="edit" />
                      </a>
                      <button
                        type="button"
                        class="icon-btn icon-btn--danger"
                        title="Supprimer"
                        aria-label="Supprimer"
                        [disabled]="deleting() === c.id"
                        (click)="remove(c)"
                      >
                        <app-icon name="trash" />
                      </button>
                    }
                  </td>
                </tr>
              } @empty {
                @if (!clients.isLoading()) {
                  <tr>
                    <td colspan="5" class="empty">
                      {{ search() ? 'Aucun client ne correspond à « ' + search() + ' ».' : 'Aucun client.' }}
                    </td>
                  </tr>
                }
              }
            </tbody>
          </table>
        </div>
        <app-pagination [page]="clients.value()" (pageChange)="page.set($event)" />
      }
    </section>
  `,
})
export class ClientList {
  private readonly api = inject(ClientApi);
  private readonly confirm = inject(ConfirmService);
  private readonly notifications = inject(NotificationService);
  protected readonly auth = inject(AuthService);

  protected readonly page = signal(0);
  protected readonly searchText = signal('');
  protected readonly search = signal('');
  protected readonly deleting = signal<number | null>(null);
  private searchTimer?: ReturnType<typeof setTimeout>;

  protected readonly clients = rxResource({
    params: () => ({ page: this.page(), size: 15, sort: 'nom,asc', search: this.search() }),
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

  protected async remove(client: Client): Promise<void> {
    const ok = await this.confirm.ask({
      title: `Supprimer le client « ${client.nom} » ?`,
      message: 'Cette suppression est définitive. Un client qui a des commandes ne peut pas être supprimé.',
      confirmLabel: 'Supprimer',
    });
    if (!ok) return;
    this.deleting.set(client.id);
    this.api.delete(client.id).subscribe({
      next: () => {
        this.deleting.set(null);
        this.notifications.success(`Client « ${client.nom} » supprimé.`);
        // Revient a la page precedente si on vient de vider la derniere
        if (this.clients.value()?.content.length === 1 && this.page() > 0) {
          this.page.update((p) => p - 1);
        } else {
          this.clients.reload();
        }
      },
      error: (err) => {
        this.deleting.set(null);
        this.notifications.error(apiErrorMessage(err));
      },
    });
  }
}
