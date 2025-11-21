import * as THREE from 'three';
import { Alex } from './entities/Alex.js';
import { World } from './world/World.js';
import { PowerSystem } from './systems/PowerSystem.js';
import { BotManager } from './systems/BotManager.js';
import { InputController } from './systems/InputController.js';

class Game {
    constructor() {
        this.scene = null;
        this.camera = null;
        this.renderer = null;
        this.alex = null;
        this.world = null;
        this.powerSystem = null;
        this.botManager = null;
        this.inputController = null;
        this.isRunning = false;
        this.clock = new THREE.Clock();

        this.setupEventListeners();
    }

    setupEventListeners() {
        window.addEventListener('game-start', () => this.init());
        window.addEventListener('resize', () => this.onWindowResize());
    }

    init() {
        if (this.isRunning) return;
        this.isRunning = true;

        // Setup Three.js scene
        this.scene = new THREE.Scene();
        this.scene.background = new THREE.Color(0x87CEEB); // Sky blue
        this.scene.fog = new THREE.Fog(0x87CEEB, 50, 200);

        // Setup camera
        this.camera = new THREE.PerspectiveCamera(
            75,
            window.innerWidth / window.innerHeight,
            0.1,
            1000
        );
        this.camera.position.set(0, 20, 30);

        // Setup renderer
        this.renderer = new THREE.WebGLRenderer({ antialias: true });
        this.renderer.setSize(window.innerWidth, window.innerHeight);
        this.renderer.shadowMap.enabled = true;
        this.renderer.shadowMap.type = THREE.PCFSoftShadowMap;
        document.body.appendChild(this.renderer.domElement);

        // Setup lighting
        const ambientLight = new THREE.AmbientLight(0xffffff, 0.6);
        this.scene.add(ambientLight);

        const directionalLight = new THREE.DirectionalLight(0xffffff, 0.8);
        directionalLight.position.set(50, 100, 50);
        directionalLight.castShadow = true;
        directionalLight.shadow.camera.left = -100;
        directionalLight.shadow.camera.right = 100;
        directionalLight.shadow.camera.top = 100;
        directionalLight.shadow.camera.bottom = -100;
        directionalLight.shadow.mapSize.width = 2048;
        directionalLight.shadow.mapSize.height = 2048;
        this.scene.add(directionalLight);

        // Create world
        this.world = new World(this.scene);
        this.world.generate();

        // Create Alex
        this.alex = new Alex(this.scene);
        this.alex.position.set(0, 15, 0);

        // Create systems
        this.powerSystem = new PowerSystem(this.alex, this.world, this.scene);
        this.botManager = new BotManager(this.scene, this.alex);
        this.inputController = new InputController(this.alex, this.camera, this.powerSystem, this.botManager);

        // Start game loop
        this.animate();

        console.log('🎮 Modrinth: Alex the King - Game Started!');
        console.log('👑 Alex the Pixel Sovereign has entered the realm');
    }

    animate() {
        if (!this.isRunning) return;
        requestAnimationFrame(() => this.animate());

        const delta = this.clock.getDelta();

        // Update systems
        if (this.alex) {
            this.alex.update(delta);
        }

        if (this.botManager) {
            this.botManager.update(delta);
        }

        if (this.powerSystem) {
            this.powerSystem.update(delta);
        }

        if (this.world) {
            this.world.update(delta);
        }

        // Update camera to follow Alex
        if (this.alex && this.camera) {
            const offset = new THREE.Vector3(0, 8, 15);
            offset.applyQuaternion(this.camera.quaternion);
            const targetPosition = this.alex.position.clone().add(offset);
            this.camera.position.lerp(targetPosition, 0.1);
            this.camera.lookAt(this.alex.position);
        }

        // Update UI
        this.updateUI();

        // Render
        this.renderer.render(this.scene, this.camera);
    }

    updateUI() {
        if (this.botManager) {
            document.getElementById('bot-count').textContent = this.botManager.bots.length;
        }
        if (this.world) {
            document.getElementById('structure-count').textContent = this.world.structures.length;
        }
    }

    onWindowResize() {
        if (!this.camera || !this.renderer) return;

        this.camera.aspect = window.innerWidth / window.innerHeight;
        this.camera.updateProjectionMatrix();
        this.renderer.setSize(window.innerWidth, window.innerHeight);
    }
}

// Initialize game
const game = new Game();
window.game = game; // For debugging
