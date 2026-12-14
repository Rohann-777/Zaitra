import { Component, inject } from '@angular/core';
import { NotificationService, Toast } from '../core/notification.service';
import { Icon } from './icon';

const ICONS: Record<Toast['kind'], string> = { success: 'check', error: 'alert', info: 'sparkle' };

@Component({
  selector: 'app-toasts',
  imports: [Icon],
  template: `
    <div class="toasts" aria-live="polite">
      @for (toast of notifications.toasts(); track toast.id) {
        <div
          class="toast"
          [class]="'toast toast--' + toast.kind"
          [style.--toast-duration]="toast.duration + 'ms'"
          [attr.role]="toast.kind === 'error' ? 'alert' : 'status'"
        >
          <span class="toast__icon"><app-icon [name]="icons[toast.kind]" [size]="16" /></span>
          <span>{{ toast.message }}</span>
          <button type="button" class="toast__close" aria-label="Fermer" (click)="notifications.dismiss(toast.id)">×</button>
        </div>
      }
    </div>
  `,
})
export class Toasts {
  protected readonly notifications = inject(NotificationService);
  protected readonly icons = ICONS;
}
