import * as THREE from 'three';

export class PowerSystem {
    constructor(alex, world, scene) {
        this.alex = alex;
        this.world = world;
        this.scene = scene;
        this.activePower = null;
        this.cooldowns = {};
        this.effects = [];
    }

    // Power 1: Pixel Override - control and rewrite pixel/voxel attacks
    pixelOverride() {
        if (this.isOnCooldown('pixelOverride')) return;

        console.log('⚡ PIXEL OVERRIDE ACTIVATED');
        this.alex.activatePower('Pixel Override');

        // Create a field that freezes and controls pixels around Alex
        const radius = 20;
        const overrideField = this.createOverrideField(this.alex.position, radius);

        // Recolor nearby blocks to Alex's purple color
        this.world.recolorBlocksInRadius(this.alex.position, radius, 0x9966FF);

        // Remove field after duration
        setTimeout(() => {
            this.scene.remove(overrideField);
        }, 3000);

        this.setCooldown('pixelOverride', 5000);
    }

    createOverrideField(position, radius) {
        const geometry = new THREE.SphereGeometry(radius, 32, 32);
        const material = new THREE.MeshBasicMaterial({
            color: 0x9966FF,
            transparent: true,
            opacity: 0.2,
            wireframe: true
        });
        const field = new THREE.Mesh(geometry, material);
        field.position.copy(position);

        this.scene.add(field);
        this.effects.push(field);

        // Animate
        let scale = 0;
        const animate = () => {
            if (scale < 1) {
                scale += 0.05;
                field.scale.setScalar(scale);
                field.rotation.y += 0.1;
                requestAnimationFrame(animate);
            }
        };
        animate();

        return field;
    }

    // Power 2: Castle Drop - instantly summon structures
    castleDrop() {
        if (this.isOnCooldown('castleDrop')) return;

        console.log('⚡ CASTLE DROP ACTIVATED');
        this.alex.activatePower('Castle Drop');

        // Spawn a castle in front of Alex
        const spawnPos = this.alex.position.clone();
        spawnPos.z += 20;

        // Create dramatic sky effect
        this.createSkyRip(spawnPos);

        // Drop the castle
        setTimeout(() => {
            this.world.createCastle(spawnPos.x, 0, spawnPos.z);
        }, 1000);

        this.setCooldown('castleDrop', 15000);
    }

    createSkyRip(position) {
        // Whitehole effect in the sky
        const geometry = new THREE.RingGeometry(5, 20, 32);
        const material = new THREE.MeshBasicMaterial({
            color: 0xFFFFFF,
            side: THREE.DoubleSide,
            transparent: true,
            opacity: 0.8
        });
        const rip = new THREE.Mesh(geometry, material);
        rip.position.set(position.x, 50, position.z);
        rip.rotation.x = -Math.PI / 2;

        this.scene.add(rip);

        // Animate
        let time = 0;
        const animate = () => {
            if (time < 2) {
                time += 0.016;
                rip.scale.setScalar(1 + Math.sin(time * 10) * 0.2);
                rip.material.opacity = 0.8 - time * 0.4;
                requestAnimationFrame(animate);
            } else {
                this.scene.remove(rip);
            }
        };
        animate();
    }

    // Power 3: Void Forge - create weapons/items from orbiting blocks
    voidForge() {
        if (this.isOnCooldown('voidForge')) return;

        console.log('⚡ VOID FORGE ACTIVATED');
        this.alex.activatePower('Void Forge');

        // Create orbiting blocks
        const orbitingBlocks = [];
        const blockCount = 12;

        for (let i = 0; i < blockCount; i++) {
            const geometry = new THREE.BoxGeometry(1, 1, 1);
            const material = new THREE.MeshLambertMaterial({
                color: new THREE.Color().setHSL(i / blockCount, 1, 0.5)
            });
            const block = new THREE.Mesh(geometry, material);

            const angle = (i / blockCount) * Math.PI * 2;
            const radius = 8;
            block.position.set(
                this.alex.position.x + Math.cos(angle) * radius,
                this.alex.position.y + 5,
                this.alex.position.z + Math.sin(angle) * radius
            );

            this.scene.add(block);
            orbitingBlocks.push({ mesh: block, angle, radius });
        }

        // Orbit animation
        let orbitTime = 0;
        const orbitSpeed = 3;

        const orbitAnimate = () => {
            if (orbitTime < 3) {
                orbitTime += 0.016;

                orbitingBlocks.forEach((block, i) => {
                    block.angle += 0.05 * orbitSpeed;
                    block.radius -= 0.05;

                    block.mesh.position.set(
                        this.alex.position.x + Math.cos(block.angle) * block.radius,
                        this.alex.position.y + 5 + Math.sin(orbitTime * 3) * 2,
                        this.alex.position.z + Math.sin(block.angle) * block.radius
                    );

                    block.mesh.rotation.x += 0.1;
                    block.mesh.rotation.y += 0.1;
                });

                requestAnimationFrame(orbitAnimate);
            } else {
                // Forge the weapon
                this.createForgedWeapon();

                // Remove orbiting blocks
                orbitingBlocks.forEach(block => {
                    this.scene.remove(block.mesh);
                });
            }
        };
        orbitAnimate();

        this.setCooldown('voidForge', 10000);
    }

    createForgedWeapon() {
        // Create a powerful pixel sword
        const swordGroup = new THREE.Group();

        // Blade
        const blade = new THREE.Mesh(
            new THREE.BoxGeometry(0.5, 6, 0.2),
            new THREE.MeshLambertMaterial({
                color: 0x00FFFF,
                emissive: 0x00FFFF,
                emissiveIntensity: 0.5
            })
        );
        blade.position.y = 3;
        swordGroup.add(blade);

        // Handle
        const handle = new THREE.Mesh(
            new THREE.BoxGeometry(0.3, 2, 0.3),
            new THREE.MeshLambertMaterial({ color: 0x9966FF })
        );
        swordGroup.add(handle);

        // Guard
        const guard = new THREE.Mesh(
            new THREE.BoxGeometry(2, 0.3, 0.3),
            new THREE.MeshLambertMaterial({ color: 0xFFD700 })
        );
        guard.position.y = 1;
        swordGroup.add(guard);

        swordGroup.position.copy(this.alex.position);
        swordGroup.position.y += 8;
        swordGroup.rotation.z = Math.PI / 4;

        this.scene.add(swordGroup);

        // Float and spin
        let weaponTime = 0;
        const weaponAnimate = () => {
            if (weaponTime < 5) {
                weaponTime += 0.016;
                swordGroup.rotation.y += 0.05;
                swordGroup.position.y = this.alex.position.y + 8 + Math.sin(weaponTime * 2) * 0.5;
                requestAnimationFrame(weaponAnimate);
            } else {
                this.scene.remove(swordGroup);
            }
        };
        weaponAnimate();

        console.log('⚔️ Void Forged Weapon created!');
    }

    // Power 4: Summon Bots (handled by BotManager, this triggers it)
    summonBots() {
        if (this.isOnCooldown('summonBots')) return;

        console.log('⚡ SUMMONING PIXEL BOTS');
        this.alex.activatePower('Bot Summon');

        // This will be handled by BotManager
        window.dispatchEvent(new CustomEvent('summon-bots', {
            detail: { position: this.alex.position }
        }));

        this.setCooldown('summonBots', 8000);
    }

    // Power 5: Whitehole Crown - dimensional rip
    whiteholeCrown() {
        if (this.isOnCooldown('whiteholeCrown')) return;

        console.log('⚡ WHITEHOLE CROWN ACTIVATED');
        this.alex.activatePower('Whitehole Crown');

        // Create massive whitehole effect
        const whitehole = this.createWhitehole(this.alex.position);

        // Pull in nearby blocks
        const pullRadius = 30;
        const pulledBlocks = [];

        this.world.blocks.forEach(block => {
            const distance = block.position.distanceTo(this.alex.position);
            if (distance <= pullRadius && Math.random() > 0.5) {
                pulledBlocks.push({
                    mesh: block,
                    originalPos: block.position.clone()
                });
            }
        });

        // Animate blocks being pulled
        let pullTime = 0;
        const pullAnimate = () => {
            if (pullTime < 2) {
                pullTime += 0.016;

                pulledBlocks.forEach(({ mesh, originalPos }) => {
                    const dirToAlex = this.alex.position.clone()
                        .sub(mesh.position)
                        .normalize()
                        .multiplyScalar(0.5);

                    mesh.position.add(dirToAlex);
                    mesh.rotation.x += 0.1;
                    mesh.rotation.y += 0.1;
                });

                requestAnimationFrame(pullAnimate);
            } else {
                // Explosion!
                this.createExplosion(this.alex.position, pullRadius);

                // Return blocks or remove them
                pulledBlocks.forEach(({ mesh }) => {
                    this.scene.remove(mesh);
                    const index = this.world.blocks.indexOf(mesh);
                    if (index > -1) {
                        this.world.blocks.splice(index, 1);
                    }
                });
            }
        };
        pullAnimate();

        this.setCooldown('whiteholeCrown', 20000);
    }

    createWhitehole(position) {
        const geometry = new THREE.SphereGeometry(15, 32, 32);
        const material = new THREE.MeshBasicMaterial({
            color: 0xFFFFFF,
            transparent: true,
            opacity: 0.5,
            wireframe: true
        });
        const whitehole = new THREE.Mesh(geometry, material);
        whitehole.position.copy(position);
        whitehole.position.y += 10;

        this.scene.add(whitehole);

        // Animate
        let time = 0;
        const animate = () => {
            if (time < 3) {
                time += 0.016;
                whitehole.rotation.x += 0.05;
                whitehole.rotation.y += 0.05;
                whitehole.scale.setScalar(1 + Math.sin(time * 5) * 0.3);
                requestAnimationFrame(animate);
            } else {
                this.scene.remove(whitehole);
            }
        };
        animate();

        return whitehole;
    }

    createExplosion(position, radius) {
        // Create particle explosion
        const particleCount = 50;
        const particles = [];

        for (let i = 0; i < particleCount; i++) {
            const geometry = new THREE.BoxGeometry(0.5, 0.5, 0.5);
            const material = new THREE.MeshBasicMaterial({
                color: new THREE.Color().setHSL(Math.random(), 1, 0.5)
            });
            const particle = new THREE.Mesh(geometry, material);

            particle.position.copy(position);
            particle.velocity = new THREE.Vector3(
                (Math.random() - 0.5) * 20,
                (Math.random() - 0.5) * 20,
                (Math.random() - 0.5) * 20
            );

            this.scene.add(particle);
            particles.push(particle);
        }

        // Animate particles
        let explTime = 0;
        const explAnimate = () => {
            if (explTime < 2) {
                explTime += 0.016;

                particles.forEach(particle => {
                    particle.position.add(particle.velocity.clone().multiplyScalar(0.016));
                    particle.velocity.multiplyScalar(0.95);
                    particle.rotation.x += 0.1;
                    particle.rotation.y += 0.1;

                    if (particle.material.opacity > 0) {
                        particle.material.transparent = true;
                        particle.material.opacity -= 0.01;
                    }
                });

                requestAnimationFrame(explAnimate);
            } else {
                particles.forEach(particle => this.scene.remove(particle));
            }
        };
        explAnimate();
    }

    // Quick actions
    createPlatform() {
        // Create a platform in front of Alex
        const pos = this.alex.position.clone();
        pos.z += 10;
        pos.y -= 2;

        this.world.createPlatform(pos.x, pos.y, pos.z, 6, 1, 6, 0x9966FF);
        console.log('🟪 Platform created');
    }

    deleteBlocks() {
        // Delete blocks around Alex
        this.world.deleteBlocksInRadius(this.alex.position, 10);
    }

    recolorPixels() {
        // Cycle through colors
        const colors = [0xFF3366, 0x9966FF, 0x6600FF, 0x00FFFF, 0xFFD700];
        const randomColor = colors[Math.floor(Math.random() * colors.length)];

        this.world.recolorBlocksInRadius(this.alex.position, 15, randomColor);
    }

    // Cooldown system
    setCooldown(powerName, duration) {
        this.cooldowns[powerName] = Date.now() + duration;
    }

    isOnCooldown(powerName) {
        if (!this.cooldowns[powerName]) return false;
        return Date.now() < this.cooldowns[powerName];
    }

    update(delta) {
        // Update active effects
        this.effects.forEach(effect => {
            if (effect.rotation) {
                effect.rotation.y += delta;
            }
        });
    }
}
