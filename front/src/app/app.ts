import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Level, LevelService } from './core/level.service';
import { ApiError } from './core/api-error';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly levelService = inject(LevelService);

  protected readonly levels = signal<Level[]>([]);
  protected readonly errorMessage = signal<string | null>(null);

  constructor() {
    this.levelService.getLevels().subscribe({
      next: (result) => this.levels.set(result),
      error: (error: ApiError) => this.errorMessage.set(error.message),
    });
  }
}
