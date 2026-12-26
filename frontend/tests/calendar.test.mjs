import test from 'node:test';
import assert from 'node:assert/strict';
import {calendarDays, initialCalendar, moveMonth, day, safeLink} from '../src/app/calendar.ts';

test('calendrier de février 2027 : 28 jours, lundi en première colonne', () => {
  const cells=calendarDays('2027-02-10');
  assert.equal(cells.length,28);
  assert.equal(cells[0],'2027-02-01');
  assert.equal(cells.at(-1),'2027-02-28');
});
test('année bissextile et mois occupant six semaines', () => {
  assert.equal(calendarDays('2028-02-01').filter(Boolean).length,29);
  assert.equal(calendarDays('2026-08-01').length,42);
});
test('navigation mois précédent/suivant avec changement d’année', () => {
  assert.equal(moveMonth('2027-01-10',-1,[],'2027-01-01'),'2026-12-01');
  assert.equal(moveMonth('2026-12-10',1,['2027-01-15'],'2026-12-20'),'2027-01-15');
});
test('sélection de la prochaine réunion, sinon dernière ou aujourd’hui', () => {
  assert.equal(initialCalendar(['2027-02-10','2027-01-01'],'2027-01-08'),'2027-02-10');
  assert.equal(initialCalendar(['2027-01-01'],'2027-01-08'),'2027-01-01');
  assert.equal(initialCalendar([],'2027-01-08'),'2027-01-08');
});
test('dates UTC et rejet des liens non HTTP', () => {
  assert.equal(day('2027-02-10T00:00:00.000+00:00'),'2027-02-10');
  assert.equal(day('invalide'),'');
  assert.equal(safeLink('javascript:alert(1)'),'');
  assert.equal(safeLink('https://example.com/doc'),'https://example.com/doc');
});
