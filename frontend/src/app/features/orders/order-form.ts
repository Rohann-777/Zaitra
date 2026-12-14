import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { Observable, switchMap } from 'rxjs';
import { DecimalPipe } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { rxResource, toSignal } from '@angular/core/rxjs-interop';
import { ClientApi, OrderApi, ProductApi } from '../../core/api.service';
import { apiErrorMessage, apiValidationErrors } from '../../core/api-error';
import { NotificationService } from '../../core/notification.service';
import { PRIORITY_LABELS } from '../../core/labels';
import { Order, OrderLineRequest, PRIORITIES, Priority } from '../../core/models';
import { todayIso } from '../../core/format';
import { Icon } from '../../shared/icon';

const SIZES = ['XS', 'S', 'M', 'L', 'XL', 'XXL', '2 ans', '4 ans', '6 ans', '8 ans', '10 ans', '12 ans'];

@Component({
  selector: 'app-order-form',
  imports: [ReactiveFormsModule, RouterLink, DecimalPipe, Icon],
  templateUrl: './order-form.html',
})
export class OrderForm {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly orderApi = inject(OrderApi);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  private readonly clientApi = inject(ClientApi);
  private readonly productApi = inject(ProductApi);

  protected readonly clients = rxResource({ stream: () => this.clientApi.all() });
  protected readonly products = rxResource({ stream: () => this.productApi.all() });

  protected readonly priorities = PRIORITIES;
  protected readonly priorityLabels = PRIORITY_LABELS;
  protected readonly sizes = SIZES;
  protected readonly minDate = todayIso(1); // @Future cote back-end

  /** :id de la route en mode modification (/orders/:id/edit) */
  readonly id = input<string>();
  protected readonly numero = signal<string | null>(null);
  protected readonly loading = signal(false);

  protected readonly saving = signal(false);
  protected readonly serverError = signal<string | null>(null);
  protected readonly serverFieldErrors = signal<Record<string, string>>({});

  protected readonly form = this.fb.group({
    clientId: this.fb.control<number | null>(null, Validators.required),
    dateLivraisonPrevue: [todayIso(14), Validators.required],
    priority: this.fb.control<Priority>('NORMALE', Validators.required),
    lignes: this.fb.array([this.newLine()]),
  });

  private readonly formValue = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  protected readonly totals = computed(() => {
    const lignes = this.formValue().lignes ?? [];
    let pieces = 0;
    let amount = 0;
    for (const l of lignes) {
      const q = Number(l?.quantite) || 0;
      pieces += q;
      amount += q * (Number(l?.prixUnitaire) || 0);
    }
    return { pieces, amount };
  });

  constructor() {
    effect(() => {
      const id = this.id();
      if (id) {
        untracked(() => this.loadForEdit(Number(id)));
      }
    });
  }

  get lignes(): FormArray<FormGroup> {
    return this.form.controls.lignes as unknown as FormArray<FormGroup>;
  }

  protected lineTotal(index: number): number {
    const l = this.formValue().lignes?.[index];
    return (Number(l?.quantite) || 0) * (Number(l?.prixUnitaire) || 0);
  }

  protected addLine(): void {
    this.form.controls.lignes.push(this.newLine());
  }

  protected removeLine(index: number): void {
    if (this.form.controls.lignes.length > 1) {
      this.form.controls.lignes.removeAt(index);
    }
  }

  protected invalid(path: string): boolean {
    const control = this.form.get(path);
    return !!control && control.invalid && (control.touched || control.dirty);
  }

  protected serverErrorFor(field: string): string | null {
    return this.serverFieldErrors()[field] ?? null;
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    const lignes: OrderLineRequest[] = value.lignes.map((l) => ({
      productId: Number(l.productId),
      quantite: Number(l.quantite),
      taille: l.taille?.trim() || null,
      couleur: l.couleur?.trim() || null,
      prixUnitaire: Number(l.prixUnitaire),
    }));

    const id = this.id();
    // Creation : un seul appel. Modification : en-tete (date, priorite) puis lignes.
    const request: Observable<Order> = id
      ? this.orderApi
          .update(Number(id), { dateLivraisonPrevue: value.dateLivraisonPrevue, priority: value.priority })
          .pipe(switchMap(() => this.orderApi.updateLines(Number(id), lignes)))
      : this.orderApi.create({
          clientId: value.clientId!,
          dateLivraisonPrevue: value.dateLivraisonPrevue,
          priority: value.priority,
          lignes,
        });

    this.saving.set(true);
    this.serverError.set(null);
    this.serverFieldErrors.set({});
    request.subscribe({
      next: (order) => {
        this.notifications.success(id ? `Commande ${order.numero} mise à jour.` : `Commande ${order.numero} créée.`);
        this.router.navigate(['/orders', order.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverError.set(apiErrorMessage(err));
        this.serverFieldErrors.set(apiValidationErrors(err));
      },
    });
  }

  private loadForEdit(id: number): void {
    this.loading.set(true);
    this.orderApi.get(id).subscribe({
      next: (order) => {
        if (order.status !== 'CREEE') {
          this.notifications.info('La production a démarré : les lignes ne sont plus modifiables.');
          this.router.navigate(['/orders', order.id], { replaceUrl: true });
          return;
        }
        this.numero.set(order.numero);
        this.form.controls.clientId.disable(); // le client d'une commande n'est pas modifiable
        // On ajuste le nombre de lignes puis on met a jour leurs valeurs, sans remplacer
        // les controles existants (sinon Angular recree tout le DOM des lignes).
        const lignes = this.form.controls.lignes;
        while (lignes.length < order.lignes.length) lignes.push(this.newLine());
        while (lignes.length > order.lignes.length) lignes.removeAt(lignes.length - 1);
        this.form.patchValue({
          clientId: order.client.id,
          dateLivraisonPrevue: order.dateLivraisonPrevue,
          priority: order.priority,
          lignes: order.lignes.map((l) => ({
            productId: l.product.id,
            quantite: l.quantite,
            taille: l.taille ?? '',
            couleur: l.couleur ?? '',
            prixUnitaire: Number(l.prixUnitaire),
          })),
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.serverError.set(apiErrorMessage(err));
      },
    });
  }

  private newLine(values?: {
    productId: number;
    quantite: number;
    taille: string;
    couleur: string;
    prixUnitaire: number;
  }) {
    return this.fb.group({
      productId: this.fb.control<number | null>(values?.productId ?? null, Validators.required),
      quantite: this.fb.control<number | null>(values?.quantite ?? null, [Validators.required, Validators.min(1)]),
      taille: [values?.taille ?? ''],
      couleur: [values?.couleur ?? ''],
      prixUnitaire: this.fb.control<number | null>(values?.prixUnitaire ?? null, [
        Validators.required,
        Validators.min(0.01),
      ]),
    });
  }
}
