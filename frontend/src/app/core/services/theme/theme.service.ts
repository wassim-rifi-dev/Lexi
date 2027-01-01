import { Injectable, signal } from '@angular/core';
import { Theme } from '../../models/theme.type';

@Injectable({
    providedIn: 'root'
})
export class ThemeService {

    theme = signal<Theme>(
        localStorage.getItem('theme') === 'dark' ? 'dark' : 'light'
    );

    constructor() {
        this.applyTheme(this.theme())
    }

    private applyTheme(theme: Theme): void {
        document.documentElement.setAttribute('data-theme', theme);
        localStorage.setItem("theme", theme);
    }

    toggleTheme(): void {
        const newTheme: Theme = this.theme() == 'light' ? 'dark' : 'light';

        this.theme.set(newTheme);
        this.applyTheme(this.theme())
    }

    isDark(): boolean {
        return this.theme() === 'dark'
    }
}
