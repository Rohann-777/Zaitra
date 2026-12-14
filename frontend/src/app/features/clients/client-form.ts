import { Component, effect, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ClientApi } from '../../core/api.service';
import { apiErrorMessage, apiValidationErrors } from '../../core/api-error';
import { NotificationService } from '../../core/notification.service';
import { Icon } from '../../shared/icon';

@Component({
  selector: 'app-client-form',
  imports: [ReactiveFormsModule, RouterLink, Icon],
  template: `
    <header class="page-header">
      <div>
        <a routerLink="/clients" class="back-link"><app-icon name="back" /> Clients</a>
        <h1>{{ id() ? 'Modifier le client' : 'Nouveau client' }}</h1>
      </div>
    </header>

    <form [formGroup]="form" (ngSubmit)="submit()" novalidate class="card form-card">
      @if (loading()) {
        <div class="card__body"><div class="skeleton skeleton--block"></div></div>
      } @else {
        <div class="card__body form-grid form-grid--2">
          <label class="field">
            <span class="field__label">Nom *</span>
            <input type="text" formControlName="nom" [class.is-invalid]="showError('nom')" />
            @if (showError('nom')) { <span class="field__error">Le nom est obligatoire</span> }
            @if (serverErrors()['nom']; as e) { <span class="field__error">{{ e }}</span> }
          </label>

          <label class="field">
            <span class="field__label">Email *</span>
            <input type="email" formControlName="email" [class.is-invalid]="showError('email')" />
            @if (showError('email')) { <span class="field__error">Un email valide est obligatoire</span> }
            @if (serverErrors()['email']; as e) { <span class="field__error">{{ e }}</span> }
          </label>

          <label class="field">
            <span class="field__label">Téléphone</span>
            <input type="tel" formControlName="telephone" />
          </label>

          <label class="field">
            <span class="field__label">Adresse</span>
            <input type="text" formControlName="adresse" />
          </label>
        </div>

        @if (error()) {
          <div class="card__body"><div class="alert alert--danger">{{ error() }}</div></div>
        }

        <footer class="card__footer form-actions">
          <a routerLink="/clients" class="btn btn--ghost">Annuler</a>
          <button type="submit" class="btn btn--primary" [disabled]="saving()">
            {{ saving() ? 'Enregistrement…' : 'Enregistrer' }}
          </button>
        </footer>
      }
    </form>
  `,
})
export class ClientForm {
  private readonly api = inject(ClientApi);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  /** :id de la route en mode edition */
  readonly id = input<string>();

  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly serverErrors = signal<Record<string, string>>({});

  protected readonly form = inject(FormBuilder).nonNullable.group({
    nom: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    telephone: [''],
    adresse: [''],
  });

  constructor() {
    effect(() => {
      const id = this.id();
      if (!id) return;
      this.loading.set(true);
      this.api.get(Number(id)).subscribe({
        next: (c) => {
          this.form.setValue({ nom: c.nom, email: c.email, telephone: c.telephone ?? '', adresse: c.adresse ?? '' });
          this.loading.set(false);
        },
        error: (err) => {
          this.loading.set(false);
          this.error.set(apiErrorMessage(err));
        },
      });
    });
  }

  protected showError(field: 'nom' | 'email'): boolean {
    const c = this.form.controls[field];
    return c.invalid && c.touched;
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body = {
      nom: v.nom.trim(),
      email: v.email.trim(),
      telephone: v.telephone.trim() || null,
      adresse: v.adresse.trim() || null,
    };
    const id = this.id();
    this.saving.set(true);
    this.error.set(null);
    this.serverErrors.set({});
    (id ? this.api.update(Number(id), body) : this.api.create(body)).subscribe({
      next: (c) => {
        this.notifications.success(id ? `Client « ${c.nom} » mis à jour.` : `Client « ${c.nom} » créé.`);
        this.router.navigate(['/clients']);
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(apiErrorMessage(err));
        this.serverErrors.set(apiValidationErrors(err));
      },
    });
  }
}
