import { Component, inject, input } from '@angular/core';
import { Location } from '@angular/common';

@Component({
  selector: 'app-bottom-actions',
  templateUrl: './bottom-actions.html',
  host: {
    class:
      'sticky bottom-0 mt-auto flex flex-col gap-3 bg-base-100 pt-4 pb-2 lg:static lg:mt-10 lg:flex-row lg:items-center lg:justify-between lg:border-t lg:border-base-300 lg:pt-5 lg:pb-0',
  },
})
export class BottomActions {
  private readonly location = inject(Location);

  readonly withBackButton = input(false);

  protected goBack(): void {
    this.location.back();
  }
}
