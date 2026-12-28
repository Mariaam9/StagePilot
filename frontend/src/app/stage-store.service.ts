import { Injectable, computed, inject, signal } from '@angular/core';
import { ApiService } from './api.service';
import { Csrf, Stage, StageData, Session, DialogState, DetailTab, Field, FormKind, Reunion, Livrable } from './models';
import { day, todayDate, initialCalendar, moveMonth } from './calendar';

@Injectable({ providedIn: 'root' })
export class StageStore {
  private api = inject(ApiService);
  readonly session = signal<Session | null>(null);
  readonly csrf = signal<Csrf | null>(null);
  readonly stages = signal<Stage[]>([]);
  readonly selected = signal<number | null>(null);
  readonly data = signal<StageData | null>(null);
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly notice = signal<{ text: string; success: boolean } | null>(null);
  readonly dialog = signal<DialogState | null>(null);
  readonly dialogError = signal('');
  readonly calendarDate = signal('');
  readonly teacher = computed(() => this.session()?.role === 'enseignant');
  readonly active = computed(() => {
    const status = this.data()?.stage.statut;
    return status === 'EN_COURS';
  });
  readonly meetingsAllowed = computed(() => this.data()?.stage.statut === 'APPROUVE' || this.active());
  readonly name = computed(() => this.session()?.nom || this.session()?.email || '');
  readonly progress = computed(() => {
    const steps = this.data()?.etapes || [];
    const all = steps.length, done = steps.filter(s => s.statut === 'VALIDEE').length;
    const waiting = steps.filter(s => s.statut === 'A_VALIDER').length;
    return { all, done, waiting, refused: all - done - waiting, pct: all ? Math.round(done / all * 100) : 0 };
  });
  private version = 0;
  private calendarStage: number | null = null;

  async init(): Promise<void> {
    try {
      const session = await this.api.session();
      this.session.set(session);
      if (session.role === 'admin') { window.location.replace('/admin'); return; }
      this.csrf.set(await this.api.loadCsrf());
      const stages = await this.api.stages(session.role);
      this.stages.set(stages);
      this.selected.set(stages[0]?.id ?? null);
      await this.loadStage();
    } catch (error) {
      this.notice.set({ text: this.api.message(error), success: false });
      this.loading.set(false);
    }
  }
  async select(id: number): Promise<void> {
    if (this.busy() || !this.stages().some(s => s.id === id)) return;
    this.selected.set(id);
    this.closeDialog();
    this.notice.set(null);
    try { await this.loadStage(); } catch { /* Le message est déjà affiché. */ }
  }
  async loadStage(): Promise<void> {
    const version = ++this.version;
    const id = this.selected(), session = this.session();
    if (id === null || !session) { this.data.set(null); this.loading.set(false); return; }
    this.loading.set(true);
    try {
      const data = await this.api.detail(session.role, id);
      if (version !== this.version) return;
      this.data.set(data);
      if (this.calendarStage !== id || !this.calendarDate()) {
        this.calendarDate.set(initialCalendar(data.reunions.map(r => r.dateReunion), todayDate()));
        this.calendarStage = id;
      }
    } catch (error) {
      if (version !== this.version) return;
      this.data.set(null);
      this.notice.set({ text: this.api.message(error), success: false });
      throw error;
    } finally {
      if (version === this.version) this.loading.set(false);
    }
  }

  clearNotice(): void { this.notice.set(null); }
  showDetails(tab: DetailTab = 'overview'): void { this.dialogError.set(''); this.dialog.set({ mode: 'detail', tab }); }
  closeDialog(): void { if (!this.busy()) { this.dialog.set(null); this.dialogError.set(''); } }
  showLivrable(record: Livrable): void { this.dialogError.set(''); this.dialog.set({ mode: 'livrable', record }); }
  showReunion(record: Reunion): void { this.dialogError.set(''); this.calendarDate.set(day(record.dateReunion)); this.dialog.set({ mode: 'reunion', record }); }
  changeMonth(offset: number): void {
    this.calendarDate.set(moveMonth(this.calendarDate(), offset, this.data()?.reunions.map(r => r.dateReunion) || [], todayDate()));
  }

  openForm(kind: FormKind, reunion?: Reunion): void {
    if (!(kind === 'reunions' ? this.meetingsAllowed() : this.active()) || this.busy()) return;
    if ((kind === 'reunions' || kind === 'observations') !== this.teacher()) return;
    const f = (name: string, label: string, type: Field['type'], required: boolean, max: number, value = ''): Field =>
      ({ name, label, type, required, max, value });
    let title: string, fields: Field[];
    switch (kind) {
      case 'avancements':
        title = 'Déclarer un avancement'; fields = [f('description', 'Travaux réalisés', 'textarea', true, 1000)]; break;
      case 'livrables':
        title = 'Déposer un livrable'; fields = [f('titre', 'Titre', 'text', true, 150), f('lien', 'Lien', 'text', false, 500), f('description', 'Description', 'textarea', false, 1000)]; break;
      case 'observations':
        title = 'Ajouter une observation'; fields = [f('contenu', 'Observation', 'textarea', true, 1000), f('recommandation', 'Recommandation', 'textarea', false, 1000)]; break;
      case 'reunions':
        title = reunion ? 'Modifier la réunion' : 'Ajouter une réunion';
        fields = [f('dateReunion', 'Date', 'date', true, 10, reunion ? day(reunion.dateReunion) : this.calendarDate()), f('sujet', 'Sujet', 'text', true, 150, reunion?.sujet || ''), f('compteRendu', 'Compte rendu', 'textarea', false, 1000, reunion?.compteRendu || '')]; break;
    }
    this.dialogError.set('');
    this.dialog.set({ mode: 'form', kind, title, fields, id: reunion?.id });
  }

  async submitForm(): Promise<void> {
    const form = this.dialog();
    if (!form || form.mode !== 'form' || this.busy()) return;
    const body = Object.fromEntries(form.fields.map(f => [f.name, f.value]));
    if (form.kind === 'livrables' && !body['lien']?.trim() && !body['description']?.trim()) {
      this.dialogError.set('Renseignez un lien ou une description.'); return;
    }
    if (form.fields.some(f => f.required && !f.value.trim())) {
      this.dialogError.set('Veuillez renseigner les champs obligatoires.'); return;
    }
    const saved = await this.mutate('/' + form.kind + (form.id ? '/' + form.id : ''), form.id ? 'PUT' : 'POST', body);
    if (saved) {
      if (form.kind === 'reunions') this.calendarDate.set(body['dateReunion']);
      this.closeDialog();
    }
  }
  async deleteReunion(record: Reunion): Promise<void> {
    if (!this.teacher() || !this.meetingsAllowed() || this.busy() || !window.confirm('Supprimer cette réunion ?')) return;
    await this.mutate('/reunions/' + record.id, 'DELETE');
  }
  async changeStep(id: number, statut: 'VALIDEE' | 'REFUSEE'): Promise<void> {
    if (!this.teacher() || !this.active() || this.busy()) return;
    await this.mutate('/etapes/' + id + '?statut=' + statut, 'PUT');
  }
  private async mutate(suffix: string, method: 'POST' | 'PUT' | 'DELETE', body?: Record<string, string>): Promise<boolean> {
    const session = this.session(), id = this.selected();
    if (!session || id === null || this.busy()) return false;
    this.busy.set(true); this.dialogError.set(''); this.notice.set(null);
    try {
      await this.api.write(session.role, id, suffix, method, body);
      // L'écriture a réussi ; une erreur de lecture ne doit pas provoquer une seconde écriture.
      try {
        await this.loadStage();
        this.notice.set({ text: 'Modification enregistrée.', success: true });
      } catch {
        this.notice.set({ text: 'Modification enregistrée, mais impossible de recharger les données. Actualisez la page.', success: false });
      }
      return true;
    } catch (error) {
      const text = this.api.message(error);
      if (this.dialog()) this.dialogError.set(text); else this.notice.set({ text, success: false });
      return false;
    } finally { this.busy.set(false); }
  }
}
