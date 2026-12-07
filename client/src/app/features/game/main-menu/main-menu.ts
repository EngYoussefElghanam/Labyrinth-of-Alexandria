
import {
  Component,
  EventEmitter,
  Output
} from '@angular/core';

import { CharacterPreviewComponent } from '../character-preview/character-preview';

interface CharacterOption {
  name: string;
  description: string;
  modelPath: string;
}

@Component({
  selector: 'app-main-menu',
  standalone: true,
  imports: [
    CharacterPreviewComponent
  ],
  templateUrl: './main-menu.html',
  styleUrl: './main-menu.css'
})
export class MainMenuComponent {

  @Output()
  startGame = new EventEmitter<string>();

  onStartGame(): void {
    this.startGame.emit(
      this.selectedCharacter.modelPath
    );
  }

  characters: CharacterOption[] = [
    {
      name: 'YOUSSEF SHABAN',
      description: 'THE ALEXANDRIAN EXPLORER',
      modelPath: '/models/hero1.glb'
    },
    {
      name: 'YOUSSEF ELGHANAM',
      description: 'THE ALEXANDRIAN EXPLORER',
      modelPath: '/models/hero2.glb'
    },
    {
      name: 'SEIF AHMED',
      description: 'THE ALEXANDRIAN EXPLORER',
      modelPath: '/models/hero3.glb'
    },
    {
      name: 'YOUSSEF ELGANINI',
      description: 'THE ALEXANDRIAN EXPLORER',
      modelPath: '/models/hero4.glb'
    }
  ];

  selectedCharacterIndex = 0;

  get selectedCharacter(): CharacterOption {
    return this.characters[this.selectedCharacterIndex];
  }

  previousCharacter(): void {
    this.selectedCharacterIndex =
      (this.selectedCharacterIndex - 1 + this.characters.length)
      % this.characters.length;
  }

  nextCharacter(): void {
    this.selectedCharacterIndex =
      (this.selectedCharacterIndex + 1)
      % this.characters.length;
  }


}
