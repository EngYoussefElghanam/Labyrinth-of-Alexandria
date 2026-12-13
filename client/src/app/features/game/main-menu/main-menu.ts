import {
  Component,
  EventEmitter,
  OnDestroy,
  OnInit,
  Output,
  computed,
  inject,
  signal
} from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { GameApiService } from '../../../services/game-api-service';
import { LevelId, MazeSummaryDto } from '../../../models/game.models';

import { CharacterPreviewComponent } from '../character-preview/character-preview';

interface CharacterOption {
  name: string;
  description: string;
  modelPath: string;
  voicePath: string;
}

/** Everything the player picked on the menu. */
export interface GameSelection {
  modelPath: string;
  mazeId?: string;
  levelId: LevelId;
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
export class MainMenuComponent implements OnInit, OnDestroy {

  private readonly api = inject(GameApiService);
  private characterVoice?: HTMLAudioElement;

  @Output()
  startGame = new EventEmitter<GameSelection>();

  /** Mazes offered by the server (GET /api/mazes). */
  readonly mazes = signal<MazeSummaryDto[]>([]);
  readonly mazeIndex = signal(0);
  readonly level = signal<LevelId>('MEDIUM');

  readonly selectedMaze = computed(() => this.mazes()[this.mazeIndex()] ?? null);

  readonly selectedMazeName = computed(() => {
    const maze = this.selectedMaze();
    if (!maze) return 'LOADING…';
    return maze.id.replace(/[-_]/g, ' ').toUpperCase();
  });





  ngOnInit(): void {
    firstValueFrom(this.api.listMazes())
      .then(list => this.mazes.set(list))
      .catch(() => this.mazes.set([]));
  }

  /** Next maze; wraps from the last one back to the first. */
  nextMaze(): void {
    const count = this.mazes().length;
    if (count > 0) this.mazeIndex.update(i => (i + 1) % count);
  }

  /** Previous maze; wraps from the first one to the last. */
  previousMaze(): void {
    const count = this.mazes().length;
    if (count > 0) this.mazeIndex.update(i => (i - 1 + count) % count);
  }

  setLevel(level: LevelId): void {
    this.level.set(level);
  }

  onStartGame(): void {
    this.stopCharacterVoice();
    this.startGame.emit({
      modelPath: this.selectedCharacter.modelPath,
      mazeId: this.selectedMaze()?.id,
      levelId: this.level()
    });
  }

  characters: CharacterOption[] = [
    {
      name: 'YOUSSEF SHABEN',
      description: 'THE ALEXANDRIAN EXPLORER',
      modelPath: '/models/hero1.glb',
      voicePath: '/audio/characters/Youssef Shaben.wav'
    },
    {
      name: 'YOUSSEF ELGHNAM',
      description: 'THE ALEXANDRIAN EXPLORER',
      modelPath: '/models/hero2.glb',
      voicePath: '/audio/characters/Youssef Elghnam.wav'
    },
    {
      name: 'SAIF AHMED',
      description: 'THE ALEXANDRIAN EXPLORER',
      modelPath: '/models/hero3.glb',
      voicePath: '/audio/characters/Saif Ahmed.wav'
    },
    {
      name: 'YOUSSEF ELGNAINI',
      description: 'THE ALEXANDRIAN EXPLORER',
      modelPath: '/models/hero4.glb',
      voicePath: '/audio/characters/Youssef Elgnaini.wav'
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
    this.playSelectedCharacterVoice();
  }

  nextCharacter(): void {
    this.selectedCharacterIndex =
      (this.selectedCharacterIndex + 1)
      % this.characters.length;
    this.playSelectedCharacterVoice();
  }

  private playSelectedCharacterVoice(): void {
    this.stopCharacterVoice();
    this.characterVoice = new Audio(this.selectedCharacter.voicePath);
    void this.characterVoice.play().catch(() => undefined);
  }

  private stopCharacterVoice(): void {
    this.characterVoice?.pause();
    if (this.characterVoice) this.characterVoice.currentTime = 0;
    this.characterVoice = undefined;
  }

  ngOnDestroy(): void {
    this.stopCharacterVoice();
  }


}
