import { Component, computed, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../core/confirm.service';
import { rxResource } from '@angular/core/rxjs-interop';
import { Observable } from 'rxjs';
import { OrderApi } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { NotificationService } from '../../core/notification.service';
import { apiErrorMessage } from '../../core/api-error';
import { PRIORITY_LABELS, STEP_TYPE_LABELS } from '../../core/labels';
import { Order, PRIORITIES, Priority, ProductionStep, QualityResult, STEP_TYPES, StepType } from '../../core/models';
import { orderProducedQuantity, orderProgress, orderTotalAmount, orderTotalQuantity, todayIso } from '../../core/format';
import { Badge } from '../../shared/badge';
import { Icon } from '../../shared/icon';

// failed : etape atteinte mais en echec (non conforme) ; blocked : jamais atteinte (commande annulee)
type NodeState = 'done' | 'active' | 'ready' | 'pending' | 'failed' | 'blocked';

interface TimelineNode {
  key: string;
  label: string;
  icon: string;
  state: NodeState;
  caption: string;
}

const STEP_ICONS: Record<StepType, string> = { COUPE: 'scissors', COUTURE: 'needle', FINITION: 'sparkle' };

@Component({
  selector: 'app-order-detail',
  imports: [RouterLink, DatePipe, DecimalPipe, FormsModule, Badge, Icon],
  templateUrl: './order-detail.html',
})
export class OrderDetail {
  private readonly api = inject(OrderApi);
  private readonly notifications = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  /** :id de la route (withComponentInputBinding) */
  readonly id = input.required<string>();

  protected readonly order = rxResource({
    params: () => Number(this.id()),
    stream: ({ params }) => this.api.get(params),
  });

  protected readonly stepLabels = STEP_TYPE_LABELS;
  protected readonly stepIcons = STEP_ICONS;
  protected readonly priorities = PRIORITIES;
  protected readonly priorityLabels = PRIORITY_LABELS;
  protected readonly today = todayIso();
  protected readonly tomorrow = todayIso(1);

  // Etat des formulaires d'action
  protected readonly busy = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly responsable = signal(this.auth.user()?.username ?? '');
  /** Fin prevue saisie au demarrage d'une etape ; vide = garder le planning automatique */
  protected readonly dateFinPrevue = signal('');
  protected readonly quantite = signal<number | null>(null);
  protected readonly commentaire = signal('');
  protected readonly qcResult = signal<QualityResult>('CONFORME');
  protected readonly controleur = signal(this.auth.user()?.username ?? '');
  protected readonly qcCommentaire = signal('');
  protected readonly deliveryDate = signal(todayIso());

  // Modification (date prevue + priorite)
  protected readonly editing = signal(false);
  protected readonly editDate = signal('');
  protected readonly editPriority = signal<Priority>('NORMALE');

  protected readonly totals = computed(() => {
    const o = this.order.value();
    if (!o) return null;
    return {
      pieces: orderTotalQuantity(o),
      produced: orderProducedQuantity(o),
      // Pieces perdues sur l'ensemble des etapes terminees (ex : 500 -> 480 -> 450 : 50)
      losses: o.steps.reduce((sum, s) => sum + (s.ecart ?? 0), 0),
      amount: orderTotalAmount(o),
      progress: orderProgress(o),
    };
  });

  protected readonly steps = computed<ProductionStep[]>(() => {
    const o = this.order.value();
    if (!o) return [];
    return STEP_TYPES.map((t) => o.steps.find((s) => s.type === t)).filter((s): s is ProductionStep => !!s);
  });

  protected readonly timeline = computed<TimelineNode[]>(() => {
    const o = this.order.value();
    if (!o) return [];
    const nodes: TimelineNode[] = this.steps().map((s) => ({
      key: s.type,
      label: STEP_TYPE_LABELS[s.type],
      icon: STEP_ICONS[s.type],
      state:
        s.status === 'TERMINEE'
          ? 'done'
          : s.status === 'EN_COURS'
            ? 'active'
            : s.status === 'AUTORISEE'
              ? 'ready'
              : s.status === 'BLOQUEE'
                ? 'blocked'
                : 'pending',
      caption:
        s.status === 'TERMINEE'
          ? `${s.quantiteTraitee ?? 0} pièces`
          : s.status === 'EN_COURS'
            ? (s.responsable ?? 'En cours')
            : s.status === 'AUTORISEE'
              ? 'Prête à démarrer'
              : s.status === 'BLOQUEE'
                ? 'Bloquée'
                : 'En attente',
    }));

    const qcState: NodeState =
      o.status === 'EN_CONTROLE_QUALITE'
        ? 'active'
        : o.status === 'NON_CONFORME'
          ? 'failed'
          : o.qualityControl
            ? 'done'
            : 'pending';
    nodes.push({
      key: 'QC',
      label: 'Contrôle qualité',
      icon: 'shield',
      state: qcState,
      caption:
        qcState === 'done' ? 'Conforme' : qcState === 'failed' ? 'Non conforme' : qcState === 'active' ? 'À contrôler' : 'En attente',
    });

    const deliveryState: NodeState =
      o.status === 'LIVREE' ? 'done' : o.status === 'PRETE_LIVRAISON' ? 'active' : 'pending';
    nodes.push({
      key: 'DELIVERY',
      label: 'Livraison',
      icon: 'truck',
      state: deliveryState,
      caption: deliveryState === 'done' ? 'Livrée' : deliveryState === 'active' ? 'À expédier' : 'En attente',
    });
    return nodes;
  });

  /** Quantite maximale saisissable pour terminer une etape (calculee par le back-end). */
  protected maxQuantity(step: ProductionStep): number {
    return step.quantiteAttendue ?? orderTotalQuantity(this.order.value()!);
  }

  protected canStartProduction(step: ProductionStep, order: Order): boolean {
    return step.type === 'COUPE' && step.status === 'EN_ATTENTE' && order.status === 'CREEE';
  }

  protected lineProgress(produced: number | null, quantite: number): number {
    return quantite ? Math.min(100, Math.round(((produced ?? 0) / quantite) * 100)) : 0;
  }

  // --- Actions du workflow ---

  protected startProduction(): void {
    this.run(
      'start',
      this.api.startProduction(this.orderId(), this.responsable().trim(), this.dateFinPrevue() || null),
      'Production démarrée.',
    );
  }

  protected startStep(step: StepType): void {
    this.run(
      'start',
      this.api.startStep(this.orderId(), step, this.responsable().trim(), this.dateFinPrevue() || null),
      `Étape ${STEP_TYPE_LABELS[step]} démarrée.`,
    );
  }

  protected completeStep(step: ProductionStep): void {
    const quantite = this.quantite();
    if (quantite === null || quantite < 0) {
      this.actionError.set('Indiquez la quantité traitée.');
      return;
    }
    this.run(
      'complete',
      this.api.completeStep(this.orderId(), step.type, {
        quantiteTraitee: quantite,
        commentaire: this.commentaire().trim() || null,
      }),
      `Étape ${STEP_TYPE_LABELS[step.type]} terminée.`,
    );
  }

  protected submitQualityControl(): void {
    this.run(
      'qc',
      this.api.qualityControl(this.orderId(), {
        result: this.qcResult(),
        controleur: this.controleur().trim(),
        commentaire: this.qcCommentaire().trim() || null,
      }),
      'Contrôle qualité enregistré.',
    );
  }

  protected async deliver(): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Confirmer la livraison ?',
      message: 'La commande passera au statut « Livrée » et ne pourra plus être modifiée.',
      confirmLabel: 'Confirmer la livraison',
      tone: 'primary',
    });
    if (ok) {
      this.run('delivery', this.api.deliver(this.orderId(), this.deliveryDate() || null), 'Commande livrée.');
    }
  }

  // --- Annulation / suppression ---

  protected async cancelOrder(order: Order): Promise<void> {
    const ok = await this.confirm.ask({
      title: `Annuler la commande ${order.numero} ?`,
      message:
        'Les étapes non terminées seront bloquées et plus aucune action de production ne sera possible. Cette opération est définitive.',
      confirmLabel: 'Annuler la commande',
    });
    if (ok) {
      this.run('cancel', this.api.cancel(order.id), `Commande ${order.numero} annulée.`, () => this.editing.set(false));
    }
  }

  protected async deleteOrder(order: Order): Promise<void> {
    const ok = await this.confirm.ask({
      title: `Supprimer la commande ${order.numero} ?`,
      message: 'La commande et ses lignes seront définitivement supprimées.',
      confirmLabel: 'Supprimer',
    });
    if (!ok) return;
    this.busy.set('delete');
    this.api.delete(order.id).subscribe({
      next: () => {
        this.notifications.success(`Commande ${order.numero} supprimée.`);
        this.router.navigate(['/orders']);
      },
      error: (err) => {
        this.busy.set(null);
        this.actionError.set(apiErrorMessage(err));
      },
    });
  }

  // --- Modification ---

  protected startEdit(order: Order): void {
    this.editDate.set(order.dateLivraisonPrevue);
    this.editPriority.set(order.priority);
    this.actionError.set(null);
    this.editing.set(true);
  }

  protected saveEdit(): void {
    this.run(
      'edit',
      this.api.update(this.orderId(), { dateLivraisonPrevue: this.editDate(), priority: this.editPriority() }),
      'Commande mise à jour.',
      () => this.editing.set(false),
    );
  }

  private orderId(): number {
    return Number(this.id());
  }

  private run(action: string, request: Observable<Order>, success: string, after?: () => void): void {
    this.busy.set(action);
    this.actionError.set(null);
    request.subscribe({
      next: (updated) => {
        this.order.set(updated);
        this.busy.set(null);
        this.quantite.set(null);
        this.commentaire.set('');
        this.dateFinPrevue.set('');
        this.qcCommentaire.set('');
        this.notifications.success(success);
        after?.();
      },
      error: (err) => {
        this.busy.set(null);
        this.actionError.set(apiErrorMessage(err));
      },
    });
  }
}
