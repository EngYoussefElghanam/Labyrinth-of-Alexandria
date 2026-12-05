
import { PlayerController } from '../player/player_controler';

export class KeyboardController {

    private pressedKeys = new Set<string>();

    constructor(
        private playerController: PlayerController
    ) { }

    onKeyDown(event: KeyboardEvent): void {

        const key = event.key.toLowerCase();

        let rowOffset = 0;
        let colOffset = 0;

        switch (key) {
            case 'w':
            case 'arrowup':
                rowOffset = -1;
                break;

            case 's':
            case 'arrowdown':
                rowOffset = 1;
                break;

            case 'a':
            case 'arrowleft':
                colOffset = -1;
                break;

            case 'd':
            case 'arrowright':
                colOffset = 1;
                break;

            default:
                return;
        }

        event.preventDefault();

        // Store the pressed key
        this.pressedKeys.add(key);

        // Update the requested direction
        this.playerController.heldDirection = {
            row: rowOffset,
            col: colOffset
        };

        // Update movement mode
        this.playerController.isRunning = event.shiftKey;

        this.playerController.currentSpeed = this.playerController.isRunning
            ? this.playerController.runSpeed
            : this.playerController.movementSpeed;

        // Start movement if the player is currently idle
        if (!this.playerController.isMoving) {

            const moved = this.playerController.movePlayer(
                rowOffset,
                colOffset
            );

            if (moved) {
                this.playerController.playAnimation(
                    this.playerController.isRunning ? 'Run' : 'Walk'
                );
            }
        }
    }

    onKeyUp(event: KeyboardEvent): void {

        const key = event.key.toLowerCase();

        const movementKeys = [
            'w', 'a', 's', 'd',
            'arrowup', 'arrowdown',
            'arrowleft', 'arrowright'
        ];

        // Ignore keys that are not movement keys
        if (!movementKeys.includes(key)) {
            return;
        }

        // Remove the released key from the pressed keys set
        this.pressedKeys.delete(key);

        // Get the remaining pressed movement keys
        const remainingKeys = [...this.pressedKeys].filter(
            pressedKey => movementKeys.includes(pressedKey)
        );

        // No movement keys are being held
        if (remainingKeys.length === 0) {

            this.playerController.heldDirection = null;

            if (!this.playerController.isMoving) {
                this.playerController.playAnimation('Idle');
            }

            return;
        }

        // Get the most recently pressed remaining direction
        const lastKey = remainingKeys[remainingKeys.length - 1];

        const directions: Record<string, { row: number; col: number }> = {
            w: { row: -1, col: 0 },
            arrowup: { row: -1, col: 0 },
            s: { row: 1, col: 0 },
            arrowdown: { row: 1, col: 0 },
            a: { row: 0, col: -1 },
            arrowleft: { row: 0, col: -1 },
            d: { row: 0, col: 1 },
            arrowright: { row: 0, col: 1 }
        };

        this.playerController.heldDirection = directions[lastKey];
    }
}
