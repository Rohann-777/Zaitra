import { Injectable, signal } from '@angular/core';

export interface Toast {
  id: number;
  kind: 'success' | 'error' | 'info';
  message: string;
  /** Duree d'affichage en ms (sert aussi a la barre de temps restant) */
  duration: number;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private nextId = 1;
  readonly toasts = signal<Toast[]>([]);

  success(message: string): void {
    this.push('success', message);
  }

  error(message: string): void {
    this.push('error', message);
  }

  info(message: string): void {
    this.push('info', message);
  }

  dismiss(id: number): void {
    this.toasts.update((list) => list.filter((t) => t.id !== id));
  }

  private push(kind: Toast['kind'], message: string): void {
    // Evite d'empiler deux fois le meme message (ex : plusieurs 401 simultanes)
    if (this.toasts().some((t) => t.message === message)) {
      return;
    }
    const id = this.nextId++;
    const duration = kind === 'error' ? 6000 : 3500;
    this.toasts.update((list) => [...list, { id, kind, message, duration }]);
    setTimeout(() => this.dismiss(id), duration);
  }
}
