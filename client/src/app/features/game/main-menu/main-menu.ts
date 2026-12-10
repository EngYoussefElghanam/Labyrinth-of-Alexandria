
import {
  Component,
  EventEmitter,
  Output, OnInit, computed, inject, signal
} from '@angular/core';

import { CharacterPreviewComponent } from '../character-preview/character-preview';
import { firstValueFrom } from 'rxjs';
import { GameApiService } from '../../../services/game-api-service';
import { MazeSummaryDto } from '../../../models/game.models';
interface CharacterOption {
  name: string;
  description: string;
  modelPath: string;
}
/** Everything the player picked on the menu. */
export interface GameSelection {
  modelPath: string;
  mazeId?: string;
  levelId: 'EASY' | 'MEDIUM' | 'HARD';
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
export class MainMenuComponent implements OnInit {

  private readonly api = inject(GameApiService);

  @Output()
  startGame = new EventEmitter<GameSelection>();

  /** Mazes offered by the server (GET /api/mazes). */
  readonly mazes = signal<MazeSummaryDto[]>([]);
  readonly mazeIndex = signal(0);
  readonly level = signal<'EASY' | 'MEDIUM' | 'HARD'>('MEDIUM');

  readonly selectedMaze = computed(() => this.mazes()[this.mazeIndex()] ?? null);

  readonly selectedMazeName = computed(() => {
    const maze = this.selectedMaze();
    if (!maze) return 'LOADING...';
    return MainMenuComponent.MAZE_NAMES[maze.id] ?? maze.id.replace(/[-_]/g, ' ').toUpperCase();
  });

  private static readonly MAZE_NAMES: Record<string, string> = {
    'alexandria-1': 'THE ANCIENT RUINS',
    'alexandria-2': 'THE SUNKEN ARCHIVE'
  };

  ngOnInit(): void {
    firstValueFrom(this.api.listMazes())
      .then(list => this.mazes.set(list))
      .catch(() => this.mazes.set([]));
  }

  nextMaze(): void {
    const count = this.mazes().length;
    if (count > 0) this.mazeIndex.update(i => (i + 1) % count);
  }

  setLevel(level: 'EASY' | 'MEDIUM' | 'HARD'): void {
    this.level.set(level);
  }

  onStartGame(): void {
    this.startGame.emit({
      modelPath: this.selectedCharacter.modelPath,
      mazeId: this.selectedMaze()?.id,
      levelId: this.level()
    });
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
