import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'pazienti' },
  {
    path: 'pazienti',
    loadComponent: () => import('./features/patients/patient-search.component').then((m) => m.PatientSearchComponent),
  },
];
