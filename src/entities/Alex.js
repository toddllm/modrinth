import * as THREE from 'three';

export class Alex {
    constructor(scene) {
        this.scene = scene;
        this.group = new THREE.Group();
        this.position = this.group.position;
        this.velocity = new THREE.Vector3();
        this.speed = 10;
        this.jumpForce = 15;
        this.gravity = -30;
        this.isFlying = true; // King Mode: can fly
        this.canJump = false;

        this.createModel();
        this.scene.add(this.group);
    }

    createModel() {
        // Create Alex's voxel model based on the reference image

        // Materials
        const skinMaterial = new THREE.MeshLambertMaterial({ color: 0xFFCBA4 }); // Skin tone
        const purpleMaterial = new THREE.MeshLambertMaterial({ color: 0x9966FF }); // Purple hair
        const darkPurpleMaterial = new THREE.MeshLambertMaterial({ color: 0x6633CC }); // Dark purple
        const blueMaterial = new THREE.MeshLambertMaterial({ color: 0x4DA6FF }); // Blue hoodie
        const eyeMaterial = new THREE.MeshLambertMaterial({ color: 0x3366FF }); // Blue eyes
        const eyeWhiteMaterial = new THREE.MeshLambertMaterial({ color: 0xFFFFFF });
        const darkBlueMaterial = new THREE.MeshLambertMaterial({ color: 0x1A4D7A }); // Dark blue pants
        const whiteMaterial = new THREE.MeshLambertMaterial({ color: 0xFFFFFF }); // White accents
        const earringMaterial = new THREE.MeshLambertMaterial({ color: 0xFF3366 }); // Red/pink earring
        const blackMaterial = new THREE.MeshLambertMaterial({ color: 0x222222 }); // Black microphone

        // Create voxel helper function
        const createVoxel = (w, h, d, material) => {
            const geometry = new THREE.BoxGeometry(w, h, d);
            const mesh = new THREE.Mesh(geometry, material);
            mesh.castShadow = true;
            mesh.receiveShadow = true;
            return mesh;
        };

        // Head (8x8x8 voxel)
        const head = createVoxel(4, 4, 4, skinMaterial);
        head.position.y = 8;
        this.group.add(head);

        // Purple hair - big slanted bang
        const hairMain = createVoxel(4.2, 3, 4.2, purpleMaterial);
        hairMain.position.set(0, 10, 0);
        this.group.add(hairMain);

        // Front bang (slanted)
        const frontBang = createVoxel(2.5, 1.5, 1, purpleMaterial);
        frontBang.position.set(0.5, 9.5, 2.3);
        frontBang.rotation.z = -0.2;
        this.group.add(frontBang);

        // Small center bang
        const centerBang = createVoxel(1, 1.5, 1, purpleMaterial);
        centerBang.position.set(-0.5, 9, 2.3);
        this.group.add(centerBang);

        // Hair back pieces
        const hairBack1 = createVoxel(1.5, 2, 1, purpleMaterial);
        hairBack1.position.set(-1.5, 9, -1.5);
        this.group.add(hairBack1);

        const hairBack2 = createVoxel(1.5, 2, 1, purpleMaterial);
        hairBack2.position.set(1.5, 9, -1.5);
        this.group.add(hairBack2);

        // Thick purple eyebrows (worried/sad angle)
        const eyebrowLeft = createVoxel(1.2, 0.3, 0.3, darkPurpleMaterial);
        eyebrowLeft.position.set(-0.8, 8.8, 1.9);
        eyebrowLeft.rotation.z = 0.15;
        this.group.add(eyebrowLeft);

        const eyebrowRight = createVoxel(1.2, 0.3, 0.3, darkPurpleMaterial);
        eyebrowRight.position.set(0.8, 8.8, 1.9);
        eyebrowRight.rotation.z = -0.15;
        this.group.add(eyebrowRight);

        // Blue rectangular eyes with tired lids
        const eyeWhiteLeft = createVoxel(0.8, 1, 0.2, eyeWhiteMaterial);
        eyeWhiteLeft.position.set(-0.8, 8.2, 2);
        this.group.add(eyeWhiteLeft);

        const eyeWhiteRight = createVoxel(0.8, 1, 0.2, eyeWhiteMaterial);
        eyeWhiteRight.position.set(0.8, 8.2, 2);
        this.group.add(eyeWhiteRight);

        const eyeLeft = createVoxel(0.6, 0.7, 0.3, eyeMaterial);
        eyeLeft.position.set(-0.8, 8.1, 2.1);
        this.group.add(eyeLeft);

        const eyeRight = createVoxel(0.6, 0.7, 0.3, eyeMaterial);
        eyeRight.position.set(0.8, 8.1, 2.1);
        this.group.add(eyeRight);

        // Tired eyelids
        const eyelidLeft = createVoxel(0.9, 0.3, 0.2, skinMaterial);
        eyelidLeft.position.set(-0.8, 8.6, 2);
        this.group.add(eyelidLeft);

        const eyelidRight = createVoxel(0.9, 0.3, 0.2, skinMaterial);
        eyelidRight.position.set(0.8, 8.6, 2);
        this.group.add(eyelidRight);

        // Blue hoodie body
        const body = createVoxel(4, 6, 2, blueMaterial);
        body.position.y = 3.5;
        this.group.add(body);

        // White drawstrings
        const drawstring1 = createVoxel(0.2, 1.5, 0.3, whiteMaterial);
        drawstring1.position.set(-0.3, 5.5, 1.2);
        this.group.add(drawstring1);

        const drawstring2 = createVoxel(0.2, 1.5, 0.3, whiteMaterial);
        drawstring2.position.set(0.3, 5.5, 1.2);
        this.group.add(drawstring2);

        // Arms (blue hoodie sleeves)
        const armLeft = createVoxel(1.5, 5, 1.5, blueMaterial);
        armLeft.position.set(-2.75, 4, 0);
        this.group.add(armLeft);

        const armRight = createVoxel(1.5, 5, 1.5, blueMaterial);
        armRight.position.set(2.75, 4, 0);
        this.group.add(armRight);

        // Hands
        const handLeft = createVoxel(1.5, 1.5, 1.5, skinMaterial);
        handLeft.position.set(-2.75, 1, 0);
        this.group.add(handLeft);

        this.rightHand = createVoxel(1.5, 1.5, 1.5, skinMaterial);
        this.rightHand.position.set(2.75, 1, 0);
        this.group.add(this.rightHand);

        // Dark blue pants
        const legLeft = createVoxel(1.8, 5, 1.8, darkBlueMaterial);
        legLeft.position.set(-1, -2, 0);
        this.group.add(legLeft);

        const legRight = createVoxel(1.8, 5, 1.8, darkBlueMaterial);
        legRight.position.set(1, -2, 0);
        this.group.add(legRight);

        // Blue shoes with white soles
        const shoeLeft = createVoxel(1.8, 1, 2.5, blueMaterial);
        shoeLeft.position.set(-1, -5, 0.3);
        this.group.add(shoeLeft);

        const shoeRight = createVoxel(1.8, 1, 2.5, blueMaterial);
        shoeRight.position.set(1, -5, 0.3);
        this.group.add(shoeRight);

        // White soles
        const soleLeft = createVoxel(1.8, 0.3, 2.5, whiteMaterial);
        soleLeft.position.set(-1, -5.5, 0.3);
        this.group.add(soleLeft);

        const soleRight = createVoxel(1.8, 0.3, 2.5, whiteMaterial);
        soleRight.position.set(1, -5.5, 0.3);
        this.group.add(soleRight);

        // Red/pink square earring (left ear)
        const earring = createVoxel(0.5, 0.5, 0.5, earringMaterial);
        earring.position.set(-2.3, 8, 0);
        this.group.add(earring);

        // Black voxel microphone (signature item)
        this.microphone = new THREE.Group();

        const micHandle = createVoxel(0.5, 3, 0.5, blackMaterial);
        micHandle.position.set(0, 0, 0);
        this.microphone.add(micHandle);

        const micHead = createVoxel(1, 1.5, 1, blackMaterial);
        micHead.position.set(0, 2, 0);
        this.microphone.add(micHead);

        const micGrill = createVoxel(0.9, 1.3, 0.9, new THREE.MeshLambertMaterial({
            color: 0x444444,
            wireframe: false
        }));
        micGrill.position.set(0, 2, 0);
        this.microphone.add(micGrill);

        this.microphone.position.set(3.5, 2, 1);
        this.microphone.rotation.z = 0.3;
        this.group.add(this.microphone);

        // Add glow effect for King Mode
        const glowGeometry = new THREE.SphereGeometry(6, 16, 16);
        const glowMaterial = new THREE.MeshBasicMaterial({
            color: 0x9966FF,
            transparent: true,
            opacity: 0.1,
            side: THREE.BackSide
        });
        this.glow = new THREE.Mesh(glowGeometry, glowMaterial);
        this.glow.position.y = 3;
        this.group.add(this.glow);

        // Store for animations
        this.animationTime = 0;
        this.head = head;
        this.body = body;
    }

    update(delta) {
        this.animationTime += delta;

        // Idle animation - slight bobbing
        this.group.position.y += Math.sin(this.animationTime * 2) * 0.01;

        // Glow pulse effect
        if (this.glow) {
            this.glow.material.opacity = 0.1 + Math.sin(this.animationTime * 3) * 0.05;
            this.glow.rotation.y += delta * 0.5;
        }

        // Microphone subtle movement
        if (this.microphone) {
            this.microphone.rotation.z = 0.3 + Math.sin(this.animationTime * 2) * 0.1;
        }

        // Apply gravity if not flying
        if (!this.isFlying && this.position.y > 0) {
            this.velocity.y += this.gravity * delta;
        }

        // Apply velocity
        this.position.x += this.velocity.x * delta;
        this.position.y += this.velocity.y * delta;
        this.position.z += this.velocity.z * delta;

        // Ground collision (simple)
        if (this.position.y < 0) {
            this.position.y = 0;
            this.velocity.y = 0;
            this.canJump = true;
        }

        // Damping
        this.velocity.x *= 0.9;
        this.velocity.z *= 0.9;
        if (this.isFlying) {
            this.velocity.y *= 0.9;
        }
    }

    move(direction) {
        const moveSpeed = this.speed;

        if (direction.x !== 0) {
            this.velocity.x = direction.x * moveSpeed;
        }
        if (direction.z !== 0) {
            this.velocity.z = direction.z * moveSpeed;
        }
        if (this.isFlying && direction.y !== 0) {
            this.velocity.y = direction.y * moveSpeed;
        }
    }

    jump() {
        if (this.canJump || this.isFlying) {
            this.velocity.y = this.jumpForce;
            this.canJump = false;
        }
    }

    activatePower(powerName) {
        console.log(`⚡ Alex activates: ${powerName}`);

        // Visual feedback
        if (this.glow) {
            this.glow.material.opacity = 0.3;
            setTimeout(() => {
                if (this.glow) this.glow.material.opacity = 0.1;
            }, 500);
        }
    }
}
