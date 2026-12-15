// Types alignes sur les DTO du back-end Spring (package dto.response / dto.request).

export type OrderStatus =
  | 'CREEE'
  | 'EN_PRODUCTION'
  | 'EN_CONTROLE_QUALITE'
  | 'NON_CONFORME'
  | 'PRETE_LIVRAISON'
  | 'LIVREE'
  | 'ANNULEE';

export type Priority = 'NORMALE' | 'URGENTE' | 'TRES_URGENTE';
export type StepStatus = 'EN_ATTENTE' | 'AUTORISEE' | 'EN_COURS' | 'TERMINEE' | 'BLOQUEE';
export type StepType = 'COUPE' | 'COUTURE' | 'FINITION';
export type QualityResult = 'CONFORME' | 'NON_CONFORME';
export type Role = 'ADMIN' | 'MANAGER' | 'OPERATOR' | 'USER';

export const ORDER_STATUSES: OrderStatus[] = [
  'CREEE',
  'EN_PRODUCTION',
  'EN_CONTROLE_QUALITE',
  'NON_CONFORME',
  'PRETE_LIVRAISON',
  'LIVREE',
  'ANNULEE',
];
export const PRIORITIES: Priority[] = ['NORMALE', 'URGENTE', 'TRES_URGENTE'];
export const STEP_TYPES: StepType[] = ['COUPE', 'COUTURE', 'FINITION'];

export interface Client {
  id: number;
  nom: string;
  email: string;
  telephone: string | null;
  adresse: string | null;
}

export interface Product {
  id: number;
  reference: string;
  nom: string;
  description: string | null;
}

export interface OrderLine {
  id: number;
  product: Product;
  quantite: number;
  taille: string | null;
  couleur: string | null;
  prixUnitaire: number;
  quantiteProduite: number | null;
}

export interface ProductionStep {
  id: number;
  type: StepType;
  status: StepStatus;
  responsable: string | null;
  dateDebut: string | null;
  dateFinPrevue: string | null;
  dateFinReelle: string | null;
  commentaire: string | null;
  quantiteTraitee: number | null;
  /** Quantite disponible en entree (commandee pour la coupe, sinon sortie de l'etape precedente) */
  quantiteAttendue: number | null;
  /** Pieces perdues a l'etape (attendue - traitee), une fois terminee */
  ecart: number | null;
  /** Retard de l'etape sur sa fin prevue */
  retardEnJours: number;
}

export interface QualityControl {
  id: number;
  result: QualityResult;
  dateControle: string;
  controleur: string;
  commentaire: string | null;
}

export interface Order {
  id: number;
  numero: string;
  client: Client;
  dateCommande: string;
  dateLivraisonPrevue: string;
  dateLivraisonReelle: string | null;
  priority: Priority;
  status: OrderStatus;
  lignes: OrderLine[];
  steps: ProductionStep[];
  qualityControl: QualityControl | null;
  /** Retard constate (jours depasses) */
  retardEnJours: number;
  dureePrevueJours: number;
  /** Duree reelle si livree, sinon duree ecoulee */
  dureeReelleJours: number;
  /** Livraison estimee d'apres l'avancement ; null si impossible (non conforme, annulee) */
  datePrevisionnelleLivraison: string | null;
  retardPrevisionnelJours: number;
  risqueRetard: boolean;
  quantiteCommandee: number;
}

export interface Statistics {
  parStatut: Record<OrderStatus, number>;
  parPriorite: Record<Priority, number>;
  total: number;
  enRetard: number;
}

export interface CurrentUser {
  username: string;
  roles: Role[];
}

/** Page normalisee, quel que soit le format de serialisation Spring Data. */
export interface Page<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

// --- Requetes ---

export interface ClientRequest {
  nom: string;
  email: string;
  telephone?: string | null;
  adresse?: string | null;
}

export interface CreateProductRequest {
  reference: string;
  nom: string;
  description?: string | null;
}

export interface UpdateProductRequest {
  nom: string;
  description?: string | null;
}

export interface OrderLineRequest {
  productId: number;
  quantite: number;
  taille?: string | null;
  couleur?: string | null;
  prixUnitaire: number;
}

export interface CreateOrderRequest {
  clientId: number;
  dateLivraisonPrevue: string;
  priority: Priority;
  lignes: OrderLineRequest[];
}

export interface UpdateOrderRequest {
  dateLivraisonPrevue: string;
  priority: Priority;
}

export interface CompleteStepRequest {
  quantiteTraitee: number;
  dateFinReelle?: string | null;
  commentaire?: string | null;
}

export interface QualityControlRequest {
  result: QualityResult;
  controleur: string;
  commentaire?: string | null;
  dateControle?: string | null;
}

export interface ApiError {
  timestamp?: string;
  status: number;
  error?: string;
  message: string;
  path?: string;
  validationErrors?: Record<string, string> | null;
}
