import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { apiErrorMessage } from '../../core/api-error';
import { Icon } from '../../shared/icon';
import { Logo } from '../../shared/logo';
import { ProductionLine } from '../../shared/production-line';
import { ThemeToggle } from '../../shared/theme-toggle';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, Icon, Logo, ThemeToggle, ProductionLine],
  templateUrl: './login.html',
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly attempts = signal(0);
  protected readonly showPassword = signal(false);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  protected readonly features = [
    { icon: 'layers', title: 'Workflow tracé', text: 'Coupe, couture, finition : chaque étape démarre au bon moment.' },
    { icon: 'shield', title: 'Qualité intégrée', text: 'Contrôle avant livraison, quantités vérifiées à chaque étape.' },
    { icon: 'clock', title: 'Retards visibles', text: 'Les commandes en retard remontent immédiatement.' },
  ];

  // Comptes de demonstration definis dans SecurityConfig
  protected readonly demoAccounts = [
    { username: 'admin', password: 'admin123', role: 'Administrateur' },
    { username: 'manager', password: 'manager123', role: 'Responsable' },
    { username: 'operator', password: 'operator123', role: 'Opérateur' },
    { username: 'user', password: 'user123', role: 'Consultation' },
  ];

  protected fill(username: string, password: string): void {
    this.form.setValue({ username, password });
    this.submit();
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    const { username, password } = this.form.getRawValue();
    this.auth.login(username, password).subscribe({
      next: () => {
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') || '/';
        this.router.navigateByUrl(returnUrl);
      },
      error: (err) => {
        this.loading.set(false);
        this.attempts.update((n) => n + 1);
        this.error.set(apiErrorMessage(err, 'Identifiants invalides.'));
      },
    });
  }
}
