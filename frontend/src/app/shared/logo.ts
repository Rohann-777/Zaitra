import { Component, input } from '@angular/core';

/** Logo Zaitra : un "Z" trace comme un fil, sur une pastille en degrade nuit → violet → cyan. */
@Component({
  selector: 'app-logo',
  template: `
    <span class="logo" [class.logo--lg]="size() === 'lg'">
      <svg class="logo__mark" viewBox="0 0 64 64" aria-hidden="true">
        <defs>
          <linearGradient [attr.id]="gradientId" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" stop-color="#312e81" />
            <stop offset="0.6" stop-color="#7c3aed" />
            <stop offset="1" stop-color="#22d3ee" />
          </linearGradient>
        </defs>
        <rect width="64" height="64" rx="16" [attr.fill]="'url(#' + gradientId + ')'" />
        <path class="logo__thread" d="M19 20h26L19 44h26" fill="none" stroke="#fff" stroke-width="5.5" stroke-linecap="round" stroke-linejoin="round" />
        <circle cx="45" cy="20" r="3.2" fill="#a5f3fc" />
      </svg>
      @if (withText()) {
        <span class="logo__text">
          <strong>Zaitra</strong>
          <small>Gestion de production textile</small>
        </span>
      }
    </span>
  `,
})
export class Logo {
  readonly withText = input(true);
  readonly size = input<'md' | 'lg'>('md');
  // Identifiant unique : plusieurs logos peuvent coexister dans la page
  protected readonly gradientId = `zaitra-grad-${Math.random().toString(36).slice(2, 8)}`;
}
