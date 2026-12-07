
import {
  AfterViewInit,
  Component,
  ElementRef,
  Input,
  OnChanges,
  OnDestroy,
  SimpleChanges,
  ViewChild
} from '@angular/core';

import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';

@Component({
  selector: 'app-character-preview',
  standalone: true,
  templateUrl: './character-preview.html',
  styleUrl: './character-preview.css'
})
export class CharacterPreviewComponent
  implements AfterViewInit, OnChanges, OnDestroy {

  @Input() modelPath = '/models/hero1.glb';

  @ViewChild('previewContainer')
  private previewContainer!: ElementRef<HTMLDivElement>;

  private scene!: THREE.Scene;
  private camera!: THREE.PerspectiveCamera;
  private renderer!: THREE.WebGLRenderer;

  private mixer?: THREE.AnimationMixer;
  private character?: THREE.Group;

  private clock = new THREE.Clock();
  private animationId = 0;
  private resizeObserver?: ResizeObserver;

  ngAfterViewInit(): void {
    this.initScene();
    this.loadCharacter();
    this.startRendering();
    this.observeResize();
  }

  // Reload the model whenever the selected character changes
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['modelPath'] && this.renderer) {
      this.loadCharacter();
    }
  }

  private initScene(): void {
    const container = this.previewContainer.nativeElement;

    const width = container.clientWidth || 800;
    const height = container.clientHeight || 500;

    this.scene = new THREE.Scene();

    this.camera = new THREE.PerspectiveCamera(
      35,
      width / height,
      0.1,
      100
    );

    this.camera.position.set(0, 3.2, 9);
    this.camera.lookAt(0, 2, 0);

    this.renderer = new THREE.WebGLRenderer({
      alpha: true,
      antialias: true
    });

    this.renderer.setPixelRatio(
      Math.min(window.devicePixelRatio, 2)
    );

    this.renderer.setSize(width, height);
    this.renderer.setClearColor(0x000000, 0);

    this.renderer.outputColorSpace = THREE.SRGBColorSpace;
    this.renderer.toneMapping = THREE.ACESFilmicToneMapping;
    this.renderer.toneMappingExposure = 1.2;

    container.appendChild(this.renderer.domElement);

    this.addLighting();
  }

  private addLighting(): void {
    const ambientLight = new THREE.HemisphereLight(
      0xffe6bd,
      0x29202a,
      2.2
    );

    this.scene.add(ambientLight);

    const mainLight = new THREE.DirectionalLight(
      0xffe0ae,
      3
    );

    mainLight.position.set(4, 8, 5);
    this.scene.add(mainLight);

    const fillLight = new THREE.DirectionalLight(
      0x91b7d8,
      1.5
    );

    fillLight.position.set(-5, 4, -3);
    this.scene.add(fillLight);
  }

  private loadCharacter(): void {
    // Remove the previous character before loading another one
    if (this.character) {
      this.scene.remove(this.character);
      this.disposeCharacter(this.character);
      this.character = undefined;
    }

    this.mixer?.stopAllAction();
    this.mixer = undefined;

    const loader = new GLTFLoader();

    loader.load(
      this.modelPath,

      (gltf) => {
        const character = gltf.scene;

        this.character = character;
        this.scene.add(character);

        // Calculate model dimensions
        const box = new THREE.Box3().setFromObject(character);

        const size = new THREE.Vector3();
        box.getSize(size);

        if (size.y === 0) {
          console.error('Character model has invalid dimensions.');
          return;
        }

        // Normalize character height
        const targetHeight = 5;
        const scale = targetHeight / size.y;

        character.scale.setScalar(scale);

        // Recalculate bounds after scaling
        const scaledBox = new THREE.Box3().setFromObject(character);

        const scaledCenter = new THREE.Vector3();
        scaledBox.getCenter(scaledCenter);

        // Center character horizontally
        character.position.x -= scaledCenter.x;
        character.position.z -= scaledCenter.z;

        // Put character feet on ground level
        character.position.y -= scaledBox.min.y;

        // Keep the same camera framing
        this.camera.position.set(
          0,
          targetHeight * 1,
          targetHeight * 2.2
        );

        this.camera.lookAt(
          0,
          targetHeight * 0.80,
          0
        );

        // Display available animation names
        console.log(
          `Animations in ${this.modelPath}:`,
          gltf.animations.map(clip => clip.name)
        );

        // Find Victory animation
        const victoryAnimation = gltf.animations.find(
          clip => clip.name.toLowerCase().includes('victory')
        );

        if (victoryAnimation) {
          this.mixer = new THREE.AnimationMixer(character);

          const action = this.mixer.clipAction(victoryAnimation);

          action.reset();
          action.setLoop(THREE.LoopRepeat, Infinity);
          action.play();

          console.log(`Victory started for ${this.modelPath}`);
        } else {
          console.warn(
            `No Victory animation found in ${this.modelPath}`
          );
        }
      },

      undefined,

      (error) => {
        console.error(
          `Failed to load ${this.modelPath}:`,
          error
        );
      }
    );
  }

  private disposeCharacter(character: THREE.Group): void {
    character.traverse((object) => {
      if (object instanceof THREE.Mesh) {
        object.geometry.dispose();

        const materials = Array.isArray(object.material)
          ? object.material
          : [object.material];

        materials.forEach(material => material.dispose());
      }
    });
  }

  private startRendering(): void {
    const animate = () => {
      this.animationId = requestAnimationFrame(animate);

      const delta = this.clock.getDelta();

      this.mixer?.update(delta);

      this.renderer.render(this.scene, this.camera);
    };

    animate();
  }

  private observeResize(): void {
    this.resizeObserver = new ResizeObserver(() => {
      const container = this.previewContainer.nativeElement;

      const width = container.clientWidth;
      const height = container.clientHeight;

      if (width === 0 || height === 0) {
        return;
      }

      this.camera.aspect = width / height;
      this.camera.updateProjectionMatrix();

      this.renderer.setSize(width, height);
    });

    this.resizeObserver.observe(
      this.previewContainer.nativeElement
    );
  }

  ngOnDestroy(): void {
    cancelAnimationFrame(this.animationId);

    this.resizeObserver?.disconnect();

    this.mixer?.stopAllAction();

    if (this.character) {
      this.scene.remove(this.character);
      this.disposeCharacter(this.character);
    }

    this.renderer?.dispose();
  }
}
