import { Component, inject } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterOutlet } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { filter, map } from 'rxjs';
import { Location } from '@angular/common';

const PAGES_WITHOUT_BACK_BUTTON = ['/', '/reservation/confirmer', '/reservation/annuler'];

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './layout.html',
})
export class Layout {
  private readonly router = inject(Router);
  private readonly location = inject(Location);

  protected readonly showButton = toSignal(
    this.router.events.pipe(
      filter((event) => event instanceof NavigationEnd),
      map((event) => {
        const path = event.urlAfterRedirects.split('?')[0];
        return !PAGES_WITHOUT_BACK_BUTTON.includes(path);
      }),
    ),
    { initialValue: false },
  );

  protected goBack(): void {
    this.location.back();
  }
}
