import { Component, computed, input } from '@angular/core';
import {
  ORDER_STATUS_LABELS,
  ORDER_STATUS_TONES,
  PRIORITY_LABELS,
  PRIORITY_TONES,
  QUALITY_RESULT_LABELS,
  QUALITY_RESULT_TONES,
  STEP_STATUS_LABELS,
  STEP_STATUS_TONES,
  Tone,
} from '../core/labels';

type BadgeKind = 'order' | 'priority' | 'step' | 'quality';

const LABELS: Record<BadgeKind, Record<string, string>> = {
  order: ORDER_STATUS_LABELS,
  priority: PRIORITY_LABELS,
  step: STEP_STATUS_LABELS,
  quality: QUALITY_RESULT_LABELS,
};

const TONES: Record<BadgeKind, Record<string, Tone>> = {
  order: ORDER_STATUS_TONES,
  priority: PRIORITY_TONES,
  step: STEP_STATUS_TONES,
  quality: QUALITY_RESULT_TONES,
};

/** Pastille coloree pour un statut / une priorite : <app-badge kind="order" [value]="o.status" /> */
@Component({
  selector: 'app-badge',
  template: `<span class="badge" [class]="'badge badge--' + tone()" [class.badge--lg]="large()">
    <span class="badge__dot"></span>{{ label() }}
  </span>`,
})
export class Badge {
  readonly kind = input.required<BadgeKind>();
  readonly value = input.required<string>();
  readonly large = input(false);

  protected readonly label = computed(() => LABELS[this.kind()][this.value()] ?? this.value());
  protected readonly tone = computed(() => TONES[this.kind()][this.value()] ?? 'neutral');
}
