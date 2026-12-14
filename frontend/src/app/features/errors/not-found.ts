import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink],
  template: `
    <div class="empty-page">
      <span class="empty-page__code">404</span>
      <h1>Page introuvable</h1>
      <p class="muted">La page demandée n'existe pas ou a été déplacée.</p>
      <a routerLink="/" class="btn btn--primary">Retour au tableau de bord</a>
    </div>
  `,
})
export class NotFound {}

@Component({
  selector: 'app-forbidden',
  imports: [RouterLink],
  template: `
    <div class="empty-page">
      <span class="empty-page__code">403</span>
      <h1>Accès refusé</h1>
      <p class="muted">Votre rôle ne permet pas d'accéder à cette page.</p>
      <a routerLink="/" class="btn btn--primary">Retour au tableau de bord</a>
    </div>
  `,
})
export class Forbidden {}
