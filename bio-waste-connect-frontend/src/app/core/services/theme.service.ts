import { Injectable, signal, effect } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class ThemeService {
  isDarkMode = signal<boolean>(localStorage.getItem('theme') === 'dark');

  constructor() {
    effect(() => {
      const isDark = this.isDarkMode();
      localStorage.setItem('theme', isDark ? 'dark' : 'light');
      if (isDark) {
        document.body.classList.add('dark');
        document.body.classList.add('dark-theme');
      } else {
        document.body.classList.remove('dark');
        document.body.classList.remove('dark-theme');
      }
    });
  }

  setTheme(isDark: boolean) {
    this.isDarkMode.set(isDark);
  }

  toggleTheme() {
    this.isDarkMode.set(!this.isDarkMode());
  }
}
