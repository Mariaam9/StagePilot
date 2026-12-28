export type Role = 'admin' | 'enseignant' | 'etudiant';
export type StatutStage = 'PLANIFIE' | 'APPROUVE' | 'EN_COURS' | 'TERMINE' | 'ANNULE';
export type StatutEtape = 'A_VALIDER' | 'VALIDEE' | 'REFUSEE';
export type Section = 'dashboard' | 'stage' | 'avancements' | 'livrables' | 'reunions' | 'observations';
export type DetailTab = 'overview' | 'etapes' | 'avancements' | 'livrables' | 'reunions' | 'observations';
export type ContentKind = DetailTab | 'info' | 'progress' | 'donut' | 'weekly' | 'latest-observation' | 'stage-list';

export interface Session { id: number; email: string; nom: string; role: Role; }
export interface Csrf { header: string; token: string; }
export interface Stage { id: number; sujet: string; etudiant: string; enseignant: string; entreprise: string; dateDebut: string; dateFin: string; statut: StatutStage; }
export interface Etape { id: number; libelle: string; statut: StatutEtape; }
export interface Avancement { id: number; description: string; dateDeclaration: string; }
export interface Livrable { id: number; titre: string; lien: string | null; description: string | null; dateDepot: string; }
export interface Reunion { id: number; dateReunion: string; sujet: string; compteRendu: string | null; }
export interface Observation { id: number; dateObservation: string; contenu: string; recommandation: string | null; }
export interface StageData {
  stage: Stage; etapes: Etape[]; avancements: Avancement[];
  livrables: Livrable[]; reunions: Reunion[]; observations: Observation[];
}
export type FormKind = 'avancements' | 'livrables' | 'reunions' | 'observations';
export interface Field { name: string; label: string; type: 'text' | 'textarea' | 'date'; required: boolean; max: number; value: string; }
export interface FormState { mode: 'form'; title: string; kind: FormKind; id?: number; fields: Field[]; }
export type DialogState = { mode: 'detail'; tab: DetailTab } | FormState | { mode: 'livrable'; record: Livrable } | { mode: 'reunion'; record: Reunion };
