import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { filter } from 'rxjs';
import { AuthService } from '../core/auth.service';
import { ROLE_LABELS } from '../core/labels';
import { Icon } from '../shared/icon';

interface NavItem {
  path: string;
  label: string;
  icon: string;
  exact?: boolean;
  manageOnly?: boolean;
}

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Icon],
  templateUrl: './shell.html',
})
export class Shell {
  protected readonly auth = inject(AuthService);
  protected readonly roleLabels = ROLE_LABELS;
  protected readonly menuOpen = signal(false);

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
    inject(Router)
      .events.pipe(
        filter((e) => e instanceof NavigationEnd),
        takeUntilDestroyed(),
      )
      .subscribe(() => this.menuOpen.set(false));
  }

  protected initials(name: string): string {
    return name.slice(0, 2).toUpperCase();
  }
}
