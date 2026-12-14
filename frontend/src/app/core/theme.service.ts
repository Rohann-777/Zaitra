import { DOCUMENT } from '@angular/common';
import { computed, inject, Injectable, signal } from '@angular/core';

export type ThemeMode = 'system' | 'light' | 'dark';
type ResolvedTheme = 'light' | 'dark';

const STORAGE_KEY = 'zaitra.theme';

/**
 * Theme clair / sombre. Par defaut suit le systeme ; un choix manuel est memorise.
 * Le theme effectif est pose sur <html data-theme="light|dark"> (le script de index.html
 * fait la meme chose avant le demarrage d'Angular pour eviter un flash).
 */
@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly document = inject(DOCUMENT);
  private readonly media = window.matchMedia('(prefers-color-scheme: dark)');

  readonly mode = signal<ThemeMode>(readMode());
  private readonly systemDark = signal(this.media.matches);

  readonly resolved = computed<ResolvedTheme>(() => {
    const mode = this.mode();
    return mode === 'system' ? (this.systemDark() ? 'dark' : 'light') : mode;
  });

  constructor() {
    this.media.addEventListener('change', (e) => {
      if (this.mode() === 'system') {
        this.transition(() => this.systemDark.set(e.matches));
      } else {
        this.systemDark.set(e.matches);
      }
    });
    this.apply();
  }

  /**
   * Change de theme. Avec `origin` (le bouton clique), le nouveau theme se devoile
   * en cercle a partir de ce point (View Transitions API, si disponible).
   */
  set(mode: ThemeMode, origin?: { x: number; y: number }): void {
    if (mode === this.mode()) return;
    try {
      localStorage.setItem(STORAGE_KEY, mode);
    } catch {
      /* stockage indisponible : choix conserve pour la session */
    }
    this.transition(() => this.mode.set(mode), origin);
  }

  private apply(): void {
    this.document.documentElement.setAttribute('data-theme', this.resolved());
  }

  private transition(change: () => void, origin?: { x: number; y: number }): void {
    const before = this.resolved();
    const update = () => {
      change();
      this.apply();
    };

    const doc = this.document as Document & { startViewTransition?: (cb: () => void) => { ready: Promise<void> } };
    const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (!doc.startViewTransition || reduced) {
      update();
      return;
    }

    const root = this.document.documentElement;
    root.classList.add('theme-transition');
    const vt = doc.startViewTransition(update);
    vt.ready
      .then(() => {
        if (before === this.resolved()) return;
        const x = origin?.x ?? window.innerWidth - 40;
        const y = origin?.y ?? 40;
        const radius = Math.hypot(Math.max(x, window.innerWidth - x), Math.max(y, window.innerHeight - y));
        root.animate(
          { clipPath: [`circle(0px at ${x}px ${y}px)`, `circle(${radius}px at ${x}px ${y}px)`] },
          { duration: 550, easing: 'cubic-bezier(.4, 0, .2, 1)', pseudoElement: '::view-transition-new(root)' },
        );
      })
      .catch(() => undefined)
      .finally(() => setTimeout(() => root.classList.remove('theme-transition'), 600));
  }
}

function readMode(): ThemeMode {
  try {
    const stored = localStorage.getItem(STORAGE_KEY);
    return stored === 'light' || stored === 'dark' ? stored : 'system';
  } catch {
    return 'system';
  }
}
