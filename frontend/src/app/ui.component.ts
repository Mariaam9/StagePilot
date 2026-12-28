import { Component, input } from '@angular/core';

const LABELS: Record<string, string> = {
  PLANIFIE:'Planifié', APPROUVE:'Approuvé', EN_COURS:'En cours', TERMINE:'Terminé', ANNULE:'Annulé',
  VALIDEE:'Validée', A_VALIDER:'À valider', REFUSEE:'Refusée'
};

@Component({
  selector: 'app-status',
  template: '<span [class]="\'status status-\' + value()">{{ labels[value()] || value() }}</span>'
})
export class StatusComponent {
  readonly value = input.required<string>();
  readonly labels = LABELS;
}

@Component({
  selector: 'app-metric',
  template: `<div class="metric-card">
    <span [class]="'metric-icon icon-' + color()"><span [class]="'icon i-' + icon()" aria-hidden="true"></span></span>
    <div><div class="metric-label">{{label()}}</div><div class="metric">{{value()}}</div></div>
  </div>`
})
export class MetricComponent {
  readonly label = input.required<string>();
  readonly value = input.required<string | number>();
  readonly icon = input.required<string>();
  readonly color = input('blue');
}
