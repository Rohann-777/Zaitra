import { Order } from './models';

/** Date du jour au format ISO (yyyy-MM-dd), en heure locale. */
export function todayIso(offsetDays = 0): string {
  const d = new Date();
  d.setDate(d.getDate() + offsetDays);
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const dd = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${mm}-${dd}`;
}

export function orderTotalQuantity(order: Order): number {
  return order.lignes.reduce((sum, l) => sum + l.quantite, 0);
}

export function orderTotalAmount(order: Order): number {
  return order.lignes.reduce((sum, l) => sum + l.quantite * Number(l.prixUnitaire), 0);
}

export function orderProducedQuantity(order: Order): number {
  return order.lignes.reduce((sum, l) => sum + (l.quantiteProduite ?? 0), 0);
}

/** Avancement global du workflow (0 a 100) : 3 etapes + controle qualite + livraison. */
export function orderProgress(order: Order): number {
  switch (order.status) {
    case 'LIVREE':
      return 100;
    case 'PRETE_LIVRAISON':
      return 90;
    case 'NON_CONFORME':
    case 'EN_CONTROLE_QUALITE':
      return 75;
    case 'ANNULEE':
      return 0;
  }
  const done = order.steps.filter((s) => s.status === 'TERMINEE').length;
  const running = order.steps.some((s) => s.status === 'EN_COURS') ? 0.5 : 0;
  return Math.round(((done + running) / 3) * 75);
}
