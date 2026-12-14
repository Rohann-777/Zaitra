import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ThemeService } from './core/theme.service';
import { ConfirmDialog } from './shared/confirm-dialog';
import { Toasts } from './shared/toasts';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Toasts, ConfirmDialog],
  template: `<router-outlet /><app-toasts /><app-confirm-dialog />`,
})
export class App {
  // Instancie le theme des le demarrage (suivi des changements du systeme)
  private readonly theme = inject(ThemeService);
}
