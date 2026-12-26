import { Component, ElementRef, computed, effect, inject, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { StageStore } from './stage-store.service';
import { StageContentComponent } from './stage-content.component';
import { DetailTab } from './models';
import { formatDate, safeLink } from './calendar';

@Component({
  selector: 'app-stage-dialog',
  imports: [FormsModule, StageContentComponent],
  templateUrl: './stage-dialog.component.html'
})
export class StageDialogComponent {
  readonly store = inject(StageStore);
  private readonly element = viewChild<ElementRef<HTMLDialogElement>>('dialog');
  readonly date = formatDate;
  readonly link = safeLink;
  readonly tabs: {id: DetailTab; label: string}[] = [
    {id:'overview',label:'Vue d’ensemble'},{id:'etapes',label:'Étapes'},
    {id:'avancements',label:'Avancements'},{id:'livrables',label:'Livrables'},
    {id:'reunions',label:'Réunions'},{id:'observations',label:'Observations'}
  ];
  readonly title = computed(() => {
    const d = this.store.dialog();
    if (d?.mode==='form') return d.title;
    if (d?.mode==='livrable') return 'Détail du livrable';
    if (d?.mode==='reunion') return 'Compte rendu de réunion';
    return 'Suivi détaillé du stage';
  });
  readonly subtitle = computed(() => {
    const d = this.store.dialog();
    if (d?.mode==='livrable') return d.record.titre;
    if (d?.mode==='reunion') return d.record.sujet;
    return this.store.data()?.stage.sujet || '';
  });
  constructor() {
    // DOM natif uniquement pour la fenêtre modale ; tout le contenu est un template Angular.
    effect(() => {
      const dialog = this.element()?.nativeElement;
      const state = this.store.dialog();
      if (!dialog) return;
      if (state && !dialog.open) dialog.showModal();
      if (!state && dialog.open) dialog.close();
    });
  }
  cancel(event: Event): void { event.preventDefault(); this.store.closeDialog(); }
  onClosed(): void { if (!this.element()?.nativeElement.open) this.store.closeDialog(); }
}
