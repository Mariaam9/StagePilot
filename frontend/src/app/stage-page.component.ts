import { Component, computed, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { StageStore } from './stage-store.service';
import { StageContentComponent } from './stage-content.component';
import { MetricComponent, StatusComponent } from './ui.component';
import { Section } from './models';
import { day, formatDate, todayDate } from './calendar';

@Component({
  selector: 'app-stage-page',
  imports: [RouterLink, StageContentComponent, MetricComponent, StatusComponent],
  templateUrl: './stage-page.component.html'
})
export class StagePageComponent {
  readonly store = inject(StageStore);
  private readonly route = inject(ActivatedRoute);
  private readonly routeData = toSignal(this.route.data, { initialValue: this.route.snapshot.data });
  readonly section = computed(() => (this.routeData()['section'] || 'dashboard') as Section);
  readonly date = formatDate;
  readonly enCours = computed(() => this.store.stages().filter(s => s.statut === 'EN_COURS').length);
  readonly termines = computed(() => this.store.stages().filter(s => s.statut === 'TERMINE').length);
  readonly recent = computed(() => {
    const d = this.store.data();
    if (!d) return [];
    return [
      ...d.avancements.map(x => ({d:x.dateDeclaration,t:'Avancement déclaré',s:x.description,i:'chart'})),
      ...d.livrables.map(x => ({d:x.dateDepot,t:'Livrable déposé',s:x.titre,i:'file'})),
      ...d.observations.map(x => ({d:x.dateObservation,t:'Observation',s:x.contenu,i:'message'}))
    ].sort((a,b)=>+new Date(b.d)-+new Date(a.d)).slice(0,4);
  });
  readonly nextMeeting = computed(() => [...(this.store.data()?.reunions || [])].filter(r=>day(r.dateReunion)>=todayDate()).sort((a,b)=>+new Date(a.dateReunion)-+new Date(b.dateReunion))[0]);
}
