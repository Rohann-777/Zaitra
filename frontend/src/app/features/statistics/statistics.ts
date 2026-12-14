import { Component, computed, inject, signal } from '@angular/core';
import { DecimalPipe, PercentPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { StatisticsApi } from '../../core/api.service';
import { ORDER_STATUS_LABELS, PRIORITY_LABELS } from '../../core/labels';
import { ORDER_STATUSES, PRIORITIES } from '../../core/models';
import { CountUp } from '../../shared/count-up';

interface BarRow {
  key: string;
  label: string;
  value: number;
  share: number; // part du total (0..1)
  width: number; // largeur relative au max (0..100)
  query: Record<string, string>;
}

@Component({
  selector: 'app-statistics',
  imports: [RouterLink, DecimalPipe, PercentPipe, CountUp],
  templateUrl: './statistics.html',
  styleUrl: './statistics.css',
})
export class Statistics {
  private readonly api = inject(StatisticsApi);
  protected readonly stats = rxResource({ stream: () => this.api.get() });
  protected readonly showTable = signal(false);

  protected readonly byStatus = computed<BarRow[]>(() => {
    const s = this.stats.value();
    if (!s) return [];
    return toRows(
      ORDER_STATUSES.map((k) => ({ key: k, label: ORDER_STATUS_LABELS[k], value: s.parStatut[k] ?? 0, query: { status: k } })),
    );
  });

  protected readonly byPriority = computed<BarRow[]>(() => {
    const s = this.stats.value();
    if (!s) return [];
    return toRows(
      PRIORITIES.map((k) => ({ key: k, label: PRIORITY_LABELS[k], value: s.parPriorite[k] ?? 0, query: { priority: k } })),
    );
  });

  protected readonly kpis = computed(() => {
    const s = this.stats.value();
    if (!s) return null;
    const delivered = s.parStatut.LIVREE ?? 0;
    const conform = delivered + (s.parStatut.PRETE_LIVRAISON ?? 0);
    const controlled = conform + (s.parStatut.NON_CONFORME ?? 0);
    const active = s.total - delivered - (s.parStatut.ANNULEE ?? 0);
    return {
      total: s.total,
      active,
      delayed: s.enRetard,
      delayedShare: active ? s.enRetard / active : 0,
      deliveredShare: s.total ? delivered / s.total : 0,
      conformity: controlled ? conform / controlled : null,
    };
  });
}

function toRows(items: Omit<BarRow, 'share' | 'width'>[]): BarRow[] {
  const total = items.reduce((sum, i) => sum + i.value, 0);
  const max = Math.max(1, ...items.map((i) => i.value));
  return items.map((i) => ({ ...i, share: total ? i.value / total : 0, width: (i.value / max) * 100 }));
}
