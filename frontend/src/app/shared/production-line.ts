import { Component } from '@angular/core';

/**
 * Illustration animee du concept Zaitra : une chaine de production textile en miniature.
 * Un rouleau de tissu se deroule sur un convoyeur et passe par trois postes :
 * coupe (ciseaux), couture (aiguille qui pique, points qui defilent), finition (t-shirt valide).
 * Decorative (aria-hidden) ; animations coupees si l'utilisateur demande moins de mouvement.
 */
@Component({
  selector: 'app-production-line',
  template: `
    <svg class="pl" viewBox="0 26 260 76" aria-hidden="true">
      <defs>
        <linearGradient id="pl-cloth" x1="0" y1="0" x2="1" y2="0">
          <stop offset="0" stop-color="#22d3ee" />
          <stop offset="0.55" stop-color="#818cf8" />
          <stop offset="1" stop-color="#a78bfa" />
        </linearGradient>
        <linearGradient id="pl-roll" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="#67e8f9" />
          <stop offset="1" stop-color="#22d3ee" />
        </linearGradient>
        <linearGradient id="pl-machine" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stop-color="#ddd6fe" />
          <stop offset="1" stop-color="#a78bfa" />
        </linearGradient>
      </defs>

      <!-- convoyeur et ses rouleaux -->
      <rect x="8" y="81" width="246" height="5" rx="2.5" class="pl__belt" />
      <g class="pl__rollers">
        @for (x of rollers; track x) {
          <circle [attr.cx]="x" cy="83.5" r="1.6" />
        }
      </g>

      <!-- bande de tissu qui avance, avec sa trame -->
      <rect x="26" y="70" width="228" height="9" rx="2" fill="url(#pl-cloth)" />
      <line x1="26" y1="74.5" x2="254" y2="74.5" class="pl__weave" />
      <!-- points de couture : apparaissent a la sortie de la machine et defilent -->
      <line x1="159" y1="74.5" x2="252" y2="74.5" class="pl__stitches" />

      <!-- rouleau de tissu qui se deroule -->
      <g class="pl__roll">
        <circle cx="24" cy="62" r="14" fill="url(#pl-roll)" />
        <path d="M24 52 a10 10 0 1 1 -9.5 13 M24 56 a6 6 0 1 1 -5.7 7.8" class="pl__roll-lines" />
        <circle cx="24" cy="62" r="3" fill="#1e1b4b" />
      </g>

      <!-- Poste 1 : coupe -->
      <g class="pl__scissors">
        <g class="pl__blade pl__blade--a">
          <line x1="80" y1="56" x2="87.5" y2="70" />
          <line x1="80" y1="56" x2="75.5" y2="47.5" />
          <circle cx="73.8" cy="44.5" r="3.6" />
        </g>
        <g class="pl__blade pl__blade--b">
          <line x1="80" y1="56" x2="72.5" y2="70" />
          <line x1="80" y1="56" x2="84.5" y2="47.5" />
          <circle cx="86.2" cy="44.5" r="3.6" />
        </g>
        <circle cx="80" cy="56" r="1.4" fill="#1e1b4b" />
      </g>

      <!-- Poste 2 : couture -->
      <g class="pl__machine">
        <path d="M120 67 V 45 Q 120 37 128 37 H 158 Q 165 37 165 44 V 57 H 154 V 47 H 129 V 67 Z" fill="url(#pl-machine)" />
        <rect x="116" y="66" width="17" height="4" rx="1.5" fill="#7c3aed" />
        <circle cx="141" cy="42" r="2.2" fill="#22d3ee" />
        <!-- bobine sur la machine et son fil vers l'aiguille -->
        <rect x="134" y="30" width="9" height="7" rx="1.5" fill="#7c3aed" />
        <path d="M143 33 C 152 31, 158 36, 159.5 46" class="pl__thread" />
        <g class="pl__needle">
          <rect x="157" y="56" width="5" height="4" rx="1" fill="#c4b5fd" />
          <line x1="159.5" y1="60" x2="159.5" y2="69" />
        </g>
      </g>

      <!-- Poste 3 : finition (t-shirt valide) -->
      <g class="pl__shirt">
        <path
          d="M223.2 44.2 L218 41.4 L216.5 42.9 a4.2 4.2 0 0 1 -6 0 L209 41.4 L203.8 44.2 a1.2 1.2 0 0 0 -.5 1.6 l1.6 3.1 a1.2 1.2 0 0 0 1.6 .6 L208 49 V 60.4 a1.2 1.2 0 0 0 1.2 1.2 h9.6 a1.2 1.2 0 0 0 1.2 -1.2 V 49 l1.4 .5 a1.2 1.2 0 0 0 1.6 -.6 l1.6 -3.1 a1.2 1.2 0 0 0 -.4 -1.6 Z"
          fill="#ede9fe"
        />
        <path d="M209.5 53 h8" stroke="#a78bfa" stroke-width="1.2" stroke-linecap="round" stroke-dasharray="1.6 1.4" />
      </g>
      <g class="pl__badge">
        <circle cx="229" cy="40" r="6" fill="#22d3ee" />
        <path d="M226.3 40.1 l1.8 1.8 l3.4 -3.6" fill="none" stroke="#0b1026" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
      </g>

      <!-- noms des postes -->
      <g class="pl__labels">
        <text x="80" y="97">Coupe</text>
        <text x="142" y="97">Couture</text>
        <text x="214" y="97">Finition</text>
      </g>
    </svg>
  `,
  styles: `
    :host {
      display: block;
      width: 260px;
      max-width: 100%;
    }
    .pl {
      display: block;
      width: 100%;
      height: auto;
      overflow: visible;
    }
    .pl__belt {
      fill: rgb(255 255 255 / 12%);
    }
    .pl__rollers circle {
      fill: rgb(255 255 255 / 28%);
    }
    .pl__weave {
      stroke: rgb(255 255 255 / 22%);
      stroke-width: 9;
      stroke-dasharray: 1.4 4.6;
      animation: move 0.8s linear infinite;
    }
    .pl__stitches {
      stroke: #fff;
      stroke-width: 1.5;
      stroke-linecap: round;
      stroke-dasharray: 4 3.5;
      animation: move-stitches 0.8s linear infinite;
    }
    .pl__roll {
      transform-box: view-box;
      transform-origin: 24px 62px;
      animation: spin 4s linear infinite;
    }
    .pl__roll-lines {
      fill: none;
      stroke: rgb(11 16 38 / 35%);
      stroke-width: 1.2;
      stroke-linecap: round;
    }
    .pl__blade line {
      stroke: #e5e7eb;
      stroke-width: 2.4;
      stroke-linecap: round;
    }
    .pl__blade circle {
      fill: none;
      stroke: #a78bfa;
      stroke-width: 2;
    }
    .pl__blade {
      transform-box: view-box;
      transform-origin: 80px 56px;
    }
    .pl__blade--a {
      animation: blade-a 0.8s ease-in-out infinite;
    }
    .pl__blade--b {
      animation: blade-b 0.8s ease-in-out infinite;
    }
    .pl__thread {
      fill: none;
      stroke: #f0abfc;
      stroke-width: 0.9;
    }
    .pl__needle {
      animation: needle 0.4s ease-in-out infinite;
    }
    .pl__needle line {
      stroke: #e5e7eb;
      stroke-width: 1.3;
      stroke-linecap: round;
    }
    .pl__shirt {
      transform-box: view-box;
      transform-origin: 214px 61px;
      animation: float 2.4s ease-in-out infinite;
    }
    .pl__badge {
      transform-box: view-box;
      transform-origin: 229px 40px;
      animation: pop 2.4s ease-in-out infinite;
    }
    .pl__labels text {
      fill: rgb(226 230 255 / 70%);
      font-size: 8px;
      font-weight: 600;
      letter-spacing: 0.04em;
      text-anchor: middle;
    }
    /* le tissu avance de gauche a droite : la trame et les points defilent */
    @keyframes move {
      to {
        stroke-dashoffset: -12;
      }
    }
    @keyframes move-stitches {
      to {
        stroke-dashoffset: -7.5;
      }
    }
    @keyframes spin {
      to {
        transform: rotate(360deg);
      }
    }
    @keyframes blade-a {
      50% {
        transform: rotate(-14deg);
      }
    }
    @keyframes blade-b {
      50% {
        transform: rotate(14deg);
      }
    }
    @keyframes needle {
      50% {
        transform: translateY(4px);
      }
    }
    @keyframes float {
      50% {
        transform: translateY(-2.5px);
      }
    }
    @keyframes pop {
      0%,
      15% {
        transform: scale(0);
        opacity: 0;
      }
      28% {
        transform: scale(1.25);
        opacity: 1;
      }
      36%,
      85% {
        transform: scale(1);
        opacity: 1;
      }
      100% {
        transform: scale(0);
        opacity: 0;
      }
    }
  `,
})
export class ProductionLine {
  protected readonly rollers = [18, 40, 62, 84, 106, 128, 150, 172, 194, 216, 238];
}
