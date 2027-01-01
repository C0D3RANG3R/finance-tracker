import { Component } from '@angular/core';

// Styles a real <button>, so keyboard and form behaviour come free
@Component({
  selector: 'button[appButton]',
  template: '<ng-content />',
  styles: `
    :host { font: inherit; font-weight: 600; padding: .6rem 1.25rem; cursor: pointer;
      border: 2px solid var(--accent); border-radius: 4px;
      background: var(--accent); color: var(--paper); }
    :host:disabled { opacity: .5; cursor: not-allowed; }
    :host:focus-visible { outline: 3px solid var(--ink); outline-offset: 2px; }
  `,
})
export class Button {}
