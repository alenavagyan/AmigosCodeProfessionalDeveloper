import { Component } from '@angular/core';
import {MyFirstComponent} from './my-first/my-first.component';

@Component({
  selector: 'app-root',
  imports: [MyFirstComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent {
  title: string = 'angular';

  protected clickCount: number = 0;
  protected lastCreatedElement: string = '';

  protected handleChildClick(): void {
    this.clickCount++;
  }

  displayLastElementCreated($event: string): void {
    this.lastCreatedElement = $event;
  }
}
