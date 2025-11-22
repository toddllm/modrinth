import * as THREE from 'three';
import { Alex } from './entities/Alex.js';
import { Lica } from './entities/Lica.js';
import { World } from './world/World.js';
import { PowerSystem } from './systems/PowerSystem.js';
import { BotManager } from './systems/BotManager.js';
import { ProjectileSystem } from './systems/ProjectileSystem.js';
import { InputController } from './systems/InputController.js';

class Game {
    constructor() {
        this.scene = null;
        this.camera = null;
        this.renderer = null;
        this.alex = null;
        this.world = null;
        this.lica = null;
        this.powerSystem = null;
        this.botManager = null;
        this.projectileSystem = null;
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

        // Create Lica at Altar
        if (this.world.altarPosition) {
            this.lica = new Lica(this.scene);
            this.lica.position.copy(this.world.altarPosition);
            console.log('⚡ Lica spawned at Altar');
        }

        // Create systems
        this.powerSystem = new PowerSystem(this.alex, this.world, this.scene);
        this.botManager = new BotManager(this.scene, this.alex);
        this.projectileSystem = new ProjectileSystem(this.scene);
        this.inputController = new InputController(this.alex, this.camera, this.powerSystem, this.botManager);

        // Pass systems to Lica
        if (this.lica) {
            this.lica.setSystems(this.projectileSystem);
        }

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

        if (this.lica) {
            this.lica.update(delta, this.alex ? this.alex.position : null);
        }

        if (this.botManager) {
            this.botManager.update(delta);
        }

        if (this.powerSystem) {
            this.powerSystem.update(delta);
        }

        if (this.projectileSystem) {
            this.projectileSystem.update(delta);
        }

        if (this.world) {
            this.world.update(delta);
        }

        // Update camera to follow Alex
        if (this.alex && this.camera && this.inputController) {
            const { yaw, pitch } = this.inputController.cameraRotation;
            const distance = 20;

            // Target point (Alex's head/center)
            const target = this.alex.position.clone().add(new THREE.Vector3(0, 4, 0));

            // Calculate camera position based on spherical coordinates
            // We invert pitch for the Y calculation because positive pitch means looking up (so camera should be low)
            // We clamp the Y position to ensure camera doesn't go underground
            const cx = distance * Math.sin(yaw) * Math.cos(pitch);
            const cz = distance * Math.cos(yaw) * Math.cos(pitch);
            const cy = Math.max(2, distance * Math.sin(-pitch) + 4); // +4 to keep it relative to target height

            const cameraOffset = new THREE.Vector3(cx, cy, cz);
            const desiredPosition = target.clone().add(cameraOffset);

            // Use a small lerp for smooth movement, but fast enough to feel responsive
            this.camera.position.lerp(desiredPosition, 0.2);
            this.camera.lookAt(target);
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

        // Lica Locator
        const locator = document.getElementById('locator');
        if (this.lica && this.alex && this.camera) {
            locator.style.display = 'block';
            const distance = Math.round(this.alex.position.distanceTo(this.lica.position));
            document.getElementById('lica-distance').textContent = distance;

            // Calculate direction arrow
            // Get vector to Lica
            const toLica = this.lica.position.clone().sub(this.alex.position).normalize();
            toLica.y = 0; // Ignore height difference for arrow

            // Get camera forward vector
            const camForward = new THREE.Vector3();
            this.camera.getWorldDirection(camForward);
            camForward.y = 0;
            camForward.normalize();

            // Calculate angle difference
            const angle = Math.atan2(toLica.x, toLica.z) - Math.atan2(camForward.x, camForward.z);
            const degrees = THREE.MathUtils.radToDeg(angle);

            // Determine arrow
            // Normalize angle to -180 to 180
            let normalizedDeg = ((degrees + 180) % 360) - 180;
            if (normalizedDeg < -180) normalizedDeg += 360;

            let arrow = '⬆';
            if (normalizedDeg > 45 && normalizedDeg < 135) arrow = '⬅'; // Left (screen space is inverted relative to world?) No, let's test.
            // Actually, if target is to the left of camera, angle should be positive?
            // Let's stick to a simple rotation of the arrow character or just text.
            // Simple 8-way arrows
            if (normalizedDeg > -22.5 && normalizedDeg <= 22.5) arrow = '⬆';
            else if (normalizedDeg > 22.5 && normalizedDeg <= 67.5) arrow = '↖';
            else if (normalizedDeg > 67.5 && normalizedDeg <= 112.5) arrow = '⬅';
            else if (normalizedDeg > 112.5 && normalizedDeg <= 157.5) arrow = '↙';
            else if (normalizedDeg > 157.5 || normalizedDeg <= -157.5) arrow = '⬇';
            else if (normalizedDeg > -157.5 && normalizedDeg <= -112.5) arrow = '↘';
            else if (normalizedDeg > -112.5 && normalizedDeg <= -67.5) arrow = '➡';
            else if (normalizedDeg > -67.5 && normalizedDeg <= -22.5) arrow = '↗';

            document.getElementById('lica-direction').textContent = arrow;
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
