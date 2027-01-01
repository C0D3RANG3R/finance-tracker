import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { Accounts } from './features/accounts/accounts';
import { AuthPage } from './features/auth/auth-page';
import { Budgets } from './features/budgets/budgets';
import { Categories } from './features/categories/categories';
import { Home } from './features/home/home';
import { Shell } from './features/shell/shell';
import { Transactions } from './features/transactions/transactions';

export const routes: Routes = [
  { path: 'login', component: AuthPage, data: { mode: 'login' } },
  { path: 'register', component: AuthPage, data: { mode: 'register' } },
  {
    path: '',
    component: Shell,
    canActivate: [authGuard],
    children: [
      { path: '', component: Home },
      { path: 'transactions', component: Transactions },
      { path: 'budgets', component: Budgets },
      { path: 'accounts', component: Accounts },
      { path: 'categories', component: Categories },
    ],
  },
  { path: '**', redirectTo: '' },
];
