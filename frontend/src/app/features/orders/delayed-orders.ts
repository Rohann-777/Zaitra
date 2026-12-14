import { Component, computed, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { OrderApi } from '../../core/api.service';
import { orderProgress } from '../../core/format';
import { Badge } from '../../shared/badge';
import { Icon } from '../../shared/icon';

@Component({
  selector: 'app-delayed-orders',
  imports: [RouterLink, DatePipe, Badge, Icon],
  template: `
    <header class="page-header">
      <div>
        <p class="eyebrow">Production</p>
        <h1>Commandes en retard</h1>
        <p class="muted">Date de livraison prévue dépassée, commande ni livrée ni annulée.</p>
      </div>
      <button type="button" class="btn btn--ghost" (click)="orders.reload()" [disabled]="orders.isLoading()">Actualiser</button>
    </header>

    <section class="card">
      @if (orders.error()) {
        <div class="card__body"><div class="alert alert--danger">Impossible de charger les retards.</div></div>
      } @else if (orders.isLoading() && !orders.hasValue()) {
        <div class="card__body"><div class="skeleton skeleton--block"></div></div>
      } @else if (sorted().length) {
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>Numéro</th>
                <th>Client</th>
                <th>Livraison prévue</th>
                <th>Retard</th>
                <th>Priorité</th>
                <th>Avancement</th>
                <th>Statut</th>
              </tr>
            </thead>
            <tbody>
              @for (order of sorted(); track order.id) {
                <tr class="row-link" [routerLink]="['/orders', order.id]">
                  <td><a [routerLink]="['/orders', order.id]" class="strong-link">{{ order.numero }}</a></td>
                  <td>{{ order.client.nom }}</td>
                  <td>{{ order.dateLivraisonPrevue | date: 'dd/MM/yyyy' }}</td>
                  <td><span class="delay-chip">+{{ order.retardEnJours }} jour(s)</span></td>
                  <td><app-badge kind="priority" [value]="order.priority" /></td>
                  <td>
                    <span class="mini-progress" [title]="progress(order) + ' %'"><span [style.width.%]="progress(order)"></span></span>
                  </td>
                  <td><app-badge kind="order" [value]="order.status" /></td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      } @else {
        <div class="card__body empty">
          <app-icon name="check" [size]="32" />
          <p>Aucune commande en retard.</p>
        </div>
      }
    </section>
  `,
})
export class DelayedOrders {
  private readonly api = inject(OrderApi);
  protected readonly orders = rxResource({ stream: () => this.api.delayed() });
  protected readonly progress = orderProgress;

  // Les plus gros retards en premier
  protected readonly sorted = computed(() =>
    [...(this.orders.value() ?? [])].sort((a, b) => b.retardEnJours - a.retardEnJours),
  );
}
