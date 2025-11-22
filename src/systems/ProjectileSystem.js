import * as THREE from 'three';

export class ProjectileSystem {
    constructor(scene) {
        this.scene = scene;
        this.projectiles = [];
        this.fangs = [];
    }

    createLightning(start, end) {
        const points = [];
        const segments = 10;
        const jaggedness = 0.5;

        points.push(start);
        for (let i = 1; i < segments; i++) {
            const t = i / segments;
            const point = new THREE.Vector3().lerpVectors(start, end, t);
            point.x += (Math.random() - 0.5) * jaggedness;
            point.y += (Math.random() - 0.5) * jaggedness;
            point.z += (Math.random() - 0.5) * jaggedness;
            points.push(point);
        }
        points.push(end);

        const geometry = new THREE.BufferGeometry().setFromPoints(points);
        const material = new THREE.LineBasicMaterial({ color: 0x00FFFF });
        const line = new THREE.Line(geometry, material);
        this.scene.add(line);

        // Remove after short duration
        setTimeout(() => {
            this.scene.remove(line);
            geometry.dispose();
            material.dispose();
        }, 100);
    }

    createHeartProjectile(origin, target) {
        const geometry = new THREE.SphereGeometry(0.5, 8, 8); // Simple heart approx
        const material = new THREE.MeshBasicMaterial({ color: 0xFF0000 });
        const mesh = new THREE.Mesh(geometry, material);
        mesh.position.copy(origin);

        const velocity = target.clone().sub(origin).normalize().multiplyScalar(20); // Speed 20

        const projectile = {
            mesh,
            velocity,
            life: 5.0
        };

        this.scene.add(mesh);
        this.projectiles.push(projectile);
    }

    createEvokerFang(position) {
        // Simple fang representation (cone)
        const geometry = new THREE.ConeGeometry(0.5, 2, 4);
        const material = new THREE.MeshLambertMaterial({ color: 0x888888 });
        const fang = new THREE.Mesh(geometry, material);
        fang.position.copy(position);
        fang.position.y = 0; // Ground level

        this.scene.add(fang);

        // Animation: Rise and snap
        let time = 0;
        const animateFang = () => {
            time += 0.1;
            if (time < 1) {
                fang.position.y = time * 2; // Rise
            } else if (time < 1.5) {
                fang.scale.x = 0.5; // Snap close (visual)
            } else {
                this.scene.remove(fang);
                return; // End
            }
            requestAnimationFrame(animateFang);
        };
        animateFang();
    }

    update(delta) {
        // Update projectiles
        for (let i = this.projectiles.length - 1; i >= 0; i--) {
            const p = this.projectiles[i];
            p.life -= delta;

            p.mesh.position.add(p.velocity.clone().multiplyScalar(delta));

            if (p.life <= 0) {
                this.scene.remove(p.mesh);
                this.projectiles.splice(i, 1);
            }
        }
    }
}
