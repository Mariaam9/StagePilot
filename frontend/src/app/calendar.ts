// Fonctions pures : les dates de réunion sont des jours, sans horaire.
export function todayDate(now = new Date()): string {
  return now.getFullYear() + '-' + String(now.getMonth() + 1).padStart(2, '0') + '-' + String(now.getDate()).padStart(2, '0');
}
export function day(value: string | Date | null | undefined): string {
  if (!value) return '';
  const d = new Date(value);
  return Number.isNaN(d.getTime()) ? '' : d.toISOString().slice(0, 10);
}
export function formatDate(value: string | null | undefined): string {
  const d = day(value);
  return d ? calendarLabel(d, { day: '2-digit', month: '2-digit', year: 'numeric' }) : '—';
}
export function calendarLabel(value: string, options: Intl.DateTimeFormatOptions): string {
  if (!value) return '';
  return new Date(value + 'T00:00:00Z').toLocaleDateString('fr-FR', { ...options, timeZone: 'UTC' });
}
export function calendarDays(value: string): string[] {
  if (!value) return [];
  const [year, month] = value.split('-').map(Number);
  const offset = (new Date(Date.UTC(year, month - 1, 1)).getUTCDay() + 6) % 7;
  const count = new Date(Date.UTC(year, month, 0)).getUTCDate();
  return Array.from({length: Math.ceil((offset + count) / 7) * 7}, (_, i) => {
    const n = i - offset + 1;
    return n >= 1 && n <= count ? new Date(Date.UTC(year, month - 1, n)).toISOString().slice(0, 10) : '';
  });
}
export function initialCalendar(dates: string[], today: string): string {
  const sorted = dates.map(day).filter(Boolean).sort();
  return sorted.find(value => value >= today) || sorted[sorted.length - 1] || today;
}
export function moveMonth(value: string, offset: number, dates: string[], today: string): string {
  const [year, month] = value.split('-').map(Number);
  const start = new Date(Date.UTC(year, month - 1 + offset, 1)).toISOString().slice(0, 10);
  const target = start.slice(0, 7);
  const inMonth = dates.map(day).filter(d => d.startsWith(target)).sort();
  return inMonth[0] || (today.startsWith(target) ? today : start);
}
export function safeLink(value: string | null | undefined): string {
  if (!value) return '';
  try {
    const url = new URL(value);
    return ['https:', 'http:'].includes(url.protocol) ? url.href : '';
  } catch { return ''; }
}
