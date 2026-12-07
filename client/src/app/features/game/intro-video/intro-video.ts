
import {
  Component,
  ElementRef,
  EventEmitter,
  Output,
  ViewChild
} from '@angular/core';

@Component({
  selector: 'app-intro-video',
  standalone: true,
  templateUrl: './intro-video.html',
  styleUrl: './intro-video.css'
})
export class IntroVideoComponent {

  @ViewChild('introVideo')
  private introVideo!: ElementRef<HTMLVideoElement>;

  @Output()
  finished = new EventEmitter<void>();
  private finishedAlready = false;
  play(): void {
    this.finishedAlready = false;

    const video = this.introVideo.nativeElement;

    video.currentTime = 0;
    video.muted = false;
    video.volume = 1;

    video.play().catch(error => {
      console.error('Video playback failed:', error);
    });
  }

  skip(): void {
    this.finish();
  }

  onVideoEnded(): void {
    this.finish();
  }

  private finish(): void {
    if (this.finishedAlready) return;

    this.finishedAlready = true;

    const video = this.introVideo.nativeElement;

    video.pause();
    this.finished.emit();
  }

  onVideoReady(): void {
    console.log('Intro video is ready');
  }

  onVideoError(event: Event): void {
    const video = event.target as HTMLVideoElement;
    console.error('Video error:', video.error);
  }
}
