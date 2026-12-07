import {
  Component,
  EventEmitter,
  Output
} from '@angular/core';

@Component({
  selector: 'app-start-screen',
  standalone: true,
  templateUrl: './start-screen.html',
  styleUrl: './start-screen.css'
})
export class StartScreenComponent {

  @Output()
  enter = new EventEmitter<void>();

  onEnter(): void {
    this.enter.emit();
  }
}