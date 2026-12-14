import { Component, effect, ElementRef, inject, viewChild } from '@angular/core';
import { ConfirmService } from '../core/confirm.service';
import { Icon } from './icon';

@Component({
  selector: 'app-confirm-dialog',
  imports: [Icon],
  template: `
    <dialog #dialog class="dialog" (close)="confirm.close(false)" (click)="onBackdropClick($event)" aria-labelledby="confirm-title">
      @if (confirm.current(); as c) {
        <div class="dialog__body">
          <span class="dialog__icon" [class.dialog__icon--danger]="c.tone !== 'primary'">
            <app-icon [name]="c.tone === 'primary' ? 'check' : 'alert'" [size]="20" />
          </span>
          <div>
            <h2 id="confirm-title">{{ c.title }}</h2>
            <p class="muted">{{ c.message }}</p>
          </div>
        </div>
        <div class="dialog__actions">
          <button type="button" class="btn btn--ghost" (click)="confirm.close(false)">Retour</button>
          <button
            type="button"
            class="btn"
            [class.btn--danger]="c.tone !== 'primary'"
            [class.btn--primary]="c.tone === 'primary'"
            (click)="confirm.close(true)"
            autofocus
          >
            {{ c.confirmLabel ?? 'Confirmer' }}
          </button>
        </div>
      }
    </dialog>
  `,
})
export class ConfirmDialog {
  protected readonly confirm = inject(ConfirmService);
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  constructor() {
    effect(() => {
      const el = this.dialog().nativeElement;
      if (this.confirm.current()) {
        if (!el.open) el.showModal();
      } else if (el.open) {
        el.close();
      }
    });
  }

  /** Un clic sur le fond (hors du contenu) ferme la boite */
  protected onBackdropClick(event: MouseEvent): void {
    if (event.target === this.dialog().nativeElement) {
      this.confirm.close(false);
    }
  }
}
