import * as THREE from 'three';

export class BotManager {
    constructor(scene, alex) {
        this.scene = scene;
        this.alex = alex;
        this.bots = [];
        this.maxBots = 20;

        this.setupEventListeners();
    }

    setupEventListeners() {
        window.addEventListener('summon-bots', (event) => {
            this.summonBots(event.detail.position);
        });
    }

    summonBots(position) {
        const botsToSummon = 5;

        for (let i = 0; i < botsToSummon; i++) {
            if (this.bots.length >= this.maxBots) {
                // Remove oldest bot
                const oldBot = this.bots.shift();
                this.scene.remove(oldBot.group);
            }

            const bot = this.createBot(position, i);
            this.bots.push(bot);
        }

        console.log(`🤖 Summoned ${botsToSummon} pixel bots (Total: ${this.bots.length})`);
    }

    createBot(position, index) {
        const bot = {
            group: new THREE.Group(),
            velocity: new THREE.Vector3(),
            behavior: this.getRandomBehavior(),
            lifetime: 30, // seconds
            age: 0
        };

        // Create simple voxel bot
        const colors = [0xFF3366, 0x00FFFF, 0xFFD700, 0x66FF66, 0xFF9933];
        const color = colors[index % colors.length];

        // Body
        const bodyGeometry = new THREE.BoxGeometry(1.5, 2, 1.5);
        const bodyMaterial = new THREE.MeshLambertMaterial({ color });
        const body = new THREE.Mesh(bodyGeometry, bodyMaterial);
        body.castShadow = true;
        bot.group.add(body);

        // Head
        const headGeometry = new THREE.BoxGeometry(1.2, 1.2, 1.2);
        const headMaterial = new THREE.MeshLambertMaterial({ color: 0xFFFFFF });
        const head = new THREE.Mesh(headGeometry, headMaterial);
        head.position.y = 1.6;
        head.castShadow = true;
        bot.group.add(head);

        // Eyes
        const eyeGeometry = new THREE.BoxGeometry(0.3, 0.3, 0.1);
        const eyeMaterial = new THREE.MeshBasicMaterial({ color: 0x000000 });

        const eyeLeft = new THREE.Mesh(eyeGeometry, eyeMaterial);
        eyeLeft.position.set(-0.3, 1.6, 0.6);
        bot.group.add(eyeLeft);

        const eyeRight = new THREE.Mesh(eyeGeometry, eyeMaterial);
        eyeRight.position.set(0.3, 1.6, 0.6);
        bot.group.add(eyeRight);

        // Glow effect
        const glowGeometry = new THREE.SphereGeometry(1.5, 16, 16);
        const glowMaterial = new THREE.MeshBasicMaterial({
            color,
            transparent: true,
            opacity: 0.2,
            side: THREE.BackSide
        });
        const glow = new THREE.Mesh(glowGeometry, glowMaterial);
        bot.group.add(glow);
        bot.glow = glow;

        // Position around summoning location
        const angle = (index / 5) * Math.PI * 2;
        const radius = 5;
        bot.group.position.set(
            position.x + Math.cos(angle) * radius,
            position.y,
            position.z + Math.sin(angle) * radius
        );

        // Random initial velocity
        bot.velocity.set(
            (Math.random() - 0.5) * 2,
            Math.random() * 3,
            (Math.random() - 0.5) * 2
        );

        this.scene.add(bot.group);

        return bot;
    }

    getRandomBehavior() {
        const behaviors = ['orbit', 'patrol', 'follow', 'build'];
        return behaviors[Math.floor(Math.random() * behaviors.length)];
    }

    update(delta) {
        const botsToRemove = [];

        this.bots.forEach((bot, index) => {
            bot.age += delta;

            // Remove old bots
            if (bot.age >= bot.lifetime) {
                botsToRemove.push(index);
                this.fadeOutBot(bot);
                return;
            }

            // Update bot behavior
            switch (bot.behavior) {
                case 'orbit':
                    this.orbitBehavior(bot, delta);
                    break;
                case 'patrol':
                    this.patrolBehavior(bot, delta);
                    break;
                case 'follow':
                    this.followBehavior(bot, delta);
                    break;
                case 'build':
                    this.buildBehavior(bot, delta);
                    break;
            }

            // Apply physics
            bot.group.position.add(bot.velocity.clone().multiplyScalar(delta));

            // Simple ground collision
            if (bot.group.position.y < 0) {
                bot.group.position.y = 0;
                bot.velocity.y = Math.abs(bot.velocity.y) * 0.5;
            }

            // Damping
            bot.velocity.multiplyScalar(0.98);

            // Animations
            bot.group.rotation.y += delta * 2;
            if (bot.glow) {
                bot.glow.rotation.y -= delta;
                bot.glow.material.opacity = 0.2 + Math.sin(bot.age * 5) * 0.1;
            }
        });

        // Remove dead bots
        botsToRemove.reverse().forEach(index => {
            this.bots.splice(index, 1);
        });
    }

    orbitBehavior(bot, delta) {
        // Orbit around Alex
        const dirToAlex = new THREE.Vector3()
            .subVectors(this.alex.position, bot.group.position)
            .normalize();

        const perpendicular = new THREE.Vector3(-dirToAlex.z, 0, dirToAlex.x);
        bot.velocity.add(perpendicular.multiplyScalar(delta * 5));

        const distance = bot.group.position.distanceTo(this.alex.position);
        if (distance > 15) {
            bot.velocity.add(dirToAlex.multiplyScalar(delta * 3));
        } else if (distance < 8) {
            bot.velocity.add(dirToAlex.multiplyScalar(-delta * 3));
        }
    }

    patrolBehavior(bot, delta) {
        // Random walk
        if (Math.random() < 0.02) {
            bot.velocity.x += (Math.random() - 0.5) * 5;
            bot.velocity.z += (Math.random() - 0.5) * 5;
        }

        // Stay near Alex
        const distance = bot.group.position.distanceTo(this.alex.position);
        if (distance > 25) {
            const dirToAlex = new THREE.Vector3()
                .subVectors(this.alex.position, bot.group.position)
                .normalize();
            bot.velocity.add(dirToAlex.multiplyScalar(delta * 10));
        }
    }

    followBehavior(bot, delta) {
        // Follow Alex closely
        const dirToAlex = new THREE.Vector3()
            .subVectors(this.alex.position, bot.group.position)
            .normalize();

        const distance = bot.group.position.distanceTo(this.alex.position);
        const targetDistance = 8;

        if (distance > targetDistance + 2) {
            bot.velocity.add(dirToAlex.multiplyScalar(delta * 8));
        } else if (distance < targetDistance - 2) {
            bot.velocity.add(dirToAlex.multiplyScalar(-delta * 8));
        }

        // Small random offset
        bot.velocity.x += (Math.random() - 0.5) * 0.5;
        bot.velocity.z += (Math.random() - 0.5) * 0.5;
    }

    buildBehavior(bot, delta) {
        // Move to a location and "build" (create small blocks)
        if (Math.random() < 0.01) {
            this.botBuildBlock(bot);
        }

        // Slow movement
        bot.velocity.multiplyScalar(0.9);

        // Random direction occasionally
        if (Math.random() < 0.01) {
            bot.velocity.set(
                (Math.random() - 0.5) * 3,
                0,
                (Math.random() - 0.5) * 3
            );
        }
    }

    botBuildBlock(bot) {
        // Bot creates a small block
        const geometry = new THREE.BoxGeometry(1, 1, 1);
        const material = new THREE.MeshLambertMaterial({
            color: bot.glow.material.color
        });
        const block = new THREE.Mesh(geometry, material);

        block.position.copy(bot.group.position);
        block.position.y = 0.5;
        block.castShadow = true;
        block.receiveShadow = true;

        this.scene.add(block);

        // Animate block appearing
        block.scale.set(0, 0, 0);
        const scaleUp = () => {
            if (block.scale.x < 1) {
                block.scale.x += 0.1;
                block.scale.y += 0.1;
                block.scale.z += 0.1;
                requestAnimationFrame(scaleUp);
            }
        };
        scaleUp();

        // Remove block after a while
        setTimeout(() => {
            const fadeOut = () => {
                if (block.material.opacity > 0) {
                    block.material.transparent = true;
                    block.material.opacity -= 0.02;
                    requestAnimationFrame(fadeOut);
                } else {
                    this.scene.remove(block);
                }
            };
            fadeOut();
        }, 10000);
    }

    fadeOutBot(bot) {
        // Fade out animation
        const fadeOut = () => {
            bot.group.traverse((child) => {
                if (child.material) {
                    child.material.transparent = true;
                    if (child.material.opacity > 0) {
                        child.material.opacity -= 0.02;
                    }
                }
            });

            if (bot.group.children[0]?.material?.opacity > 0) {
                requestAnimationFrame(fadeOut);
            } else {
                this.scene.remove(bot.group);
            }
        };
        fadeOut();
    }

    fuseBotsIntoCompiled() {
        // Special ability: fuse multiple bots into a stronger form
        if (this.bots.length < 3) {
            console.log('Need at least 3 bots to fuse');
            return;
        }

        const botsToFuse = this.bots.splice(0, 3);

        // Remove the individual bots
        botsToFuse.forEach(bot => {
            this.scene.remove(bot.group);
        });

        // Create compiled bot
        const compiledBot = this.createCompiledBot(this.alex.position);
        this.bots.push(compiledBot);

        console.log('⚡ Bots fused into COMPILED FORM');
    }

    createCompiledBot(position) {
        const bot = {
            group: new THREE.Group(),
            velocity: new THREE.Vector3(),
            behavior: 'follow',
            lifetime: 60,
            age: 0,
            isCompiled: true
        };

        // Larger, more powerful appearance
        const bodyGeometry = new THREE.BoxGeometry(3, 4, 3);
        const bodyMaterial = new THREE.MeshLambertMaterial({
            color: 0x9966FF,
            emissive: 0x6600FF,
            emissiveIntensity: 0.3
        });
        const body = new THREE.Mesh(bodyGeometry, bodyMaterial);
        body.castShadow = true;
        bot.group.add(body);

        // Head
        const headGeometry = new THREE.BoxGeometry(2.5, 2.5, 2.5);
        const headMaterial = new THREE.MeshLambertMaterial({ color: 0xFFFFFF });
        const head = new THREE.Mesh(headGeometry, headMaterial);
        head.position.y = 3.2;
        head.castShadow = true;
        bot.group.add(head);

        // Glowing core
        const coreGeometry = new THREE.SphereGeometry(0.8, 16, 16);
        const coreMaterial = new THREE.MeshBasicMaterial({
            color: 0x00FFFF,
            emissive: 0x00FFFF
        });
        const core = new THREE.Mesh(coreGeometry, coreMaterial);
        core.position.y = 1;
        bot.group.add(core);
        bot.core = core;

        bot.group.position.copy(position);
        this.scene.add(bot.group);

        return bot;
    }
}
