import { Component, inject } from '@angular/core';
import { ThemeMode, ThemeService } from '../core/theme.service';
import { Icon } from './icon';

/** Selecteur Auto / Clair / Sombre (pastille glissante). */
@Component({
  selector: 'app-theme-toggle',
  imports: [Icon],
  template: `
    <div class="theme-toggle" role="radiogroup" aria-label="Thème" [attr.data-mode]="theme.mode()">
      <span class="theme-toggle__thumb" aria-hidden="true"></span>
      @for (option of options; track option.mode) {
        <button
          type="button"
          role="radio"
          class="theme-toggle__option"
          [class.is-active]="theme.mode() === option.mode"
          [attr.aria-checked]="theme.mode() === option.mode"
          [attr.aria-label]="option.label"
          [title]="option.label"
          (click)="select(option.mode, $event)"
        >
          <app-icon [name]="option.icon" [size]="15" />
        </button>
      }
    </div>
  `,
})
export class ThemeToggle {
  protected readonly theme = inject(ThemeService);

  protected readonly options: { mode: ThemeMode; icon: string; label: string }[] = [
    { mode: 'system', icon: 'monitor', label: 'Thème du système' },
    { mode: 'light', icon: 'sun', label: 'Thème clair' },
    { mode: 'dark', icon: 'moon', label: 'Thème sombre' },
  ];

  protected select(mode: ThemeMode, event: MouseEvent): void {
    const rect = (event.currentTarget as HTMLElement).getBoundingClientRect();
    this.theme.set(mode, { x: rect.left + rect.width / 2, y: rect.top + rect.height / 2 });
  }
}
