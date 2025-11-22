import * as THREE from 'three';

export class World {
    constructor(scene) {
        this.scene = scene;
        this.blocks = [];
        this.structures = [];
        this.chunkSize = 16;
        this.worldSize = 64;
    }

    generate() {
        // Generate base voxel terrain
        this.generateTerrain();
        this.generateStartingStructures();
    }

    generateTerrain() {
        const grassMaterial = new THREE.MeshLambertMaterial({ color: 0x4CAF50 });
        const dirtMaterial = new THREE.MeshLambertMaterial({ color: 0x8B4513 });
        const stoneMaterial = new THREE.MeshLambertMaterial({ color: 0x808080 });

        // Create a voxel terrain
        const halfWorld = this.worldSize / 2;

        for (let x = -halfWorld; x < halfWorld; x += 2) {
            for (let z = -halfWorld; z < halfWorld; z += 2) {
                // Simple noise-like height variation
                const height = Math.floor(
                    Math.sin(x * 0.1) * Math.cos(z * 0.1) * 3 +
                    Math.sin(x * 0.05) * 2 +
                    Math.cos(z * 0.05) * 2
                );

                // Create blocks up to height
                for (let y = -5; y <= height; y += 2) {
                    let material;
                    if (y === height) {
                        material = grassMaterial;
                    } else if (y >= height - 2) {
                        material = dirtMaterial;
                    } else {
                        material = stoneMaterial;
                    }

                    const geometry = new THREE.BoxGeometry(2, 2, 2);
                    const block = new THREE.Mesh(geometry, material);
                    block.position.set(x, y, z);
                    block.castShadow = true;
                    block.receiveShadow = true;

                    this.scene.add(block);
                    this.blocks.push(block);
                }
            }
        }

        console.log(`🌍 Generated world with ${this.blocks.length} voxel blocks`);
    }

    generateStartingStructures() {
        // Create a starting platform for dramatic effect
        this.createPlatform(0, 8, 0, 8, 1, 8, 0x9966FF);

        // Add some floating pixel islands
        this.createPlatform(20, 12, 20, 6, 1, 6, 0x6600FF);
        this.createPlatform(-20, 15, -20, 6, 1, 6, 0x6600FF);

        // Create a demonstration tower
        this.createTower(15, 0, 15, 3, 20, 0x4DA6FF);

        // Generate Lica's Altar
        this.generateAltar();
    }

    generateAltar() {
        const x = 50;
        const z = 50;
        const y = 10;
        this.altarPosition = new THREE.Vector3(x, y + 5, z);

        // Base
        this.createPlatform(x, y, z, 12, 2, 12, 0x222222); // Dark base

        // Pillars
        this.createTower(x - 5, y, z - 5, 1, 8, 0x440044);
        this.createTower(x + 5, y, z - 5, 1, 8, 0x440044);
        this.createTower(x - 5, y, z + 5, 1, 8, 0x440044);
        this.createTower(x + 5, y, z + 5, 1, 8, 0x440044);

        // Central Pedestal
        this.createPlatform(x, y + 2, z, 4, 1, 4, 0x660066);

        console.log('⚡ Altar generated at', x, y, z);
    }

    createPlatform(x, y, z, width, height, depth, color) {
        const material = new THREE.MeshLambertMaterial({ color });
        const geometry = new THREE.BoxGeometry(width, height, depth);
        const platform = new THREE.Mesh(geometry, material);
        platform.position.set(x, y, z);
        platform.castShadow = true;
        platform.receiveShadow = true;

        this.scene.add(platform);
        this.structures.push(platform);

        // Add glow effect
        const edgesGeometry = new THREE.EdgesGeometry(geometry);
        const edgesMaterial = new THREE.LineBasicMaterial({
            color: 0xFFFFFF,
            transparent: true,
            opacity: 0.5
        });
        const edges = new THREE.LineSegments(edgesGeometry, edgesMaterial);
        platform.add(edges);

        return platform;
    }

    createTower(x, y, z, radius, height, color) {
        const material = new THREE.MeshLambertMaterial({ color });

        for (let i = 0; i < height; i += 2) {
            const geometry = new THREE.BoxGeometry(radius * 2, 2, radius * 2);
            const block = new THREE.Mesh(geometry, material);
            block.position.set(x, y + i, z);
            block.castShadow = true;
            block.receiveShadow = true;

            this.scene.add(block);
            this.structures.push(block);
        }
    }

    createCastle(x, y, z) {
        // Alex's Castle Drop ability - creates a full castle structure
        const castleMaterial = new THREE.MeshLambertMaterial({ color: 0x9966FF });
        const accentMaterial = new THREE.MeshLambertMaterial({ color: 0x6600FF });

        const castleGroup = new THREE.Group();

        // Foundation
        const foundation = new THREE.Mesh(
            new THREE.BoxGeometry(30, 3, 30),
            castleMaterial
        );
        foundation.position.set(0, 1.5, 0);
        foundation.castShadow = true;
        foundation.receiveShadow = true;
        castleGroup.add(foundation);

        // Walls
        const wallHeight = 15;
        const wallThickness = 2;

        // Front wall with gate
        const frontWallLeft = new THREE.Mesh(
            new THREE.BoxGeometry(10, wallHeight, wallThickness),
            castleMaterial
        );
        frontWallLeft.position.set(-10, wallHeight / 2 + 3, 15);
        frontWallLeft.castShadow = true;
        castleGroup.add(frontWallLeft);

        const frontWallRight = new THREE.Mesh(
            new THREE.BoxGeometry(10, wallHeight, wallThickness),
            castleMaterial
        );
        frontWallRight.position.set(10, wallHeight / 2 + 3, 15);
        frontWallRight.castShadow = true;
        castleGroup.add(frontWallRight);

        // Side walls
        const leftWall = new THREE.Mesh(
            new THREE.BoxGeometry(wallThickness, wallHeight, 30),
            castleMaterial
        );
        leftWall.position.set(-15, wallHeight / 2 + 3, 0);
        leftWall.castShadow = true;
        castleGroup.add(leftWall);

        const rightWall = new THREE.Mesh(
            new THREE.BoxGeometry(wallThickness, wallHeight, 30),
            castleMaterial
        );
        rightWall.position.set(15, wallHeight / 2 + 3, 0);
        rightWall.castShadow = true;
        castleGroup.add(rightWall);

        // Back wall
        const backWall = new THREE.Mesh(
            new THREE.BoxGeometry(30, wallHeight, wallThickness),
            castleMaterial
        );
        backWall.position.set(0, wallHeight / 2 + 3, -15);
        backWall.castShadow = true;
        castleGroup.add(backWall);

        // Corner towers
        const towerPositions = [
            [-15, 0, -15],
            [15, 0, -15],
            [-15, 0, 15],
            [15, 0, 15]
        ];

        towerPositions.forEach(([tx, ty, tz]) => {
            const tower = new THREE.Mesh(
                new THREE.CylinderGeometry(3, 3, 25, 8),
                accentMaterial
            );
            tower.position.set(tx, 15.5, tz);
            tower.castShadow = true;
            castleGroup.add(tower);

            // Tower top
            const towerTop = new THREE.Mesh(
                new THREE.ConeGeometry(4, 5, 8),
                new THREE.MeshLambertMaterial({ color: 0xFF3366 })
            );
            towerTop.position.set(tx, 30, tz);
            towerTop.castShadow = true;
            castleGroup.add(towerTop);
        });

        // Central keep
        const keep = new THREE.Mesh(
            new THREE.BoxGeometry(12, 20, 12),
            accentMaterial
        );
        keep.position.set(0, 13, 0);
        keep.castShadow = true;
        castleGroup.add(keep);

        const keepRoof = new THREE.Mesh(
            new THREE.ConeGeometry(9, 8, 4),
            new THREE.MeshLambertMaterial({ color: 0xFF3366 })
        );
        keepRoof.position.set(0, 27, 0);
        keepRoof.rotation.y = Math.PI / 4;
        keepRoof.castShadow = true;
        castleGroup.add(keepRoof);

        // Position the entire castle
        castleGroup.position.set(x, y, z);

        // Add with animation
        castleGroup.scale.set(0.1, 0.1, 0.1);
        this.scene.add(castleGroup);
        this.structures.push(castleGroup);

        // Animate the castle appearing
        const animateCastle = () => {
            if (castleGroup.scale.x < 1) {
                castleGroup.scale.x += 0.05;
                castleGroup.scale.y += 0.05;
                castleGroup.scale.z += 0.05;
                requestAnimationFrame(animateCastle);
            }
        };
        animateCastle();

        console.log('🏰 Castle dropped at position:', x, y, z);
        return castleGroup;
    }

    deleteBlocksInRadius(position, radius) {
        // Alex's delete blocks ability
        const blocksToRemove = [];

        this.blocks.forEach((block, index) => {
            const distance = block.position.distanceTo(position);
            if (distance <= radius) {
                blocksToRemove.push({ block, index });
            }
        });

        // Remove blocks with animation
        blocksToRemove.forEach(({ block, index }) => {
            // Fade out animation
            const fadeOut = () => {
                if (block.material.opacity > 0) {
                    block.material.transparent = true;
                    block.material.opacity -= 0.05;
                    requestAnimationFrame(fadeOut);
                } else {
                    this.scene.remove(block);
                    this.blocks.splice(index, 1);
                }
            };
            fadeOut();
        });

        console.log(`🗑️ Deleted ${blocksToRemove.length} blocks`);
    }

    recolorBlocksInRadius(position, radius, color) {
        // Alex's pixel recolor ability
        let recoloredCount = 0;

        this.blocks.forEach(block => {
            const distance = block.position.distanceTo(position);
            if (distance <= radius) {
                block.material = new THREE.MeshLambertMaterial({ color });
                recoloredCount++;
            }
        });

        this.structures.forEach(structure => {
            if (structure.position.distanceTo(position) <= radius) {
                if (structure.material) {
                    structure.material = new THREE.MeshLambertMaterial({ color });
                }
                recoloredCount++;
            }
        });

        console.log(`🎨 Recolored ${recoloredCount} voxels`);
    }

    update(delta) {
        // Animate structures if needed
    }
}
