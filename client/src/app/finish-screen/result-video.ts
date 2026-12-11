import {
    AfterViewInit,
    Component,
    ElementRef,
    EventEmitter,
    Input,
    Output,
    ViewChild
} from '@angular/core';

/**
 * Fullscreen cinematic played before the win / game-over screen.
 * Emits `finished` when the video ends, fails to load, or the player skips it.
 */
@Component({
    selector: 'app-result-video',
    standalone: true,
    template: `
    <div class="result-video-screen">
      <video
        #video
        class="result-video"
        [src]="src"
        playsinline
        preload="auto"
        (ended)="finish()"
        (error)="finish()">
      </video>

      <button class="skip-button" type="button" (click)="finish()">
        SKIP
      </button>
    </div>
  `,
    styles: [`
    :host {
      position: fixed;
      inset: 0;
      display: block;
      z-index: 100;
      background: #000;
    }

    .result-video-screen {
      position: absolute;
      inset: 0;
      overflow: hidden;
      background: #000;
    }

    .result-video {
      display: block;
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .skip-button {
      position: absolute;
      bottom: 5%;
      right: 5%;
      padding: 12px 28px;
      color: white;
      background: rgba(0, 0, 0, 0.45);
      border: 1px solid rgba(255, 255, 255, 0.65);
      cursor: pointer;
      font-size: 13px;
      letter-spacing: 3px;
      transition: 0.3s;
    }

    .skip-button:hover {
      background: rgba(190, 145, 65, 0.8);
      border-color: #d9ad60;
    }
  `]
})
export class ResultVideoComponent implements AfterViewInit {

    /** Video URL, for example /videos/win.mp4 */
    @Input({ required: true }) src = '';

    @Output() finished = new EventEmitter<void>();

    @ViewChild('video', { static: true })
    private video!: ElementRef<HTMLVideoElement>;

    private done = false;

    ngAfterViewInit(): void {
        const video = this.video.nativeElement;

        video.volume = 1;

        video.play().catch(() => {
            // Some browsers block sound without a recent click: retry muted, then give up.
            video.muted = true;
            video.play().catch(() => this.finish());
        });
    }

    finish(): void {
        if (this.done) return;

        this.done = true;

        this.video.nativeElement.pause();
        this.finished.emit();
    }
}