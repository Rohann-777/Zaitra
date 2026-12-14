import { Component, computed, input, output } from '@angular/core';
import { Page } from '../core/models';

@Component({
  selector: 'app-pagination',
  template: `
    @if (page(); as p) {
      <div class="pagination">
        <span class="pagination__info">
          @if (p.totalElements > 0) {
            {{ from() }}–{{ to() }} sur {{ p.totalElements }}
          } @else {
            Aucun résultat
          }
        </span>
        @if (p.totalPages > 1) {
          <div class="pagination__controls">
            <button type="button" class="btn btn--ghost btn--sm" [disabled]="p.number === 0" (click)="pageChange.emit(p.number - 1)">
              ‹ Précédent
            </button>
            <span class="pagination__current">Page {{ p.number + 1 }} / {{ p.totalPages }}</span>
            <button
              type="button"
              class="btn btn--ghost btn--sm"
              [disabled]="p.number + 1 >= p.totalPages"
              (click)="pageChange.emit(p.number + 1)"
            >
              Suivant ›
            </button>
          </div>
        }
      </div>
    }
  `,
})
export class Pagination {
  readonly page = input<Page<unknown> | undefined>();
  readonly pageChange = output<number>();

  protected readonly from = computed(() => {
    const p = this.page();
    return p ? p.number * p.size + 1 : 0;
  });
  protected readonly to = computed(() => {
    const p = this.page();
    return p ? p.number * p.size + p.content.length : 0;
  });
}
