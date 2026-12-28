import { Component, computed, inject } from '@angular/core';
import { StageStore } from './stage-store.service';
import { calendarDays, calendarLabel, day, todayDate } from './calendar';

@Component({
  selector: 'app-calendar',
  templateUrl: './calendar.component.html'
})
export class CalendarComponent {
  readonly store = inject(StageStore);
  readonly today = todayDate();
  readonly weekdays = ['Lun','Mar','Mer','Jeu','Ven','Sam','Dim'];
  readonly cells = computed(() => calendarDays(this.store.calendarDate()).map(date => ({
    date, number: date ? Number(date.slice(-2)) : 0,
    meetings: (this.store.data()?.reunions || []).filter(r => day(r.dateReunion) === date)
  })));
  readonly selectedMeetings = computed(() => (this.store.data()?.reunions || []).filter(r => day(r.dateReunion) === this.store.calendarDate()));
  readonly monthLabel = computed(() => {
    const text = calendarLabel(this.store.calendarDate(), {month:'long',year:'numeric'});
    return text.charAt(0).toUpperCase() + text.slice(1);
  });
  readonly selectedLabel = computed(() => calendarLabel(this.store.calendarDate(), {day:'numeric',month:'long',year:'numeric'}));
  label(date: string, count: number): string {
    return calendarLabel(date, { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' }) + ', ' + count + ' réunion(s)';
  }
}
