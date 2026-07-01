import { Component, Input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-logo',
  standalone: true,
  imports: [RouterLink],
  template: `
    <a routerLink="/" class="flex items-center gap-2 font-bold {{ className }}">
      <span class="grid h-9 w-9 place-items-center rounded-xl bg-primary text-white shadow-md">
        <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" class="h-5 w-5">
          <path d="M7 11V7a5 5 0 0 1 8.2-3.8l2.9 2.6"/>
          <path d="M19 12V8a5 5 0 0 0-8.2-3.8L7.9 6.8"/>
          <path d="M11 13V9a5 5 0 0 1 8.2-3.8l2.9 2.6"/>
          <path d="m14 21-3-3 3-3"/>
          <path d="M3 14h4a5 5 0 0 1 3.8 8.2L8.2 25.1"/>
          <path d="M15 14h4a5 5 0 0 0-3.8-8.2l-2.6 2.9"/>
          <path d="m7 17 3 3-3 3"/>
        </svg>
      </span>
      <span class="text-lg tracking-tight text-foreground {{ textClassName }}">
        BioWaste <span class="text-primary">Connect</span>
      </span>
    </a>
  `
})
export class LogoComponent {
  @Input() className = '';
  @Input() textClassName = '';
}
