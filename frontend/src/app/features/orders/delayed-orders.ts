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
      <button type="button" class="btn btn--ghost" (click)="reload()" [disabled]="orders.isLoading()">Actualiser</button>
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

    <section class="card">
      <header class="card__header">
        <h2><app-icon name="clock" /> Susceptibles d'être livrées en retard</h2>
      </header>
      <p class="card__hint">
        Pas encore en retard, mais l'avancement de la production (ou un contrôle non conforme) laisse prévoir un dépassement.
      </p>
      @if (atRisk.value()?.length) {
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>Numéro</th>
                <th>Client</th>
                <th>Livraison prévue</th>
                <th>Livraison estimée</th>
                <th>Priorité</th>
                <th>Statut</th>
              </tr>
            </thead>
            <tbody>
              @for (order of atRisk.value(); track order.id) {
                <tr class="row-link" [routerLink]="['/orders', order.id]">
                  <td><a [routerLink]="['/orders', order.id]" class="strong-link">{{ order.numero }}</a></td>
                  <td>{{ order.client.nom }}</td>
                  <td>{{ order.dateLivraisonPrevue | date: 'dd/MM/yyyy' }}</td>
                  <td>
                    @if (order.datePrevisionnelleLivraison) {
                      {{ order.datePrevisionnelleLivraison | date: 'dd/MM/yyyy' }}
                      <span class="risk-chip">+{{ order.retardPrevisionnelJours }} j</span>
                    } @else {
                      <span class="text-danger">Livraison bloquée</span>
                    }
                  </td>
                  <td><app-badge kind="priority" [value]="order.priority" /></td>
                  <td><app-badge kind="order" [value]="order.status" /></td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      } @else if (!atRisk.isLoading()) {
        <div class="card__body empty">
          <app-icon name="check" [size]="32" />
          <p>Aucune commande à risque.</p>
        </div>
      }
    </section>
  `,
})
export class DelayedOrders {
  private readonly api = inject(OrderApi);
  protected readonly orders = rxResource({ stream: () => this.api.delayed() });
  protected readonly atRisk = rxResource({ stream: () => this.api.atRisk() });
  protected readonly progress = orderProgress;

  // Ordre du back-end : les plus urgentes d'abord (cahier des charges), puis la plus ancienne echeance
  protected readonly sorted = computed(() => this.orders.value() ?? []);

  protected reload(): void {
    this.orders.reload();
    this.atRisk.reload();
  }
}
