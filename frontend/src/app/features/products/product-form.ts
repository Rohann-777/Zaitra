import { Component, effect, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ProductApi } from '../../core/api.service';
import { apiErrorMessage, apiValidationErrors } from '../../core/api-error';
import { NotificationService } from '../../core/notification.service';
import { Icon } from '../../shared/icon';

@Component({
  selector: 'app-product-form',
  imports: [ReactiveFormsModule, RouterLink, Icon],
  template: `
    <header class="page-header">
      <div>
        <a routerLink="/products" class="back-link"><app-icon name="back" /> Produits</a>
        <h1>{{ id() ? 'Modifier le produit' : 'Nouveau produit' }}</h1>
      </div>
    </header>

    <form [formGroup]="form" (ngSubmit)="submit()" novalidate class="card form-card">
      @if (loading()) {
        <div class="card__body"><div class="skeleton skeleton--block"></div></div>
      } @else {
        <div class="card__body form-grid form-grid--2">
          <label class="field">
            <span class="field__label">Référence *</span>
            <input type="text" formControlName="reference" maxlength="50" placeholder="CHEM-002" [class.is-invalid]="showError('reference')" />
            @if (id()) { <span class="field__hint">La référence n'est pas modifiable.</span> }
            @if (showError('reference')) { <span class="field__error">La référence est obligatoire (50 caractères max)</span> }
            @if (serverErrors()['reference']; as e) { <span class="field__error">{{ e }}</span> }
          </label>

          <label class="field">
            <span class="field__label">Nom *</span>
            <input type="text" formControlName="nom" [class.is-invalid]="showError('nom')" />
            @if (showError('nom')) { <span class="field__error">Le nom est obligatoire</span> }
            @if (serverErrors()['nom']; as e) { <span class="field__error">{{ e }}</span> }
          </label>

          <label class="field field--full">
            <span class="field__label">Description</span>
            <textarea formControlName="description" rows="3"></textarea>
          </label>
        </div>

        @if (error()) {
          <div class="card__body"><div class="alert alert--danger">{{ error() }}</div></div>
        }

        <footer class="card__footer form-actions">
          <a routerLink="/products" class="btn btn--ghost">Annuler</a>
          <button type="submit" class="btn btn--primary" [disabled]="saving()">
            {{ saving() ? 'Enregistrement…' : 'Enregistrer' }}
          </button>
        </footer>
      }
    </form>
  `,
})
export class ProductForm {
  private readonly api = inject(ProductApi);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  readonly id = input<string>();

  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly serverErrors = signal<Record<string, string>>({});

  protected readonly form = inject(FormBuilder).nonNullable.group({
    reference: ['', [Validators.required, Validators.maxLength(50)]],
    nom: ['', Validators.required],
    description: [''],
  });

  constructor() {
    effect(() => {
      const id = this.id();
      if (!id) return;
      this.loading.set(true);
      // UpdateProductRequest ne contient pas la reference : champ verrouille en edition
      this.form.controls.reference.disable();
      this.api.get(Number(id)).subscribe({
        next: (p) => {
          this.form.setValue({ reference: p.reference, nom: p.nom, description: p.description ?? '' });
          this.loading.set(false);
        },
        error: (err) => {
          this.loading.set(false);
          this.error.set(apiErrorMessage(err));
        },
      });
    });
  }

  protected showError(field: 'reference' | 'nom'): boolean {
    const c = this.form.controls[field];
    return c.invalid && c.touched;
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const id = this.id();
    const description = v.description.trim() || null;
    const request = id
      ? this.api.update(Number(id), { nom: v.nom.trim(), description })
      : this.api.create({ reference: v.reference.trim(), nom: v.nom.trim(), description });

    this.saving.set(true);
    this.error.set(null);
    this.serverErrors.set({});
    request.subscribe({
      next: (p) => {
        this.notifications.success(id ? `Produit ${p.reference} mis à jour.` : `Produit ${p.reference} créé.`);
        this.router.navigate(['/products']);
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(apiErrorMessage(err));
        this.serverErrors.set(apiValidationErrors(err));
      },
    });
  }
}
