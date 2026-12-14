import { Directive, effect, ElementRef, inject, input, LOCALE_ID, OnDestroy } from '@angular/core';

/**
 * Anime un nombre de sa valeur precedente vers la nouvelle : <span [appCountUp]="total"></span>.
 * Desactive si l'utilisateur demande moins d'animations.
 */
@Directive({ selector: '[appCountUp]' })
export class CountUp implements OnDestroy {
  readonly appCountUp = input.required<number>();
  readonly countUpDuration = input(700);

  private readonly el = inject<ElementRef<HTMLElement>>(ElementRef).nativeElement;
  private readonly format = new Intl.NumberFormat(inject(LOCALE_ID));
  private current = 0;
  private frame = 0;

  constructor() {
    effect(() => this.animateTo(this.appCountUp() ?? 0));
  }

  ngOnDestroy(): void {
    cancelAnimationFrame(this.frame);
  }

  private animateTo(target: number): void {
    cancelAnimationFrame(this.frame);
    const from = this.current;
    const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (reduced || from === target) {
      this.render(target);
      return;
    }
    const start = performance.now();
    const duration = this.countUpDuration();
    const step = (now: number) => {
      const t = Math.min(1, (now - start) / duration);
      const eased = 1 - Math.pow(1 - t, 3); // easeOutCubic
      this.render(Math.round(from + (target - from) * eased));
      if (t < 1) this.frame = requestAnimationFrame(step);
    };
    this.frame = requestAnimationFrame(step);
  }

  private render(value: number): void {
    this.current = value;
    this.el.textContent = this.format.format(value);
  }
}
