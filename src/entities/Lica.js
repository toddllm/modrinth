import * as THREE from 'three';

export class Lica {
    constructor(scene) {
        this.scene = scene;
        this.group = new THREE.Group();
        this.position = this.group.position;
        this.velocity = new THREE.Vector3();

        // Stats
        this.maxHealth = 1000;
        this.health = this.maxHealth;
        this.speed = 8;
        this.isFlying = true; // Lica always flies

        // State
        this.target = null; // Target to attack (e.g., Alex)
        this.animationTime = 0;

        this.createModel();
        this.scene.add(this.group);
    }

    createModel() {
        // Load texture
        const textureLoader = new THREE.TextureLoader();
        const texture = textureLoader.load('/textures/Mylocs_Lica.png');
        texture.magFilter = THREE.NearestFilter; // Pixel art style

        // Create a simple 3D representation (Vex-like size: small)
        // Using a box with the texture applied
        const geometry = new THREE.BoxGeometry(1.5, 2, 1.5); // Small size
        const material = new THREE.MeshLambertMaterial({
            map: texture,
            transparent: true,
            alphaTest: 0.5
        });

        this.mesh = new THREE.Mesh(geometry, material);
        this.mesh.castShadow = true;
        this.mesh.receiveShadow = true;
        this.mesh.position.y = 0; // Center

        this.group.add(this.mesh);

        // Eyes (for lightning origin)
        this.leftEye = new THREE.Object3D();
        this.leftEye.position.set(-0.3, 0.5, 0.8);
        this.group.add(this.leftEye);

        this.rightEye = new THREE.Object3D();
        this.rightEye.position.set(0.3, 0.5, 0.8);
        this.group.add(this.rightEye);

        // Glow aura
        const glowGeo = new THREE.SphereGeometry(2, 16, 16);
        const glowMat = new THREE.MeshBasicMaterial({
            color: 0xFFFFFF,
            transparent: true,
            opacity: 0.2,
            side: THREE.BackSide
        });
        this.aura = new THREE.Mesh(glowGeo, glowMat);
        this.group.add(this.aura);
    }

    setSystems(projectileSystem) {
        this.projectileSystem = projectileSystem;
    }

    update(delta, playerPosition) {
        this.animationTime += delta;

        // Hover animation
        this.mesh.position.y = Math.sin(this.animationTime * 3) * 0.2;

        // Aura pulse
        if (this.aura) {
            this.aura.scale.setScalar(1 + Math.sin(this.animationTime * 5) * 0.1);
        }

        // Face player if close
        if (playerPosition) {
            const lookTarget = playerPosition.clone();
            lookTarget.y = this.position.y; // Keep upright
            this.group.lookAt(lookTarget);

            // AI Logic (Simple state machine)
            const distance = this.position.distanceTo(playerPosition);

            if (distance < 30) {
                // Randomly attack
                if (Math.random() < 0.01) {
                    this.attackLightning(playerPosition);
                }
                if (Math.random() < 0.005) {
                    this.inhale(playerPosition, delta);
                }
                if (Math.random() < 0.001) {
                    this.zennerUltimate(playerPosition);
                }
            }
        }
    }

    // Abilities

    attackLightning(targetPosition) {
        if (!this.projectileSystem) return;
        console.log('⚡ Lica uses Lightning Eyes!');

        // Left eye
        const leftEyePos = new THREE.Vector3();
        this.leftEye.getWorldPosition(leftEyePos);
        this.projectileSystem.createLightning(leftEyePos, targetPosition);

        // Right eye
        const rightEyePos = new THREE.Vector3();
        this.rightEye.getWorldPosition(rightEyePos);
        this.projectileSystem.createLightning(rightEyePos, targetPosition);
    }

    inhale(targetPosition, delta) {
        console.log('🌬️ Lica uses Inhale!');
        // Pull player towards Lica
        // This would ideally affect the player's velocity, but for now we'll just simulate the pull visual/logic
        // In a real physics system, we'd apply force to the player body.
        // Here we can just show a visual effect or log it.

        // Visual effect: Particles moving towards Lica (simplified)
        if (this.projectileSystem) {
            // Create a "reverse projectile" visual? 
            // For now, just lightning from target to mouth
            const mouthPos = this.position.clone(); // Approx
            this.projectileSystem.createLightning(targetPosition, mouthPos);
        }
    }

    zennerUltimate(targetPosition) {
        if (!this.projectileSystem) return;
        console.log('☠️ Lica uses Zenner Ultimate!');

        // Summon bone shield (visual only for now)
        // Summon fangs around target
        for (let i = 0; i < 5; i++) {
            const angle = (i / 5) * Math.PI * 2;
            const radius = 3;
            const fangPos = targetPosition.clone();
            fangPos.x += Math.cos(angle) * radius;
            fangPos.z += Math.sin(angle) * radius;

            setTimeout(() => {
                this.projectileSystem.createEvokerFang(fangPos);
            }, i * 200);
        }

        // Heart projectile
        this.projectileSystem.createHeartProjectile(this.position.clone().add(new THREE.Vector3(0, 2, 0)), targetPosition);
    }

    eclipseFusion() {
        console.log('🌑 Lica starts Eclipse Fusion!');
        // Visual change
        if (this.aura) {
            this.aura.material.color.setHex(0x000000);
            this.aura.material.opacity = 0.8;
        }
        // TODO: Implement block fusion logic
    }
}
