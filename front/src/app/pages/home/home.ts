import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BottomActions } from '../../shared/bottom-actions/bottom-actions';

@Component({
  imports: [RouterLink, BottomActions],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {}
