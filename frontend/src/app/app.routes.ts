import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { AuthPage } from './features/auth/auth-page';
import { Home } from './features/home/home';

export const routes: Routes = [
  { path: 'login', component: AuthPage, data: { mode: 'login' } },
  { path: 'register', component: AuthPage, data: { mode: 'register' } },
  { path: '', component: Home, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];
