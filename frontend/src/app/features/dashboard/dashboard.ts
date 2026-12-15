import { Component, computed, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { OrderApi, StatisticsApi } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { OrderStatus } from '../../core/models';
import { orderProgress } from '../../core/format';
import { Badge } from '../../shared/badge';
import { CountUp } from '../../shared/count-up';
import { Icon } from '../../shared/icon';

interface Kpi {
  label: string;
  value: number;
  icon: string;
  tone: string;
  link: string;
  query?: Record<string, string>;
}

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe, Badge, Icon, CountUp],
  templateUrl: './dashboard.html',
})
export class Dashboard {
  private readonly orderApi = inject(OrderApi);
  private readonly statsApi = inject(StatisticsApi);
  protected readonly auth = inject(AuthService);

  protected readonly stats = rxResource({ stream: () => this.statsApi.get() });
  protected readonly delayed = rxResource({ stream: () => this.orderApi.delayed() });
  /** Commandes en cours, deja triees par le back-end : les plus urgentes d'abord */
  protected readonly inProgress = rxResource({ stream: () => this.orderApi.inProgress() });
  /** Commandes pas encore en retard mais susceptibles de l'etre */
  protected readonly atRisk = rxResource({ stream: () => this.orderApi.atRisk() });

  protected readonly progress = orderProgress;

  protected readonly kpis = computed<Kpi[]>(() => {
    const s = this.stats.value();
    const count = (status: OrderStatus) => s?.parStatut[status] ?? 0;
    const byStatus = (status: OrderStatus) => ({ link: '/orders', query: { status } });
    return [
      { label: 'À démarrer', value: count('CREEE'), icon: 'orders', tone: 'neutral', ...byStatus('CREEE') },
      { label: 'En production', value: count('EN_PRODUCTION'), icon: 'scissors', tone: 'progress', ...byStatus('EN_PRODUCTION') },
      { label: 'En contrôle qualité', value: count('EN_CONTROLE_QUALITE'), icon: 'shield', tone: 'info', ...byStatus('EN_CONTROLE_QUALITE') },
      { label: 'Prêtes à livrer', value: count('PRETE_LIVRAISON'), icon: 'truck', tone: 'warning', ...byStatus('PRETE_LIVRAISON') },
      { label: 'Livrées', value: count('LIVREE'), icon: 'check', tone: 'success', ...byStatus('LIVREE') },
      { label: 'Non conformes', value: count('NON_CONFORME'), icon: 'x', tone: 'danger', ...byStatus('NON_CONFORME') },
    ];
  });

  protected readonly today = new Date();

  protected readonly greeting = computed(() => {
    const hour = this.today.getHours();
    return hour < 5 || hour >= 18 ? 'Bonsoir' : 'Bonjour';
  });
}
