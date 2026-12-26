import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, withHashLocation, Routes } from '@angular/router';
import { AppComponent } from './app/app.component';
import { StagePageComponent } from './app/stage-page.component';

const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  ...['dashboard','stage','avancements','livrables','reunions','observations'].map(section =>
    ({ path: section, component: StagePageComponent, data: { section } })),
  { path: '**', redirectTo: 'dashboard' }
];

bootstrapApplication(AppComponent, {
  providers: [provideHttpClient(), provideRouter(routes, withHashLocation())]
}).catch(error => console.error(error));
