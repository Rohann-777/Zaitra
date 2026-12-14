import { OrderStatus, Priority, QualityResult, Role, StepStatus, StepType } from './models';

export type Tone = 'neutral' | 'info' | 'progress' | 'warning' | 'success' | 'danger' | 'muted';

export const ORDER_STATUS_LABELS: Record<OrderStatus, string> = {
  CREEE: 'Créée',
  EN_PRODUCTION: 'En production',
  EN_CONTROLE_QUALITE: 'En contrôle qualité',
  NON_CONFORME: 'Non conforme',
  PRETE_LIVRAISON: 'Prête à livrer',
  LIVREE: 'Livrée',
  ANNULEE: 'Annulée',
};

export const ORDER_STATUS_TONES: Record<OrderStatus, Tone> = {
  CREEE: 'neutral',
  EN_PRODUCTION: 'progress',
  EN_CONTROLE_QUALITE: 'info',
  NON_CONFORME: 'danger',
  PRETE_LIVRAISON: 'warning',
  LIVREE: 'success',
  ANNULEE: 'muted',
};

export const PRIORITY_LABELS: Record<Priority, string> = {
  NORMALE: 'Normale',
  URGENTE: 'Urgente',
  TRES_URGENTE: 'Très urgente',
};

export const PRIORITY_TONES: Record<Priority, Tone> = {
  NORMALE: 'neutral',
  URGENTE: 'warning',
  TRES_URGENTE: 'danger',
};

export const STEP_STATUS_LABELS: Record<StepStatus, string> = {
  EN_ATTENTE: 'En attente',
  AUTORISEE: 'Autorisée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  BLOQUEE: 'Bloquée',
};

export const STEP_STATUS_TONES: Record<StepStatus, Tone> = {
  EN_ATTENTE: 'muted',
  AUTORISEE: 'info',
  EN_COURS: 'progress',
  TERMINEE: 'success',
  BLOQUEE: 'danger',
};

export const STEP_TYPE_LABELS: Record<StepType, string> = {
  COUPE: 'Coupe',
  COUTURE: 'Couture',
  FINITION: 'Finition',
};

export const QUALITY_RESULT_LABELS: Record<QualityResult, string> = {
  CONFORME: 'Conforme',
  NON_CONFORME: 'Non conforme',
};

export const QUALITY_RESULT_TONES: Record<QualityResult, Tone> = {
  CONFORME: 'success',
  NON_CONFORME: 'danger',
};

export const ROLE_LABELS: Record<Role, string> = {
  ADMIN: 'Administrateur',
  MANAGER: 'Responsable',
  OPERATOR: 'Opérateur',
  USER: 'Consultation',
};
