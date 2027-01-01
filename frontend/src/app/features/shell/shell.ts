import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-shell',
  imports: [RouterLink, RouterOutlet],
  template: `
    <nav>
      <a routerLink="/">Home</a>
      <a routerLink="/transactions">Transactions</a>
      <a routerLink="/accounts">Accounts</a>
      <a routerLink="/categories">Categories</a>
    </nav>
    <router-outlet />
  `,
})
export class Shell {}
