import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { filter } from 'rxjs';
import { AuthService } from '../core/auth.service';
import { ROLE_LABELS } from '../core/labels';
import { Icon } from '../shared/icon';
import { Logo } from '../shared/logo';
import { ThemeToggle } from '../shared/theme-toggle';

interface NavItem {
  path: string;
  label: string;
  icon: string;
  exact?: boolean;
  manageOnly?: boolean;
}

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Icon, Logo, ThemeToggle],
  templateUrl: './shell.html',
  host: {
    '(document:keydown)': 'onKeydown($event)',
  },
})
export class Shell {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly roleLabels = ROLE_LABELS;
  protected readonly menuOpen = signal(false);
  private readonly searchInput = viewChild.required<ElementRef<HTMLInputElement>>('searchInput');

  protected readonly sections: { title: string; items: NavItem[] }[] = [
    {
      title: 'Pilotage',
      items: [
        { path: '/', label: 'Tableau de bord', icon: 'dashboard', exact: true },
        { path: '/statistics', label: 'Statistiques', icon: 'chart' },
      ],
    },
    {
      title: 'Production',
      items: [
        { path: '/orders', label: 'Commandes', icon: 'orders', exact: true },
        { path: '/orders/delayed', label: 'Retards', icon: 'clock' },
        { path: '/orders/new', label: 'Nouvelle commande', icon: 'plus', manageOnly: true },
      ],
    },
    {
      title: 'Référentiel',
      items: [
        { path: '/clients', label: 'Clients', icon: 'users' },
        { path: '/products', label: 'Produits', icon: 'shirt' },
      ],
    },
  ];

  constructor() {
    // Referme le menu mobile apres chaque navigation
    this.router.events
      .pipe(
        filter((e) => e instanceof NavigationEnd),
        takeUntilDestroyed(),
      )
      .subscribe(() => this.menuOpen.set(false));
  }

  protected initials(name: string): string {
    return name.slice(0, 2).toUpperCase();
  }

  /** Recherche globale : ouvre la liste des commandes filtree (numero ou nom du client). */
  protected search(event: Event, value: string): void {
    event.preventDefault();
    const term = value.trim();
    this.router.navigate(['/orders'], { queryParams: term ? { search: term } : {} });
    this.searchInput().nativeElement.value = '';
  }

  /** "/" ou Ctrl+K : focus sur la recherche ; Echap : ferme le menu mobile. */
  protected onKeydown(event: KeyboardEvent): void {
    const target = event.target as HTMLElement;
    const typing = target.closest('input, textarea, select, [contenteditable="true"]');
    if ((event.key === '/' && !typing) || (event.key.toLowerCase() === 'k' && (event.ctrlKey || event.metaKey))) {
      event.preventDefault();
      this.searchInput().nativeElement.focus();
    } else if (event.key === 'Escape') {
      this.menuOpen.set(false);
    }
  }
}
