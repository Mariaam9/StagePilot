import { Component, computed, inject, input } from '@angular/core';
import { NgTemplateOutlet } from '@angular/common';
import { Router } from '@angular/router';
import { StageStore } from './stage-store.service';
import { StatusComponent } from './ui.component';
import { CalendarComponent } from './calendar.component';
import { ContentKind } from './models';
import { formatDate, safeLink } from './calendar';

@Component({
  selector: 'app-stage-content',
  imports: [StatusComponent, CalendarComponent, NgTemplateOutlet],
  templateUrl: './stage-content.component.html'
})
export class StageContentComponent {
  readonly kind = input.required<ContentKind>();
  readonly store = inject(StageStore);
  private readonly router = inject(Router);
  readonly date = formatDate;
  readonly link = safeLink;
  readonly sortedAvancements = computed(() => [...(this.store.data()?.avancements || [])].sort((a,b) => +new Date(b.dateDeclaration)-+new Date(a.dateDeclaration)));
  readonly sortedLivrables = computed(() => [...(this.store.data()?.livrables || [])].sort((a,b) => +new Date(b.dateDepot)-+new Date(a.dateDepot)));
  readonly sortedObservations = computed(() => [...(this.store.data()?.observations || [])].sort((a,b) => +new Date(b.dateObservation)-+new Date(a.dateObservation)));
  readonly summary = computed(() => {
    const s = this.store.data()?.stage;
    return s ? [['Étudiant',s.etudiant],['Encadrant',s.enseignant],['Entreprise',s.entreprise],['Début',formatDate(s.dateDebut)],['Fin',formatDate(s.dateFin)]] : [];
  });
  readonly gradient = computed(() => {
    const p = this.store.progress();
    if (!p.all) return 'var(--line)';
    const a = 100*p.done/p.all, b = 100*(p.done+p.waiting)/p.all;
    return 'conic-gradient(var(--green) 0 '+a+'%,var(--amber) '+a+'% '+b+'%,var(--red) '+b+'% 100%)';
  });
  readonly weekly = computed(() => {
    const today = new Date(); today.setHours(0,0,0,0);
    const monday = new Date(today); monday.setDate(today.getDate()-(today.getDay()+6)%7);
    const advances = this.store.data()?.avancements || [];
    const bins = [];
    for (let i=3;i>=0;i--) {
      const start = new Date(monday); start.setDate(start.getDate()-i*7);
      const end = new Date(start); end.setDate(end.getDate()+7);
      const n = advances.filter(a => {const t = new Date(a.dateDeclaration); return t>=start && t<end;}).length;
      bins.push({label:start.toLocaleDateString('fr-FR',{day:'2-digit',month:'2-digit'}),n});
    }
    const max = Math.max(1,...bins.map(b=>b.n));
    return bins.map(b=>({...b,pct:100*b.n/max}));
  });
  async choose(id: number): Promise<void> {
    if (this.store.busy()) return;
    await this.router.navigate(['/stage']);
    await this.store.select(id);
  }
}
