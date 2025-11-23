package com.mirdagames.licamod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.FlyingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;

public class LicaEntity extends FlyingEntity {

    private int spawnTimer = 200; // 10 seconds cinematic entrance

    // TIME-BASED // STAGE SYSTEM (based on age, not health)
    private int currentStage = 1;
    private boolean hasTriggeredStage2 = false;
    private boolean hasTriggeredStage3 = false;
    private int kingdomBuildTimer = 0;

    // Ceremony animation
    private int ceremonyPhase = 0;
    private int ceremonyTick = 0;

    // CHICKEN RIDING SYSTEM
    private int chickenRideChance = 1; // Starts at 1%, increases 1% per second
    private boolean isRidingChicken = false;

    // OMEGA INHALE SYSTEM
    private int omegaInhaleChance = 1; // Starts at 1%, increases 1% per second

    // NEUTRAL-HOSTILE BEHAVIOR
    private boolean hasBeenProvoked = false;

    // THE WHEEL OF LICA - Mystical cycle controlling actions and culture
    private int wheelPosition = 0; // 0-7 representing 8 aspects
    private int wheelRotationTimer = 0;
    private boolean isHoldingTrident = false;

    // SANDSTORM ULTIMATE SYSTEM
    private boolean sandstormActive = false;
    private int sandstormIntensity = 0; // 0-100
    private int sandstormRadius = 0; // Expands over time
    private int sandstormDuration = 0;
    private int particleSpawnCount = 0;

    // PLAYER ARMY SYSTEM
    private java.util.Set<java.util.UUID> armyPlayers = new java.util.HashSet<>();

    // ADVANCED AI - Track what entities belong to Lica
    private java.util.Set<java.util.UUID> ownedEntities = new java.util.HashSet<>();

    public LicaEntity(EntityType<? extends FlyingEntity> entityType, World world) {
        super(entityType, world);
        this.setPersistent(); // Ensure persistence
        this.setGlowing(true); // Always visible through walls
    }

    public static DefaultAttributeContainer.Builder createLicaAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 1000.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.5)
                .add(EntityAttributes.GENERIC_FLYING_SPEED, 0.8)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 15.0);
    }

    private int experience = 0;

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
        // Removed pathfinding goals incompatible with FlyingEntity
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 32.0F)); // Increased range
        this.goalSelector.add(5, new LookAroundGoal(this));

        // Prioritize Mobs over Players
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, MobEntity.class, true));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public boolean onKilledOther(net.minecraft.server.world.ServerWorld world, LivingEntity other) {
        // Gain XP on kill
        if (other instanceof MobEntity) {
            this.experience++;
            // Visual feedback for leveling up
            world.spawnParticles(net.minecraft.particle.ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 2,
                    this.getZ(), 10, 0.5, 0.5, 0.5, 0.1);
            if (this.random.nextInt(3) == 0) {
                String[] lines = {
                        "The dreams fade. I return to this realm once more.",
                        "If the eons have taught me anything, it is patience.",
                        "I dreamed of this awakening for a thousand years.",
                        "The visions spoke of your arrival."
                };
                speak(lines[this.random.nextInt(lines.length)]);
            }
        }
        return super.onKilledOther(world, other);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            // AWAKENING CEREMONY
            if (spawnTimer > 0) {
                spawnTimer--;

                // Phase 1: Darkness Deepens (200-140) - Lying in State
                if (spawnTimer > 140) {
                    if (spawnTimer % 10 == 0) {
                        // Spawn darkness/smoke particles
                        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                                net.minecraft.particle.ParticleTypes.LARGE_SMOKE,
                                this.getX(), this.getY() + 1, this.getZ(),
                                5, 1, 1, 1, 0.01);
                        // Eerie sounds and LIGHTNING around altar
                        this.getWorld().playSound(null, this.getBlockPos(),
                                net.minecraft.sound.SoundEvents.ENTITY_WITHER_AMBIENT,
                                net.minecraft.sound.SoundCategory.HOSTILE, 0.5f, 0.5f);

                        // Lightning strikes around altar (ominous)
                        if (spawnTimer % 30 == 0) {
                            double angle = this.random.nextDouble() * Math.PI * 2;
                            double distance = 15 + this.random.nextDouble() * 10;
                            double lx = this.getX() + Math.cos(angle) * distance;
                            double lz = this.getZ() + Math.sin(angle) * distance;
                            net.minecraft.entity.LightningEntity lightning = net.minecraft.entity.EntityType.LIGHTNING_BOLT
                                    .create(this.getWorld());
                            if (lightning != null) {
                                lightning.refreshPositionAndAngles(lx, this.getY(), lz, 0, 0);
                                this.getWorld().spawnEntity(lightning);
                            }
                        }
                    }
                }

                // Phase 2: Lid Sliding (140-100) with SPECTRAL HANDS
                if (spawnTimer <= 140 && spawnTimer > 100) {
                    if (spawnTimer % 10 == 0) {
                        net.minecraft.util.math.BlockPos headPos = this.getBlockPos().up(2);
                        int step = (140 - spawnTimer) / 10;
                        net.minecraft.util.math.BlockPos targetBlock = headPos.add(0, 0, step - 1);
                        this.getWorld().breakBlock(targetBlock, false);
                        this.getWorld().playSound(null, this.getBlockPos(),
                                net.minecraft.sound.SoundEvents.BLOCK_GRINDSTONE_USE,
                                net.minecraft.sound.SoundCategory.BLOCKS, 1.0f, 0.5f);
                        // Soul particles
                        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                                net.minecraft.particle.ParticleTypes.SOUL,
                                this.getX(), this.getY() + 2, this.getZ(),
                                3, 0.5, 0.5, 0.5, 0.02);

                        // Spawn SPECTRAL HANDS (Vex entities) grabbing at altar
                        if (spawnTimer == 140 || spawnTimer == 120 || spawnTimer == 110) {
                            for (int i = 0; i < 3; i++) {
                                double angle = (i * Math.PI * 2) / 3;
                                double radius = 3;
                                double hx = this.getX() + Math.cos(angle) * radius;
                                double hz = this.getZ() + Math.sin(angle) * radius;

                                net.minecraft.entity.mob.VexEntity hand = net.minecraft.entity.EntityType.VEX
                                        .create(this.getWorld());
                                if (hand != null) {
                                    hand.refreshPositionAndAngles(hx, this.getY() + 1, hz, 0, 0);
                                    hand.setCustomName(net.minecraft.text.Text.of("§8Spectral Hand"));
                                    hand.setLifeTicks(100); // Despawn after 5 seconds
                                    hand.setTarget(null); // Non-aggressive
                                    this.getWorld().spawnEntity(hand);
                                }
                            }
                        }
                    }
                }

                // Phase 3: Rising with Light (100-50)
                if (spawnTimer <= 100 && spawnTimer > 50) {
                    this.setVelocity(0, 0.05, 0);
                    this.velocityModified = true;
                    if (spawnTimer % 5 == 0) {
                        // Increasing light particles
                        int particleCount = (100 - spawnTimer) / 5; // More as she rises
                        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                                net.minecraft.particle.ParticleTypes.END_ROD,
                                this.getX(), this.getY() + 1, this.getZ(),
                                particleCount, 1, 1, 1, 0.05);
                    }
                    if (spawnTimer % 20 == 0) {
                        this.getWorld().playSound(null, this.getBlockPos(),
                                net.minecraft.sound.SoundEvents.BLOCK_BEACON_AMBIENT,
                                net.minecraft.sound.SoundCategory.HOSTILE, 1.0f, 0.5f);
                    }
                }

                // Phase 4: LIGHT EXPLOSION (50-0)
                if (spawnTimer <= 50 && spawnTimer > 0) {
                    if (spawnTimer % 2 == 0) {
                        // Mass spawn light particles
                        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                                net.minecraft.particle.ParticleTypes.GLOW,
                                this.getX(), this.getY() + 1, this.getZ(),
                                20, 5, 5, 5, 0.2);
                        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                                net.minecraft.particle.ParticleTypes.END_ROD,
                                this.getX(), this.getY() + 1, this.getZ(),
                                10, 3, 3, 3, 0.1);
                    }
                }

                // Final emergence
                if (spawnTimer == 10) {
                    // Massive light explosion
                    this.getWorld().playSound(null, this.getBlockPos(),
                            net.minecraft.sound.SoundEvents.BLOCK_BEACON_POWER_SELECT,
                            net.minecraft.sound.SoundCategory.HOSTILE, 3.0f, 1.0f);
                    this.getWorld().playSound(null, this.getBlockPos(),
                            net.minecraft.sound.SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE,
                            net.minecraft.sound.SoundCategory.HOSTILE, 2.0f, 1.5f);
                    // Particle burst
                    ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                            net.minecraft.particle.ParticleTypes.FLASH,
                            this.getX(), this.getY() + 1, this.getZ(),
                            100, 10, 10, 10, 0.3);
                }

                // Intro Dialogue
                if (spawnTimer == 1) {
                    String[] lines = {
                            "I have walked through ages in my slumber.",
                            "If you disturb my rest, you shall know my wrath.",
                            "The dreams showed me empires rise and fall.",
                            "If millennia of dreams prepared me for anything, it was this."
                    };
                    speak(lines[this.random.nextInt(lines.length)]);
                }
                return;
            }

            // Periodic Sound (Locator)
            if (this.age % 100 == 0) {
                this.getWorld().playSound(null, this.getBlockPos(),
                        net.minecraft.sound.SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                        net.minecraft.sound.SoundCategory.HOSTILE, 1.0f, 1.0f);
            }

            // STAGE SYSTEM: Check health and trigger stage transitions
            updateStage();

            // EPIC SANDSTORM ULTIMATE: Trigger at 8 minutes
            if (this.age == 9600 && !sandstormActive) {
                activateSandstorm();
            }

            // Update active sandstorm
            if (sandstormActive) {
                updateSandstorm();
            }

            // THE WHEEL OF LICA: Mystical rotation through cultural aspects
            rotateTheWheel();

            // CONSTANT CONQUEST: Always terraform and summon, stage-modified
            performConquest();

            // CONSTANT MOTION: Bobbing and Weaving
            double time = this.age * 0.1;
            double bob = Math.sin(time) * 0.05;
            this.addVelocity(0, bob, 0);
            this.velocityModified = true;

            // Strict Targeting Logic with ARMY SYSTEM
            // DEBUG: Log current targeting state
            LivingEntity currentTarget = this.getTarget();
            if (this.age % 100 == 0 && currentTarget != null) {
                System.out.println("Lica's current target: " + currentTarget.getName().getString() + " at distance "
                        + this.distanceTo(currentTarget));
            }

            // ARMY MANAGEMENT: Find nearest non-army player
            // ALWAYS AGGRESSIVE - constant combat, no idle time
            net.minecraft.entity.player.PlayerEntity nearestPlayer = null;
            double closestDist = Double.MAX_VALUE;
            float healthPercent = this.getHealth() / this.getMaxHealth();

            // ALWAYS seek players (no provoked check)
            for (net.minecraft.entity.player.PlayerEntity player : this.getWorld().getPlayers()) {
                if (player.isCreative() || player.isSpectator())
                    continue;

                // Skip army players UNLESS we're low on health (need healing)
                if (armyPlayers.contains(player.getUuid()) && healthPercent > 0.3f) {
                    continue;
                }

                double dist = this.distanceTo(player);
                if (dist < closestDist && dist < 200.0) { // Increased range to 200
                    closestDist = dist;
                    nearestPlayer = player;
                }
            }

            // If no player found, FORCE COMBAT by spawning hostile mobs nearby
            if (nearestPlayer == null && this.age % 200 == 0) {
                // Spawn zombie to attack
                net.minecraft.entity.mob.ZombieEntity zombie = net.minecraft.entity.EntityType.ZOMBIE
                        .create(this.getWorld());
                if (zombie != null) {
                    double angle = this.random.nextDouble() * Math.PI * 2;
                    double spawnDist = 15;
                    zombie.refreshPositionAndAngles(
                            this.getX() + Math.cos(angle) * spawnDist,
                            this.getY(),
                            this.getZ() + Math.sin(angle) * spawnDist, 0, 0);
                    this.getWorld().spawnEntity(zombie);
                    speak("Come forth and test me!");
                    System.out.println("Lica spawned hostile mob - no idle time!");
                }
            }

            // RECRUITMENT PRIORITY: Try to recruit if army is small (REDUCED - combat
            // priority)
            if (nearestPlayer != null && !armyPlayers.contains(nearestPlayer.getUuid())) {
                int armySize = armyPlayers.size();
                int recruitChance = armySize == 0 ? 10 : (armySize < 3 ? 5 : 1); // Much lower - prioritize combat

                if (this.random.nextInt(100) < recruitChance) {
                    useRecruitAbility(nearestPlayer);
                    return; // Don't attack this tick
                }
            }

            if (nearestPlayer != null) {
                if (currentTarget != nearestPlayer) {
                    System.out.println("Lica switching to PLAYER: " + nearestPlayer.getName().getString());
                    if (armyPlayers.contains(nearestPlayer.getUuid())) {
                        speak("Forgive me, thrall. I need your life force.");
                    } else {
                        speak("The visions in my dreams foretold of you, " + nearestPlayer.getName().getString()
                                + ". Let us see if you are worthy.");
                    }
                    this.getWorld().playSound(null, this.getBlockPos(),
                            net.minecraft.sound.SoundEvents.ENTITY_WITHER_AMBIENT,
                            net.minecraft.sound.SoundCategory.HOSTILE, 1.0f, 1.0f);
                    teleportToTarget(nearestPlayer);
                }
                this.setTarget(nearestPlayer);
            }

            // If NO player found, attack hostile mobs or wait
            if (nearestPlayer == null) {
                // PRIORITY 2: Target ANY nearby hostile mob (but NOT owned entities)
                double defenseRange = 20.0; // Increased range
                java.util.List<net.minecraft.entity.mob.HostileEntity> closeMobs = this.getWorld()
                        .getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class,
                                this.getBoundingBox().expand(defenseRange),
                                e -> e.isAlive()
                                        && !ownedEntities.contains(e.getUuid()) // SMARTER: Don't attack owned entities
                                        && !e.getName().getString().contains("Guardian")); // Don't attack guardians

                if (!closeMobs.isEmpty()) {
                    System.out.println("Lica targeting hostile mob: " + closeMobs.get(0).getName().getString());
                    this.setTarget(closeMobs.get(0));
                } else {
                    // Spawn more enemies if truly nothing to fight
                    if (this.age % 100 == 0 && currentTarget == null) {
                        System.out.println("Lica has NO target - forcing enemy spawn!");
                        net.minecraft.entity.mob.ZombieEntity zombie = net.minecraft.entity.EntityType.ZOMBIE
                                .create(this.getWorld());
                        if (zombie != null) {
                            zombie.refreshPositionAndAngles(this.getX() + 10, this.getY(), this.getZ(), 0, 0);
                            this.getWorld().spawnEntity(zombie);
                        }
                    }
                }
            }

            LivingEntity target = this.getTarget();
            if (target != null) {
                this.lookAtEntity(target, 30.0F, 30.0F);

                // Safety Teleport
                if (this.distanceTo(target) > 32.0) {
                    teleportToTarget(target);
                } else if (this.distanceTo(target) > 10.0) {
                    teleportRandomly();
                }

                if (this.canSee(target)) {
                    // FORK STRATEGY: Prioritize multi-target AOE attacks
                    int rand = this.random.nextInt(100);

                    // OMEGA INHALE - Increasing chance (starts at 1%, increases 1%/second)
                    if (rand < omegaInhaleChance) {
                        useOmegaInhale();
                        omegaInhaleChance = 1; // Reset after use
                    } else if (rand < 17) {
                        // Zenner Ultimate - multi-target fang patterns
                        useZennerUltimate(target);
                    } else if (rand < 27) {
                        // Fang Rain - scattered AOE
                        useMeteorShower(target);
                    } else if (rand < 34) {
                        // Lightning - AOE around self
                        useLightningAbility(target);
                    } else if (rand < 40) {
                        // Inhale - pulls multiple enemies
                        useInhaleAbility(target);
                    } else if (rand < 47) {
                        // Heart - single target lifesteal
                        useHeartAbility(target);
                    } else if (rand < 48) {
                        // Cage - trap player (VERY RARE)
                        useCageAbility(target);
                    } else if (rand < 57) {
                        teleportRandomly();
                    }
                }
            }
        }
    }

    private void useMeteorShower(LivingEntity target) {
        // Rain evoker fangs from the sky in a scattered pattern
        speak("I dreamed of this pattern for centuries.");
        for (int i = 0; i < 8; i++) {
            double offsetX = (this.random.nextDouble() - 0.5) * 8.0;
            double offsetZ = (this.random.nextDouble() - 0.5) * 8.0;
            double x = target.getX() + offsetX;
            double z = target.getZ() + offsetZ;

            // Find ground level
            net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos((int) x, (int) target.getY(),
                    (int) z);
            for (int dy = 5; dy >= -5; dy--) {
                net.minecraft.util.math.BlockPos checkPos = pos.add(0, dy, 0);
                if (this.getWorld().getBlockState(checkPos).isSolidBlock(this.getWorld(), checkPos)) {
                    net.minecraft.entity.mob.EvokerFangsEntity fang = new net.minecraft.entity.mob.EvokerFangsEntity(
                            this.getWorld(), x, checkPos.getY() + 1, z, 0, i * 2, this);
                    this.getWorld().spawnEntity(fang);
                    break;
                }
            }
        }
    }

    private void useCageAbility(LivingEntity target) {
        // CHANCE-BASED CAGING: 10% for players, 90% for mobs
        boolean isPlayer = target instanceof net.minecraft.entity.player.PlayerEntity;
        int cageChance = isPlayer ? 10 : 90;

        if (this.random.nextInt(100) >= cageChance) {
            return; // Skip caging this time
        }

        // Trap in breakable cage (stone brick for easy escape)
        speak(isPlayer ? "In my dreams, I saw your cage." : "Another subject for the collection.");
        net.minecraft.util.math.BlockPos pos = target.getBlockPos();

        // Floor - Stone Brick (breakable)
        this.getWorld().setBlockState(pos.down(), net.minecraft.block.Blocks.STONE_BRICKS.getDefaultState());
        // Roof - Stone Brick (breakable)
        this.getWorld().setBlockState(pos.up(3), net.minecraft.block.Blocks.STONE_BRICKS.getDefaultState());

        // Bars - Iron Bars
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0)
                    continue;
                for (int y = 0; y < 3; y++) {
                    this.getWorld().setBlockState(pos.add(i, y, j),
                            net.minecraft.block.Blocks.IRON_BARS.getDefaultState());
                }
            }
        }
        this.getWorld().playSound(null, pos, net.minecraft.sound.SoundEvents.BLOCK_ANVIL_LAND,
                net.minecraft.sound.SoundCategory.HOSTILE, 1.0f, 1.0f);
    }

    @Override
    public boolean isDisallowedInPeaceful() {
        return false; // Allow in Peaceful mode!
    }

    @Override
    public void checkDespawn() {
        // Do nothing. Prevent standard despawn logic.
    }

    @Override
    public void remove(RemovalReason reason) {
        System.out.println("LicaEntity removed! Reason: " + reason);
        super.remove(reason);
    }

    @Override
    public boolean damage(net.minecraft.entity.damage.DamageSource source, float amount) {
        // STRICT IMMUNITY: Player Melee ONLY

        // 1. Block Environmental / Indirect Damage
        if (source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_EXPLOSION) ||
                source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FIRE) ||
                source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FALL) ||
                source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_DROWNING) ||
                source.isOf(net.minecraft.entity.damage.DamageTypes.IN_WALL) ||
                source.isOf(net.minecraft.entity.damage.DamageTypes.MAGIC) ||
                source.isOf(net.minecraft.entity.damage.DamageTypes.LAVA) ||
                source.isOf(net.minecraft.entity.damage.DamageTypes.CACTUS) ||
                source.isOf(net.minecraft.entity.damage.DamageTypes.SWEET_BERRY_BUSH)) {
            return false;
        }

        // 2. Check Attacker
        net.minecraft.entity.Entity attacker = source.getAttacker();
        if (attacker instanceof PlayerEntity) {
            // NEUTRAL-HOSTILE: Become aggressive when attacked
            if (!hasBeenProvoked) {
                hasBeenProvoked = true;
                speak("You have awakened my wrath. Now all will face judgment!");
                System.out.println("Lica has been PROVOKED! Now targeting all players.");
            }

            // Set attacker as target
            this.setTarget((PlayerEntity) attacker);

            // 3. Block Projectiles (Arrows, Tridents, etc.) - Melee Only!
            if (source.getSource() instanceof net.minecraft.entity.projectile.ProjectileEntity) {
                return false;
            }
            return super.damage(source, amount);
        } else if (attacker instanceof MobEntity) {
            // PANIC / REVENGE MECHANIC
            // If hit by a mob, get angry and destroy it
            MobEntity mobAttacker = (MobEntity) attacker;
            this.setTarget(mobAttacker);

            String[] lines = {
                    "You dare strike one who has lived through ages?",
                    "If pain could touch me, I forgot it long ago.",
                    "My dreams were darker than your worst nightmares.",
                    "Time has made me patient with fools."
            };
            speak(lines[this.random.nextInt(lines.length)]);

            // Buffs
            this.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                    net.minecraft.entity.effect.StatusEffects.STRENGTH, 100, 4));
            this.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                    net.minecraft.entity.effect.StatusEffects.SPEED, 100, 4));

            // Retaliate immediately
            teleportToTarget(mobAttacker);
            triggerStormAttack(); // Boom

            return super.damage(source, amount); // Take the damage (or not? User said "overpower", implies she fights
                                                 // back)
        }

        return false;
    }

    private void speak(String message) {
        if (!this.getWorld().isClient) {
            net.minecraft.server.MinecraftServer server = this.getWorld().getServer();
            if (server != null) {
                server.getPlayerManager().broadcast(net.minecraft.text.Text.of("§5[Lica] §c" + message), false);
            }
        }
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false; // NEVER despawn naturally
    }

    public void triggerStormAttack() {
        if (this.getWorld().isClient)
            return;

        // Storm Attack: Grab all monsters, damage them, heal self
        double radius = 50.0;
        java.util.List<LivingEntity> targets = this.getWorld().getEntitiesByClass(LivingEntity.class,
                this.getBoundingBox().expand(radius),
                entity -> entity instanceof net.minecraft.entity.mob.Monster && entity != this);

        float totalHeal = 0;
        for (LivingEntity target : targets) {
            // Pull them in
            double dx = this.getX() - target.getX();
            double dy = this.getY() - target.getY();
            double dz = this.getZ() - target.getZ();
            net.minecraft.util.math.Vec3d pull = new net.minecraft.util.math.Vec3d(dx, dy, dz).normalize()
                    .multiply(2.0); // Strong pull
            target.addVelocity(pull.x, pull.y, pull.z);
            target.velocityModified = true;

            // Damage them
            target.damage(this.getDamageSources().magic(), 20.0f); // High damage
            totalHeal += 10.0f;

            // Visuals
            ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                    net.minecraft.particle.ParticleTypes.WITCH, target.getX(), target.getY(), target.getZ(), 10, 0.5,
                    0.5, 0.5, 0.1);
        }

        // Heal Self
        this.heal(totalHeal);

        // Visuals for Lica
        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                net.minecraft.particle.ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 20, 1, 1, 1,
                0.1);
    }

    private void performConquest() {
        if (this.getWorld().isClient)
            return;

        // 1. AGGRESSIVE Terraform (Spread the Altar)
        // Convert MULTIPLE blocks per tick for visible expansion
        for (int attempt = 0; attempt < 8; attempt++) {
            int x = (int) this.getX() + this.random.nextInt(21) - 10; // Larger radius (10 blocks)
            int y = (int) this.getY() + this.random.nextInt(7) - 3;
            int z = (int) this.getZ() + this.random.nextInt(21) - 10;
            net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
            net.minecraft.block.BlockState state = this.getWorld().getBlockState(pos);

            if (!state.isAir() && state.getBlock() != net.minecraft.block.Blocks.OBSIDIAN
                    && state.getBlock() != net.minecraft.block.Blocks.CRYING_OBSIDIAN
                    && state.getBlock() != net.minecraft.block.Blocks.BEDROCK
                    && state.getBlock() != net.minecraft.block.Blocks.IRON_BARS) {
                if (this.random.nextFloat() < 0.7f) { // 70% obsidian
                    this.getWorld().setBlockState(pos, net.minecraft.block.Blocks.OBSIDIAN.getDefaultState());
                } else { // 30% crying obsidian
                    this.getWorld().setBlockState(pos, net.minecraft.block.Blocks.CRYING_OBSIDIAN.getDefaultState());
                }

                // Particles only occasionally to avoid spam
                if (this.random.nextInt(3) == 0) {
                    ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                            net.minecraft.particle.ParticleTypes.PORTAL, x + 0.5, y + 1, z + 0.5, 3, 0.3, 0.3, 0.3,
                            0.05);
                }
            }
        }

        // 2. Build Basement (Always place obsidian below her)
        if (this.age % 5 == 0) { // Every quarter second
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    net.minecraft.util.math.BlockPos basePos = this.getBlockPos().add(dx, -1, dz);
                    if (this.getWorld().getBlockState(basePos).getBlock() != net.minecraft.block.Blocks.OBSIDIAN) {
                        this.getWorld().setBlockState(basePos, net.minecraft.block.Blocks.OBSIDIAN.getDefaultState());
                    }
                    // Deeper layers occasionally
                    if (this.random.nextInt(10) == 0) {
                        net.minecraft.util.math.BlockPos deepPos = this.getBlockPos().add(dx, -2, dz);
                        if (this.getWorld().getBlockState(deepPos).getBlock() != net.minecraft.block.Blocks.OBSIDIAN) {
                            this.getWorld().setBlockState(deepPos,
                                    net.minecraft.block.Blocks.OBSIDIAN.getDefaultState());
                        }
                    }
                }
            }
        }

        // 3. Spawn Passive Mobs (For Caging) - More frequent
        if (this.age % 200 == 0) { // Every 10 seconds (was 20)
            net.minecraft.entity.EntityType<?>[] passiveTypes = {
                    net.minecraft.entity.EntityType.COW,
                    net.minecraft.entity.EntityType.SHEEP,
                    net.minecraft.entity.EntityType.PIG,
                    net.minecraft.entity.EntityType.CHICKEN
            };
            net.minecraft.entity.EntityType<?> chosen = passiveTypes[this.random.nextInt(passiveTypes.length)];
            net.minecraft.entity.Entity passive = chosen.create(this.getWorld());
            if (passive != null) {
                passive.refreshPositionAndAngles(this.getX() + (this.random.nextDouble() - 0.5) * 10, this.getY(),
                        this.getZ() + (this.random.nextDouble() - 0.5) * 10, 0, 0);
                this.getWorld().spawnEntity(passive);
                if (this.random.nextInt(3) == 0) {
                    speak("The dreams showed me gardens of captives.");
                }
            }
        }

        // 4. Caging (Capture Passives/Villagers) - More frequent
        if (this.age % 30 == 0) { // Every 1.5 seconds - MORE FREQUENT
            java.util.List<LivingEntity> captives = this.getWorld().getEntitiesByClass(LivingEntity.class,
                    this.getBoundingBox().expand(15.0),
                    e -> (e instanceof net.minecraft.entity.passive.PassiveEntity
                            || e instanceof net.minecraft.entity.passive.MerchantEntity) && e.isAlive());

            if (!captives.isEmpty()) {
                LivingEntity captive = captives.get(0);

                // Teleport to cage spot (offset)
                double cx = this.getX() + (this.random.nextBoolean() ? 8 : -8);
                double cz = this.getZ() + (this.random.nextBoolean() ? 8 : -8);
                double cy = this.getY();
                net.minecraft.util.math.BlockPos cagePos = new net.minecraft.util.math.BlockPos((int) cx, (int) cy,
                        (int) cz);

                // Build Cage
                this.getWorld().setBlockState(cagePos.down(), net.minecraft.block.Blocks.OBSIDIAN.getDefaultState());
                this.getWorld().setBlockState(cagePos.up(2), net.minecraft.block.Blocks.IRON_BARS.getDefaultState());

                // Walls
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        if (i == 0 && j == 0)
                            continue;
                        this.getWorld().setBlockState(cagePos.add(i, 0, j),
                                net.minecraft.block.Blocks.IRON_BARS.getDefaultState());
                        this.getWorld().setBlockState(cagePos.add(i, 1, j),
                                net.minecraft.block.Blocks.IRON_BARS.getDefaultState());
                    }
                }

                captive.teleport(cx + 0.5, cy, cz + 0.5, true);
                if (this.random.nextInt(2) == 0) {
                    speak("In my visions, I saw you here, trapped for eternity.");
                }
            }
        }

        // STAGE 2+: Water to Lava Conversion
        if (currentStage >= 2) {
            int waterConverts = currentStage == 3 ? 10 : 5; // More in Stage 3
            for (int i = 0; i < waterConverts; i++) {
                int wx = (int) this.getX() + this.random.nextInt(41) - 20;
                int wy = (int) this.getY() + this.random.nextInt(11) - 5;
                int wz = (int) this.getZ() + this.random.nextInt(41) - 20;
                net.minecraft.util.math.BlockPos waterPos = new net.minecraft.util.math.BlockPos(wx, wy, wz);

                if (this.getWorld().getBlockState(waterPos).getBlock() == net.minecraft.block.Blocks.WATER) {
                    this.getWorld().setBlockState(waterPos, net.minecraft.block.Blocks.LAVA.getDefaultState());
                    // Hissing sound and steam particles
                    if (this.random.nextInt(5) == 0) {
                        this.getWorld().playSound(null, waterPos,
                                net.minecraft.sound.SoundEvents.BLOCK_FIRE_EXTINGUISH,
                                net.minecraft.sound.SoundCategory.BLOCKS, 0.5f, 1.5f);
                        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                                net.minecraft.particle.ParticleTypes.LARGE_SMOKE,
                                wx + 0.5, wy + 0.5, wz + 0.5, 3, 0.2, 0.2, 0.2, 0.05);
                    }
                }
            }
        }

        // STAGE 3: Vertical Kingdom Building
        if (currentStage >= 3) {
            kingdomBuildTimer++;
            if (kingdomBuildTimer >= 200) { // Every 10 seconds
                kingdomBuildTimer = 0;

                // Build upward on main pyramid
                int baseX = (int) this.getX() - 20;
                int baseZ = (int) this.getZ() - 20;
                int currentHeight = 30; // Start height

                // Find highest existing layer
                for (int y = 0; y < 64; y++) {
                    net.minecraft.util.math.BlockPos checkPos = new net.minecraft.util.math.BlockPos(baseX + 20,
                            (int) this.getY() + y, baseZ + 20);
                    if (this.getWorld().getBlockState(checkPos).isAir()) {
                        currentHeight = y;
                        break;
                    }
                }

                // Add new layer (tapered pyramid style)
                int layerSize = Math.max(1, 41 - (currentHeight * 2));
                if (layerSize > 0 && currentHeight < 64) {
                    int offset = currentHeight;
                    for (int x = 0; x < layerSize; x++) {
                        for (int z = 0; z < layerSize; z++) {
                            net.minecraft.util.math.BlockPos buildPos = new net.minecraft.util.math.BlockPos(
                                    baseX + x + offset, (int) this.getY() + currentHeight, baseZ + z + offset);

                            // Use sandstone or gold for aesthetics
                            net.minecraft.block.Block block = (x == 0 || z == 0 || x == layerSize - 1
                                    || z == layerSize - 1)
                                            ? net.minecraft.block.Blocks.SMOOTH_SANDSTONE
                                            : (this.random.nextInt(10) == 0 ? net.minecraft.block.Blocks.GOLD_BLOCK
                                                    : net.minecraft.block.Blocks.SANDSTONE);

                            this.getWorld().setBlockState(buildPos, block.getDefaultState());
                        }
                    }

                    // Speak occasionally
                    if (this.random.nextInt(3) == 0) {
                        speak("My kingdom rises.");
                    }
                }
            }
        }

        // TUNNEL SYSTEM: Connect pyramids with underground passages
        if (currentStage >= 2 && this.age % 400 == 0) { // Every 20 seconds in Stage 2+
            // Dig tunnel from current position toward nearest satellite pyramid
            double[] directions = { 0, Math.PI / 2, Math.PI, 3 * Math.PI / 2 }; // Four cardinal directions
            double angle = directions[this.random.nextInt(4)];

            for (int dist = 5; dist < 30; dist += 2) {
                int tx = (int) (this.getX() + Math.cos(angle) * dist);
                int tz = (int) (this.getZ() + Math.sin(angle) * dist);

                // Create 3x3 tunnel
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        for (int dy = 0; dy < 3; dy++) {
                            net.minecraft.util.math.BlockPos tunnelPos = new net.minecraft.util.math.BlockPos(
                                    tx + dx, (int) this.getY() - 5 + dy, tz + dz);
                            this.getWorld().setBlockState(tunnelPos, net.minecraft.block.Blocks.AIR.getDefaultState());
                        }
                        // Floor
                        net.minecraft.util.math.BlockPos floorPos = new net.minecraft.util.math.BlockPos(
                                tx + dx, (int) this.getY() - 6, tz + dz);
                        this.getWorld().setBlockState(floorPos,
                                net.minecraft.block.Blocks.SMOOTH_SANDSTONE.getDefaultState());
                    }
                }
            }

            if (this.random.nextInt(2) == 0) {
                speak("The tunnels connect all. My empire spreads beneath.");
            }
        }

        // GOLEM MINIONS: Summon rock/lava/gold golems to attack players
        if (this.age % 600 == 0) { // Every 30 seconds
            // Determine golem type based on wheel position
            String golemType = "rock";
            net.minecraft.block.Block golemMaterial = net.minecraft.block.Blocks.STONE;

            if (wheelPosition == 0) { // WAR
                golemType = "lava";
                golemMaterial = net.minecraft.block.Blocks.MAGMA_BLOCK;
            } else if (wheelPosition == 5 || wheelPosition == 6) { // TRADE/HARVEST
                golemType = "gold";
                golemMaterial = net.minecraft.block.Blocks.GOLD_BLOCK;
            }

            // Spawn iron golem (customized to appear as rock/lava/gold)
            net.minecraft.entity.passive.IronGolemEntity golem = net.minecraft.entity.EntityType.IRON_GOLEM
                    .create(this.getWorld());
            if (golem != null) {
                golem.refreshPositionAndAngles(this.getX(), this.getY(), this.getZ(), 0, 0);
                golem.setCustomName(net.minecraft.text.Text.of("§6" + capitalizeFirst(golemType) + " Golem"));
                golem.setPersistent();
                golem.setAiDisabled(false);

                // Make golem attack players
                golem.setTarget(this.getWorld().getClosestPlayer(this, 50.0));

                this.getWorld().spawnEntity(golem);

                // SMARTER AI: Track owned entities
                ownedEntities.add(golem.getUuid());

                speak("Arise, " + golemType + " guardian! Defend the altar!");
                System.out.println("Lica summoned " + golemType + " golem! Tracked in ownedEntities.");
            }
        }
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty())
            return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private void useLightningAbility(LivingEntity target) {
        // Lightning around TARGET (Offensive Ranged Attack)
        double spread = 5.0;
        double lx = target.getX() + (this.random.nextDouble() - 0.5) * spread * 2;
        double lz = target.getZ() + (this.random.nextDouble() - 0.5) * spread * 2;
        double ly = target.getY();

        // Visuals
        net.minecraft.server.world.ServerWorld world = (net.minecraft.server.world.ServerWorld) this.getWorld();
        for (int i = 0; i < 10; i++) {
            world.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK, lx, ly + i, lz, 5, 0.2, 0.5, 0.2,
                    0.0);
        }
        world.playSound(null, new net.minecraft.util.math.BlockPos((int) lx, (int) ly, (int) lz),
                net.minecraft.sound.SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                net.minecraft.sound.SoundCategory.WEATHER, 2.0f, 1.0f);

        // Damage entities near the strike
        java.util.List<LivingEntity> victims = world.getEntitiesByClass(LivingEntity.class,
                new net.minecraft.util.math.Box(lx - 2, ly - 2, lz - 2, lx + 2, ly + 2, lz + 2),
                e -> e != this);

        for (LivingEntity victim : victims) {
            if (victim instanceof PlayerEntity) {
                // Negligible damage to player (0.0f), just knockback/effect
                victim.damage(this.getDamageSources().lightningBolt(), 0.0f);
            } else {
                victim.damage(this.getDamageSources().lightningBolt(), 10.0f);
            }
        }
    }

    private void teleportToTarget(LivingEntity target) {
        // Force teleport near target
        double tx = target.getX() + (this.random.nextDouble() - 0.5) * 5.0;
        double tz = target.getZ() + (this.random.nextDouble() - 0.5) * 5.0;
        double ty = target.getY();

        // Find ground
        net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos((int) tx, (int) ty, (int) tz);
        while (!this.getWorld().getBlockState(pos).isAir() && pos.getY() < 320) {
            pos = pos.up();
        }

        this.teleport(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, true);
        this.getWorld().playSound(null, this.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                net.minecraft.sound.SoundCategory.HOSTILE, 1.0f, 1.0f);
    }

    private void teleportRandomly() {
        if (this.getWorld().isClient)
            return;
        LivingEntity target = this.getTarget();
        if (target != null) {
            double tx = target.getX() + (this.random.nextDouble() - 0.5) * 10.0;
            double ty = target.getY();
            double tz = target.getZ() + (this.random.nextDouble() - 0.5) * 10.0;
            net.minecraft.util.math.BlockPos targetPos = new net.minecraft.util.math.BlockPos((int) tx, (int) ty,
                    (int) tz);

            // Ensure valid spot
            if (!this.getWorld().getBlockState(targetPos).isAir()) {
                targetPos = targetPos.up();
            }
            if (!this.getWorld().getBlockState(targetPos).isAir()) {
                targetPos = targetPos.up(); // Try one more up
            }

            this.teleport(targetPos.getX() + 0.5, targetPos.getY(), targetPos.getZ() + 0.5, true);
        } else {
            double x = this.getX() + (this.random.nextDouble() - 0.5) * 16.0;
            double y = this.getY() + (this.random.nextInt(16) - 8);
            double z = this.getZ() + (this.random.nextDouble() - 0.5) * 16.0;
            this.teleport(x, y, z, true);
        }
        this.getWorld().playSound(null, this.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                net.minecraft.sound.SoundCategory.HOSTILE, 1.0f, 1.0f);
    }

    private void useInhaleAbility(LivingEntity target) {
        // Pull target towards Lica (Harmless)
        double dx = this.getX() - target.getX();
        double dy = this.getY() - target.getY();
        double dz = this.getZ() - target.getZ();
        net.minecraft.util.math.Vec3d pull = new net.minecraft.util.math.Vec3d(dx, dy, dz).normalize().multiply(1.2);
        target.addVelocity(pull.x, pull.y, pull.z);
        target.velocityModified = true;
        speak("If my dreams hunted you, you would not escape.");

        // Heal self
        this.heal(3.0f);

        // Visuals
        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                net.minecraft.particle.ParticleTypes.POOF, target.getX(), target.getY(), target.getZ(), 10, 0.5, 0.5,
                0.5, 0.1);
    }

    // ============= OMEGA INHALE - ULTIMATE ABILITY =============

    private void useOmegaInhale() {
        speak("§c§lOMEGA INHALE! The void calls, and all shall answer!");
        System.out.println("===== LICA USES OMEGA INHALE =====");

        // Massive particle vortex
        net.minecraft.server.world.ServerWorld world = (net.minecraft.server.world.ServerWorld) this.getWorld();
        for (int i = 0; i < 200; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2;
            double radius = 5 + this.random.nextDouble() * 15;
            double px = this.getX() + Math.cos(angle) * radius;
            double pz = this.getZ() + Math.sin(angle) * radius;
            world.spawnParticles(net.minecraft.particle.ParticleTypes.DRAGON_BREATH,
                    px, this.getY() + this.random.nextDouble() * 10, pz,
                    1, 0, 0, 0, 0);
        }

        // Sound effect
        world.playSound(null, this.getBlockPos(),
                net.minecraft.sound.SoundEvents.ENTITY_WITHER_SPAWN,
                net.minecraft.sound.SoundCategory.HOSTILE, 5.0f, 0.3f);

        int entityCount = 0;
        int blockCount = 0;

        // PULL AND CONSUME ALL ENTITIES within 700 blocks
        java.util.List<net.minecraft.entity.Entity> allEntities = world.getEntitiesByClass(
                net.minecraft.entity.Entity.class,
                this.getBoundingBox().expand(700.0),
                e -> e != this && e.isAlive()
                        && !(e instanceof net.minecraft.entity.player.PlayerEntity) // Don't pull players
                        && !(e instanceof LicaEntity));

        for (net.minecraft.entity.Entity entity : allEntities) {
            // Pull toward Lica
            double dx = this.getX() - entity.getX();
            double dy = this.getY() - entity.getY();
            double dz = this.getZ() - entity.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (dist > 0) {
                net.minecraft.util.math.Vec3d pull = new net.minecraft.util.math.Vec3d(dx, dy, dz)
                        .normalize().multiply(5.0); // Massive pull
                entity.addVelocity(pull.x, pull.y, pull.z);
                entity.velocityModified = true;
            }

            // Despawn if close enough
            if (this.distanceTo(entity) < 5.0) {
                entity.discard();
                entityCount++;

                // Particle effect
                world.spawnParticles(net.minecraft.particle.ParticleTypes.SOUL,
                        entity.getX(), entity.getY() + 1, entity.getZ(),
                        10, 0.5, 0.5, 0.5, 0.1);
            }
        }

        // DESTROY AND ABSORB BLOCKS within 50 blocks
        for (int x = -50; x <= 50; x += 2) {
            for (int y = -20; y <= 20; y += 2) {
                for (int z = -50; z <= 50; z += 2) {
                    if (this.random.nextInt(10) < 3) { // 30% of blocks
                        net.minecraft.util.math.BlockPos blockPos = this.getBlockPos().add(x, y, z);
                        net.minecraft.block.BlockState state = world.getBlockState(blockPos);

                        if (!state.isAir() && state.getBlock() != net.minecraft.block.Blocks.BEDROCK
                                && state.getBlock() != net.minecraft.block.Blocks.BARRIER) {

                            // Break block
                            world.setBlockState(blockPos, net.minecraft.block.Blocks.AIR.getDefaultState());
                            blockCount++;

                            // Particle effect toward Lica
                            if (this.random.nextInt(20) == 0) {
                                world.spawnParticles(net.minecraft.particle.ParticleTypes.ASH,
                                        blockPos.getX(), blockPos.getY(), blockPos.getZ(),
                                        5, 0.5, 0.5, 0.5, 0.01);
                            }
                        }
                    }
                }
            }
        }

        // MASSIVE HEALING - 100 HP per entity, 1 HP per 10 blocks
        float healing = (entityCount * 100) + (blockCount / 10.0f);
        this.heal(healing);

        System.out.println("Omega Inhale: Absorbed " + entityCount + " entities and " + blockCount + " blocks");
        System.out.println("Lica healed for " + healing + " HP!");

        speak("I have consumed " + entityCount + " souls and " + blockCount + " fragments. My power is absolute!");
    }

    private void useZennerUltimate(LivingEntity target) {
        // Advanced Fang Patterns with Warnings
        // Evolve based on Experience
        double tx = target.getX();
        double ty = target.getY();
        double tz = target.getZ();
        double myX = this.getX();
        double myZ = this.getZ();

        // Determine available patterns based on XP
        int maxPattern = 1; // Default: Ring, Line
        if (this.experience >= 3)
            maxPattern = 3; // Unlock Cross, Spiral
        if (this.experience >= 6)
            maxPattern = 5; // Unlock Star
        if (this.experience >= 10)
            maxPattern = 6; // Unlock "Grid" (Massive)

        int pattern = this.random.nextInt(maxPattern + 1);

        if (pattern == 0) {
            // 1. Ring (Classic)
            int count = 12 + this.experience; // More fangs with XP
            for (int i = 0; i < count; i++) {
                double angle = i * (Math.PI * 2 / count);
                spawnFangWithWarning(tx + Math.cos(angle) * 3.0, ty, tz + Math.sin(angle) * 3.0, i * 2);
            }
        } else if (pattern == 1) {
            // 2. Line (Straight at player)
            double dx = tx - myX;
            double dz = tz - myZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            dx /= dist;
            dz /= dist;
            int length = 15 + this.experience; // Longer lines
            for (int i = 0; i < length; i++) {
                spawnFangWithWarning(myX + dx * (i + 1), ty, myZ + dz * (i + 1), i * 2);
            }
        } else if (pattern == 2) {
            // 3. Cross (X centered on player)
            int size = 5 + this.experience / 2;
            for (int i = -size; i <= size; i++) {
                spawnFangWithWarning(tx + i, ty, tz + i, Math.abs(i) * 2);
                spawnFangWithWarning(tx + i, ty, tz - i, Math.abs(i) * 2);
            }
        } else if (pattern == 3) {
            // 4. Spiral (Expanding out)
            int loops = 20 + this.experience * 2;
            for (int i = 0; i < loops; i++) {
                double angle = i * 0.5;
                double r = i * 0.5;
                spawnFangWithWarning(tx + Math.cos(angle) * r, ty, tz + Math.sin(angle) * r, i);
            }
        } else if (pattern == 4) {
            // 5. Star (Multiple intersecting lines)
            for (int k = 0; k < 4; k++) {
                double angle = k * (Math.PI / 2);
                double dx = Math.cos(angle);
                double dz = Math.sin(angle);
                for (int i = 1; i < 10 + this.experience; i++) {
                    spawnFangWithWarning(tx + dx * i, ty, tz + dz * i, i * 2);
                }
            }
        } else if (pattern >= 5) {
            // 6. Grid (Massive Area Denial - High XP)
            // Create a grid of fangs around the target
            int gridSize = 3 + (this.experience - 10) / 2; // Expands
            for (int x = -gridSize; x <= gridSize; x++) {
                for (int z = -gridSize; z <= gridSize; z++) {
                    if ((x + z) % 2 == 0) { // Checkerboard
                        spawnFangWithWarning(tx + x * 2, ty, tz + z * 2, (Math.abs(x) + Math.abs(z)) * 2);
                    }
                }
            }
        }
    }

    private void spawnFangWithWarning(double x, double y, double z, int delayTicks) {
        // Spawn particles as warning immediately
        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                net.minecraft.particle.ParticleTypes.CRIT, x, y, z, 3, 0.2, 0.2, 0.2, 0.0);

        // Spawn fang with warmup
        // Increased warning time: delay + 40 ticks (2 seconds)
        net.minecraft.entity.mob.EvokerFangsEntity fangs = new net.minecraft.entity.mob.EvokerFangsEntity(
                this.getWorld(), x, y, z, 0, delayTicks + 40, this);
        this.getWorld().spawnEntity(fangs);
    }

    private void useHeartAbility(LivingEntity target) {
        // Heart Ability: "Her heart should do stuff too"
        // Let's make it a homing heart projectile (simulated with particles and damage)
        // For now, direct damage with heart particles
        if (this.getWorld().isClient)
            return;

        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                net.minecraft.particle.ParticleTypes.HEART, target.getX(), target.getY() + 1, target.getZ(), 10, 0.5,
                0.5, 0.5, 0.1);
        target.damage(this.getDamageSources().magic(), 12.0f);
        this.heal(5.0f); // Lifesteal
    }

    // ============= STAGE SYSTEM =============

    private void updateStage() {
        // TIME-BASED EVOLUTION (not health-based)
        int aliveTime = this.age - 200; // Exclude spawn timer

        // Stage 2: After 3000 ticks (2.5 minutes)
        if (aliveTime >= 3000 && !hasTriggeredStage2) {
            triggerStage2();
        }

        // Stage 3: After 6000 ticks (5 minutes)
        if (aliveTime >= 6000 && !hasTriggeredStage3) {
            triggerStage3();
        }

        // CHICKEN RIDING: Increase chance by 1% every second (20 ticks)
        if (aliveTime > 0 && aliveTime % 20 == 0 && !isRidingChicken) {
            chickenRideChance++;

            // Try to ride chicken based on current chance
            if (this.random.nextInt(100) < chickenRideChance) {
                attemptChickenRide();
            }
        }

        // OMEGA INHALE: Increase chance by 1% every second (20 ticks), cap at 100%
        if (aliveTime > 0 && aliveTime % 20 == 0 && omegaInhaleChance < 100) {
            omegaInhaleChance++;
            if (omegaInhaleChance % 10 == 0) { // Log every 10%
                System.out.println("Omega Inhale chance increased to: " + omegaInhaleChance + "%");
            }
        }
    }

    private void attemptChickenRide() {
        if (isRidingChicken || this.hasVehicle())
            return;

        // Spawn chicken and mount it
        net.minecraft.entity.passive.ChickenEntity chicken = net.minecraft.entity.EntityType.CHICKEN
                .create(this.getWorld());
        if (chicken != null) {
            chicken.refreshPositionAndAngles(this.getX(), this.getY() - 1, this.getZ(), 0, 0);
            chicken.setPersistent();
            this.getWorld().spawnEntity(chicken);
            this.startRiding(chicken, true);
            isRidingChicken = true;

            speak("The dreams showed me riding upon the sacred fowl!");
            System.out.println("Lica is now riding a chicken! Chance was: " + chickenRideChance + "%");
        }
    }

    // ============= THE WHEEL OF LICA =============

    private void rotateTheWheel() {
        wheelRotationTimer++;

        // Rotate wheel every 60 seconds (1200 ticks)
        if (wheelRotationTimer >= 1200) {
            wheelRotationTimer = 0;
            wheelPosition = (wheelPosition + 1) % 8; // 8 aspects of the wheel

            // Announce the wheel rotation
            String[] wheelAspects = {
                    "The Wheel turns to WAR. Conflict shapes all civilizations.",
                    "The Wheel turns to PEACE. In stillness, empires are built.",
                    "The Wheel turns to ART. Beauty transcends the ages.",
                    "The Wheel turns to SCIENCE. Knowledge illuminates the darkness.",
                    "The Wheel turns to FAITH. Devotion binds the eternal.",
                    "The Wheel turns to TRADE. Commerce flows like the sands.",
                    "The Wheel turns to HARVEST. The earth provides for all.",
                    "The Wheel turns to DEATH. The cycle completes, only to begin anew."
            };

            speak(wheelAspects[wheelPosition]);
            System.out.println(
                    "WHEEL OF LICA rotated to position: " + wheelPosition + " (" + wheelAspects[wheelPosition] + ")");

            // Visual effect - different particles for each aspect
            net.minecraft.particle.ParticleEffect[] wheelParticles = {
                    net.minecraft.particle.ParticleTypes.FLAME, // WAR
                    net.minecraft.particle.ParticleTypes.HAPPY_VILLAGER, // PEACE
                    net.minecraft.particle.ParticleTypes.NOTE, // ART
                    net.minecraft.particle.ParticleTypes.ENCHANT, // SCIENCE
                    net.minecraft.particle.ParticleTypes.END_ROD, // FAITH
                    net.minecraft.particle.ParticleTypes.GLOW_SQUID_INK, // TRADE
                    net.minecraft.particle.ParticleTypes.COMPOSTER, // HARVEST
                    net.minecraft.particle.ParticleTypes.SOUL // DEATH
            };

            ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                    wheelParticles[wheelPosition],
                    this.getX(), this.getY() + 2, this.getZ(),
                    50, 2, 2, 2, 0.1);
        }

        // TRIDENT HOLDING: Switch between trident and regular based on wheel position
        // Positions 0 (WAR) and 7 (DEATH) = hold trident
        boolean shouldHoldTrident = (wheelPosition == 0 || wheelPosition == 7);

        if (shouldHoldTrident && !isHoldingTrident && this.age % 100 == 0) {
            // Equip trident
            this.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND,
                    new net.minecraft.item.ItemStack(net.minecraft.item.Items.TRIDENT));
            isHoldingTrident = true;
            speak("The trident of judgment is mine to wield.");
        } else if (!shouldHoldTrident && isHoldingTrident) {
            // Remove trident
            this.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND,
                    net.minecraft.item.ItemStack.EMPTY);
            isHoldingTrident = false;
        }
    }

    private void triggerStage2() {
        hasTriggeredStage2 = true;
        currentStage = 2;
        System.out.println("===== LICA STAGE 2 TRIGGERED =====");

        // Dramatic dialogue
        String[] lines = {
                "The old walls crumble. My power needs no prison.",
                "If mortal strength could stop me, the ages would have found a way.",
                "The altar falls, but I rise."
        };
        speak(lines[this.random.nextInt(lines.length)]);

        // ALTAR COLLAPSE EVENT
        for (int i = 0; i < 150; i++) {
            // Break random pyramid blocks around her
            double angle = this.random.nextDouble() * Math.PI * 2;
            double distance = 10 + this.random.nextDouble() * 15;
            int bx = (int) (this.getX() + Math.cos(angle) * distance);
            int by = (int) (this.getY() + this.random.nextInt(20) - 5);
            int bz = (int) (this.getZ() + Math.sin(angle) * distance);
            net.minecraft.util.math.BlockPos breakPos = new net.minecraft.util.math.BlockPos(bx, by, bz);

            net.minecraft.block.BlockState state = this.getWorld().getBlockState(breakPos);
            if (state.getBlock() == net.minecraft.block.Blocks.SMOOTH_SANDSTONE ||
                    state.getBlock() == net.minecraft.block.Blocks.SANDSTONE) {
                // Create falling block
                net.minecraft.entity.FallingBlockEntity fallingBlock = net.minecraft.entity.FallingBlockEntity
                        .spawnFromBlock(this.getWorld(), breakPos, state);
                this.getWorld().removeBlock(breakPos, false);
            }
        }

        // Effects
        this.getWorld().playSound(null, this.getBlockPos(),
                net.minecraft.sound.SoundEvents.ENTITY_WITHER_SPAWN,
                net.minecraft.sound.SoundCategory.HOSTILE, 3.0f, 0.5f);
        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                net.minecraft.particle.ParticleTypes.EXPLOSION,
                this.getX(), this.getY(), this.getZ(),
                50, 10, 10, 10, 0.2);
    }

    private void triggerStage3() {
        hasTriggeredStage3 = true;
        currentStage = 3;
        System.out.println("===== LICA STAGE 3 TRIGGERED =====");

        // Dialogue
        String[] lines = {
                "Witness the kingdom I dreamed of for eons!",
                "If you thought me mortal, you were mistaken.",
                "This world will know my dominion."
        };
        speak(lines[this.random.nextInt(lines.length)]);

        // Effects
        this.getWorld().playSound(null, this.getBlockPos(),
                net.minecraft.sound.SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                net.minecraft.sound.SoundCategory.HOSTILE, 3.0f, 0.5f);
        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                net.minecraft.particle.ParticleTypes.DRAGON_BREATH,
                this.getX(), this.getY(), this.getZ(),
                100, 15, 15, 15, 0.3);
    }

    // ============= PLAYER ARMY SYSTEM =============

    private void useRecruitAbility(net.minecraft.entity.player.PlayerEntity target) {
        if (armyPlayers.contains(target.getUuid()))
            return; // Already recruited

        armyPlayers.add(target.getUuid());
        System.out.println("Recruited player: " + target.getName().getString() + " | Army size: " + armyPlayers.size());

        // Visual effects - glowing
        target.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.GLOWING,
                net.minecraft.entity.effect.StatusEffectInstance.INFINITE,
                0, false, true, true));

        // Sound
        this.getWorld().playSound(null, target.getBlockPos(),
                net.minecraft.sound.SoundEvents.ENTITY_EVOKER_CAST_SPELL,
                net.minecraft.sound.SoundCategory.HOSTILE, 1.5f, 1.2f);

        // Dialogue
        speak("Join me, " + target.getName().getString() + ". Serve the altar. Fight for me!");

        // Particle ring
        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                net.minecraft.particle.ParticleTypes.ENCHANT,
                target.getX(), target.getY() + 1, target.getZ(),
                30, 1, 1, 1, 0.1);
        ((net.minecraft.server.world.ServerWorld) this.getWorld()).spawnParticles(
                net.minecraft.particle.ParticleTypes.SOUL,
                target.getX(), target.getY() + 1, target.getZ(),
                10, 0.5, 0.5, 0.5, 0.05);
    }

    private void releaseAllArmyPlayers() {
        System.out.println("Releasing all army players: " + armyPlayers.size());
        for (java.util.UUID uuid : armyPlayers) {
            net.minecraft.entity.player.PlayerEntity player = this.getWorld().getPlayerByUuid(uuid);
            if (player != null) {
                // Remove glowing effect
                player.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.GLOWING);
            }
        }
        armyPlayers.clear();
    }

    @Override
    public void onDeath(net.minecraft.entity.damage.DamageSource damageSource) {
        // Release army on death
        releaseAllArmyPlayers();

        String[] lines = {
                "Even the desert weeps for what I have become...",
                "My heart was pure once. Now it beats only for vengeance.",
                "The dreams... they never warned me it would end like this."
        };
        speak(lines[this.random.nextInt(lines.length)]);
        System.out.println("Lica has been defeated!");

        super.onDeath(damageSource);
    }

    // ============= EPIC SANDSTORM ULTIMATE SYSTEM =============

    private void activateSandstorm() {
        sandstormActive = true;
        sandstormIntensity = 0;
        sandstormRadius = 10;
        sandstormDuration = 6000; // 5 minutes (300 seconds)
        particleSpawnCount = 0;

        speak("§c§lTHE DESERT IS MY DOMINION! ALL SHALL RETURN TO SAND!");
        System.out.println("===== LICA ACTIVATES EPIC SANDSTORM =====");

        // Dramatic particle burst
        net.minecraft.server.world.ServerWorld world = (net.minecraft.server.world.ServerWorld) this.getWorld();
        for (int i = 0; i < 300; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2;
            double radius = 20 + this.random.nextDouble() * 30;
            world.spawnParticles(net.minecraft.particle.ParticleTypes.EXPLOSION_EMITTER,
                    this.getX() + Math.cos(angle) * radius,
                    this.getY() + 10,
                    this.getZ() + Math.sin(angle) * radius,
                    1, 0, 0, 0, 0);
        }

        // Sound
        world.playSound(null, this.getBlockPos(),
                net.minecraft.sound.SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                net.minecraft.sound.SoundCategory.HOSTILE, 10.0f, 0.5f);
    }

    private void updateSandstorm() {
        sandstormDuration--;

        if (sandstormDuration <= 0) {
            sandstormActive = false;
            speak("The storm... subsides. For now.");
            return;
        }

        // Gradually increase intensity and radius
        if (sandstormIntensity < 100) {
            sandstormIntensity++;
        }
        if (sandstormRadius < 100 && this.age % 20 == 0) {
            sandstormRadius += 2;
        }

        net.minecraft.server.world.ServerWorld world = (net.minecraft.server.world.ServerWorld) this.getWorld();

        // MASSIVE PARTICLE CLOUD - Orbiting sand aura
        particleSpawnCount++;
        if (particleSpawnCount % 2 == 0) { // Every other tick
            for (int i = 0; i < 50; i++) {
                double orbitAngle = (this.age * 0.1 + i * 10) % 360;
                double orbitRadius = sandstormRadius * 0.7;
                double px = this.getX() + Math.cos(Math.toRadians(orbitAngle)) * orbitRadius;
                double pz = this.getZ() + Math.sin(Math.toRadians(orbitAngle)) * orbitRadius;
                double py = this.getY() + (Math.sin(this.age * 0.05 + i) * 5);

                // Use FALLING_DUST with sand block state
                world.spawnParticles(
                        new net.minecraft.particle.BlockStateParticleEffect(
                                net.minecraft.particle.ParticleTypes.FALLING_DUST,
                                net.minecraft.block.Blocks.SAND.getDefaultState()),
                        px, py, pz, 1, 0.5, 0.5, 0.5, 0.1);
            }
        }

        // INHALE ALL ENTITIES (like Omega Inhale but constant)
        java.util.List<net.minecraft.entity.Entity> allEntities = world.getEntitiesByClass(
                net.minecraft.entity.Entity.class,
                this.getBoundingBox().expand(sandstormRadius),
                e -> e != this && e.isAlive()
                        && !ownedEntities.contains(e.getUuid())
                        && !armyPlayers.contains(e.getUuid()));

        int pulledCount = 0;
        for (net.minecraft.entity.Entity entity : allEntities) {
            // Pull toward Lica's HEART (center)
            double dx = this.getX() - entity.getX();
            double dy = this.getY() - entity.getY();
            double dz = this.getZ() - entity.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (dist > 0) {
                double pullStrength = 0.3 * (sandstormIntensity / 100.0);
                net.minecraft.util.math.Vec3d pull = new net.minecraft.util.math.Vec3d(dx / dist, dy / dist, dz / dist)
                        .multiply(pullStrength);
                entity.setVelocity(entity.getVelocity().add(pull));
                entity.velocityModified = true;
                pulledCount++;

                // Damage non-owned entities
                if (entity instanceof net.minecraft.entity.LivingEntity living) {
                    living.damage(this.getDamageSources().magic(), 0.5f); // 20 damage/second
                }

                // Heal Lica from consumed entities
                if (dist < 3.0 && entity instanceof net.minecraft.entity.LivingEntity) {
                    this.heal(2.0f);
                }
            }
        }

        // BLOCK CONVERSION TO SAND - Expanding wave
        if (this.age % 10 == 0) {
            int blockConversions = 0;
            for (int attempt = 0; attempt < 50 && blockConversions < 20; attempt++) {
                double angle = this.random.nextDouble() * Math.PI * 2;
                double radius = this.random.nextDouble() * sandstormRadius;
                double bx = this.getX() + Math.cos(angle) * radius;
                double bz = this.getZ() + Math.sin(angle) * radius;

                net.minecraft.util.math.BlockPos blockPos = new net.minecraft.util.math.BlockPos(
                        (int) bx, (int) this.getY(), (int) bz);

                net.minecraft.block.BlockState state = world.getBlockState(blockPos);

                // Convert various blocks to sand
                if (state.isOf(net.minecraft.block.Blocks.GRASS_BLOCK) ||
                        state.isOf(net.minecraft.block.Blocks.DIRT) ||
                        state.isOf(net.minecraft.block.Blocks.STONE) ||
                        state.isOf(net.minecraft.block.Blocks.COBBLESTONE)) {

                    world.setBlockState(blockPos, net.minecraft.block.Blocks.SAND.getDefaultState());
                    blockConversions++;
                }
            }
        }

        // Dramatic message every 30 seconds
        if (sandstormDuration % 600 == 0) {
            String[] messages = {
                    "Witness the storm of eternity!",
                    "All empires fall to dust and sand!",
                    "The desert remembers what you have forgotten!"
            };
            speak(messages[this.random.nextInt(messages.length)]);
        }
    }
}
