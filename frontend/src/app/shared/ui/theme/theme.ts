import { Component, computed, inject } from '@angular/core';
import { ThemeService } from '../../../core/services/theme/theme.service';
import { LucideMoon, LucideSun } from '@lucide/angular';

@Component({
  imports: [LucideMoon, LucideSun],
  selector: 'app-theme',
  styleUrl: './theme.css',
  templateUrl: './theme.html',
})
export class Theme {
  themeService = inject(ThemeService)

  toggleTheme(): void {
    this.themeService.toggleTheme()
  }

  isDark = computed(() => this.themeService.isDark());
}
