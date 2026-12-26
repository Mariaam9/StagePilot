import { Component, HostListener, computed, effect, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { StageStore } from './stage-store.service';
import { StageDialogComponent } from './stage-dialog.component';
import { Section } from './models';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, StageDialogComponent],
  templateUrl: './app.component.html'
})
export class AppComponent {
  readonly store = inject(StageStore);
  private readonly router = inject(Router);
  readonly sidebarOpen = signal(!window.matchMedia('(max-width: 850px)').matches);
  readonly accountOpen = signal(false);
  readonly page = signal<Section>('dashboard');
  readonly nav = computed(() => [
    {id:'dashboard',title:'Tableau de bord',icon:'home'},
    {id:'stage',title:this.store.teacher()?'Étudiants suivis':'Mon stage',icon:'briefcase'},
    {id:'avancements',title:this.store.teacher()?'Avancements':'Mes avancements',icon:'chart'},
    {id:'livrables',title:this.store.teacher()?'Livrables':'Mes livrables',icon:'file'},
    {id:'reunions',title:'Réunions',icon:'calendar'},
    {id:'observations',title:'Observations',icon:'message'}
  ]);
  readonly title = computed(() => this.nav().find(n=>n.id===this.page())?.title || 'Tableau de bord');
  readonly initials = computed(() => this.store.name().split(/\s+/).filter(Boolean).map(n=>n[0]).slice(0,2).join('').toUpperCase() || 'U');

  constructor() {
    this.router.events.pipe(takeUntilDestroyed()).subscribe(event => {
      if (event instanceof NavigationEnd) {
        const section = event.urlAfterRedirects.split(/[/?#]/).filter(Boolean)[0] as Section;
        this.page.set(section || 'dashboard');
        this.store.clearNotice();
        this.store.closeDialog();
        this.accountOpen.set(false);
      }
    });
    effect(() => { document.title = this.title() + ' - StagePilot'; });
    void this.store.init();
  }
  selectStage(event: Event): void { void this.store.select(Number((event.target as HTMLSelectElement).value)); }
  @HostListener('document:click', ['$event'])
  closeAccountOutside(event: Event): void {
    if (!(event.target instanceof Element) || !event.target.closest('.account')) this.accountOpen.set(false);
  }
  @HostListener('document:keydown.escape')
  escape(): void { this.accountOpen.set(false); }
}
