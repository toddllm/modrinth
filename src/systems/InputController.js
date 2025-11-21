import * as THREE from 'three';

export class InputController {
    constructor(alex, camera, powerSystem, botManager) {
        this.alex = alex;
        this.camera = camera;
        this.powerSystem = powerSystem;
        this.botManager = botManager;

        this.keys = {};
        this.mouse = { x: 0, y: 0 };
        this.mouseDown = false;

        this.cameraRotation = { yaw: 0, pitch: 0 };
        this.sensitivity = 0.002;

        this.setupEventListeners();
    }

    setupEventListeners() {
        // Keyboard
        window.addEventListener('keydown', (e) => this.onKeyDown(e));
        window.addEventListener('keyup', (e) => this.onKeyUp(e));

        // Mouse
        window.addEventListener('mousedown', (e) => this.onMouseDown(e));
        window.addEventListener('mouseup', (e) => this.onMouseUp(e));
        window.addEventListener('mousemove', (e) => this.onMouseMove(e));

        // Pointer lock for better camera control
        document.body.addEventListener('click', () => {
            document.body.requestPointerLock();
        });

        // Update loop
        this.updateInterval = setInterval(() => this.update(), 16);
    }

    onKeyDown(event) {
        this.keys[event.key.toLowerCase()] = true;

        // Power activations
        switch(event.key) {
            case '1':
                this.powerSystem.pixelOverride();
                this.highlightPower('power-1');
                break;
            case '2':
                this.powerSystem.castleDrop();
                this.highlightPower('power-2');
                break;
            case '3':
                this.powerSystem.voidForge();
                this.highlightPower('power-3');
                break;
            case '4':
                this.powerSystem.summonBots();
                this.highlightPower('power-4');
                break;
            case '5':
                this.powerSystem.whiteholeCrown();
                this.highlightPower('power-5');
                break;
            case 'q':
            case 'Q':
                this.powerSystem.createPlatform();
                break;
            case 'e':
            case 'E':
                this.powerSystem.deleteBlocks();
                break;
            case 'r':
            case 'R':
                this.powerSystem.recolorPixels();
                break;
            case 'f':
            case 'F':
                // Fuse bots
                this.botManager.fuseBotsIntoCompiled();
                break;
        }
    }

    onKeyUp(event) {
        this.keys[event.key.toLowerCase()] = false;
    }

    onMouseDown(event) {
        this.mouseDown = true;
    }

    onMouseUp(event) {
        this.mouseDown = false;
    }

    onMouseMove(event) {
        if (document.pointerLockElement === document.body) {
            this.cameraRotation.yaw -= event.movementX * this.sensitivity;
            this.cameraRotation.pitch -= event.movementY * this.sensitivity;

            // Clamp pitch
            this.cameraRotation.pitch = Math.max(
                -Math.PI / 2,
                Math.min(Math.PI / 2, this.cameraRotation.pitch)
            );

            // Update camera
            this.camera.rotation.order = 'YXZ';
            this.camera.rotation.y = this.cameraRotation.yaw;
            this.camera.rotation.x = this.cameraRotation.pitch;
        }
    }

    update() {
        if (!this.alex) return;

        const moveDirection = new THREE.Vector3();

        // Calculate movement direction based on camera
        const forward = new THREE.Vector3(0, 0, -1);
        forward.applyQuaternion(this.camera.quaternion);
        forward.y = 0;
        forward.normalize();

        const right = new THREE.Vector3(1, 0, 0);
        right.applyQuaternion(this.camera.quaternion);
        right.y = 0;
        right.normalize();

        // WASD movement
        if (this.keys['w']) {
            moveDirection.add(forward);
        }
        if (this.keys['s']) {
            moveDirection.sub(forward);
        }
        if (this.keys['a']) {
            moveDirection.sub(right);
        }
        if (this.keys['d']) {
            moveDirection.add(right);
        }

        // Normalize diagonal movement
        if (moveDirection.length() > 0) {
            moveDirection.normalize();
        }

        // Apply movement
        if (moveDirection.length() > 0) {
            this.alex.move(moveDirection);
        }

        // Jump / Fly
        if (this.keys[' ']) {
            if (this.alex.isFlying) {
                this.alex.move(new THREE.Vector3(0, 1, 0));
            } else {
                this.alex.jump();
            }
        }

        // Fly down
        if (this.keys['shift']) {
            if (this.alex.isFlying) {
                this.alex.move(new THREE.Vector3(0, -1, 0));
            }
        }

        // Toggle flying (for testing)
        if (this.keys['g'] && !this.flyToggled) {
            this.alex.isFlying = !this.alex.isFlying;
            this.flyToggled = true;
            console.log(`Flight mode: ${this.alex.isFlying ? 'ON' : 'OFF'}`);
        }
        if (!this.keys['g']) {
            this.flyToggled = false;
        }
    }

    highlightPower(powerId) {
        // Visual feedback for power activation
        const element = document.getElementById(powerId);
        if (element) {
            element.classList.add('active');
            setTimeout(() => {
                element.classList.remove('active');
            }, 500);
        }
    }

    destroy() {
        clearInterval(this.updateInterval);
    }
}
