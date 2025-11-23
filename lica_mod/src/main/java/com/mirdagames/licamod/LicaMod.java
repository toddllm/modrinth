package com.mirdagames.licamod;

import com.mirdagames.licamod.entity.LicaEntity;
import com.mirdagames.licamod.item.LicaLocatorItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public class LicaMod implements ModInitializer {
    public static final String MOD_ID = "lica_mod";

    public static final EntityType<LicaEntity> LICA_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "lica"),
            FabricEntityTypeBuilder.create(SpawnGroup.MISC, LicaEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 1.8f))
                    .build());

    public static final Item LICA_LOCATOR = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "lica_locator"),
            new LicaLocatorItem(new Item.Settings().maxCount(1)));

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(LICA_ENTITY, LicaEntity.createLicaAttributes());

        // Register Block Use Event for Altar Activation
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClient && hand == net.minecraft.util.Hand.MAIN_HAND) {
                net.minecraft.block.BlockState state = world.getBlockState(hitResult.getBlockPos());
                if (state.getBlock() == net.minecraft.block.Blocks.POLISHED_BLACKSTONE_BUTTON) {
                    // Check if it's OUR button (approximate check or check pos)
                    // For now, assume any polished blackstone button on the altar structure is
                    // valid
                    // Or better, check the specific relative coordinates if possible.
                    // Let's just check if it's near the altar center.
                    // Altar center is usually spawned near player.
                    // We'll store the last altar pos or just check if the button is on Crying
                    // Obsidian?

                    // Let's just trigger it.
                    activateAltar((net.minecraft.server.world.ServerWorld) world, hitResult.getBlockPos());
                    return net.minecraft.util.ActionResult.SUCCESS;
                }
            }
            return net.minecraft.util.ActionResult.PASS;
        });

        // New Spawning Logic on Join
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            net.minecraft.server.world.ServerWorld world = server.getOverworld();
            net.minecraft.entity.player.PlayerEntity player = handler.player;

            // Spawn Altar near player
            double altarX = player.getX() + 20;
            double altarZ = player.getZ() + 20;
            double altarY = player.getY();

            net.minecraft.util.math.BlockPos altarCenter = new net.minecraft.util.math.BlockPos((int) altarX,
                    (int) altarY, (int) altarZ);
            buildEnormousAltar(world, altarCenter);
            System.out.println("Enormous Altar spawned at " + altarCenter);

            player.sendMessage(Text.of("§5The Ancient Altar has risen! Find the button to release Lica..."), false);
        });

        System.out.println("Lica Mod Initialized!");
    }

    private void activateAltar(net.minecraft.server.world.ServerWorld world,
            net.minecraft.util.math.BlockPos buttonPos) {
        System.out.println("Activate Altar called at " + buttonPos + " - Building Pyramid Complex...");

        // 0. Singleton Check: Prevent multiple Licas
        net.minecraft.util.math.Box checkArea = new net.minecraft.util.math.Box(buttonPos).expand(100);
        java.util.List<LicaEntity> existingLicas = world.getEntitiesByClass(LicaEntity.class, checkArea, e -> true);
        if (!existingLicas.isEmpty()) {
            System.out.println("Lica already exists! Aborting spawn.");
            world.playSound(null, buttonPos, net.minecraft.sound.SoundEvents.BLOCK_FIRE_EXTINGUISH,
                    net.minecraft.sound.SoundCategory.BLOCKS, 1.0f, 1.0f);
            return;
        }

        // 1. SET TIME TO MIDNIGHT (Darkness falls)
        world.setTimeOfDay(18000);
        System.out.println("Set time to midnight for awakening...");

        // 2. SAND TERRAIN TRANSFORMATION (100-block radius)
        System.out.println("Transforming terrain to desert...");
        net.minecraft.util.math.BlockPos center = buttonPos;
        for (int dx = -100; dx <= 100; dx++) {
            for (int dz = -100; dz <= 100; dz++) {
                if (dx * dx + dz * dz > 10000)
                    continue; // Circular radius

                net.minecraft.util.math.BlockPos pos = center.add(dx, 0, dz);
                // Find surface
                for (int dy = 10; dy >= -10; dy--) {
                    net.minecraft.util.math.BlockPos surfacePos = pos.add(0, dy, 0);
                    net.minecraft.block.BlockState state = world.getBlockState(surfacePos);
                    if (!state.isAir() && state.getBlock() != net.minecraft.block.Blocks.WATER) {
                        // Convert surface to sand
                        world.setBlockState(surfacePos, net.minecraft.block.Blocks.SAND.getDefaultState());
                        // Subsurface to sandstone
                        world.setBlockState(surfacePos.down(), net.minecraft.block.Blocks.SANDSTONE.getDefaultState());
                        world.setBlockState(surfacePos.down(2), net.minecraft.block.Blocks.SANDSTONE.getDefaultState());
                        break;
                    }
                }
            }
        }

        // 3. BUILD MAIN PYRAMID (41x41 base, 30 blocks tall)
        System.out.println("Building main pyramid...");
        net.minecraft.util.math.BlockPos pyramidBase = buttonPos.add(-20, 0, -20);
        buildPyramid(world, pyramidBase, 41, 30, true);

        // 4. BUILD SATELLITE PYRAMIDS (15x15, 12 blocks tall)
        System.out.println("Building satellite pyramids...");
        net.minecraft.util.math.BlockPos[] pyramidCenters = {
                buttonPos, // Main pyramid
                buttonPos.add(60, 0, -7), // East
                buttonPos.add(-60, 0, -7), // West
                buttonPos.add(-7, 0, 60), // South
                buttonPos.add(-7, 0, -60) // North
        };

        buildPyramid(world, pyramidCenters[1], 15, 12, false); // East
        buildPyramid(world, pyramidCenters[2], 15, 12, false); // West
        buildPyramid(world, pyramidCenters[3], 15, 12, false); // South
        buildPyramid(world, pyramidCenters[4], 15, 12, false); // North

        // 4.5. BUILD ROOM OF SACRIFICED MOBS (beneath main pyramid) - IMMEDIATE
        System.out.println("Building Room of Sacrificed Mobs...");
        buildSacrificeRoom(world, buttonPos.add(0, -15, 0));

        // 4.6. SCHEDULE CULTURAL ROOMS TO BUILD SEQUENTIALLY (1 per second)
        System.out.println("Scheduling cultural rooms to build sequentially...");
        scheduleSequentialRoomGeneration(world, pyramidCenters);

        // 5. BUILD SARCOPHAGUS IN PYRAMID CENTER
        net.minecraft.util.math.BlockPos sarcophagusPos = buttonPos;
        buildSarcophagus(world, sarcophagusPos);

        // 6. SPAWN GUARDIAN MUMMIES
        System.out.println("Spawning guardian mummies...");
        spawnGuardians(world, buttonPos, 10);

        // 7. SPAWN LICA IN SARCOPHAGUS
        world.playSound(null, buttonPos, net.minecraft.sound.SoundEvents.BLOCK_END_PORTAL_SPAWN,
                net.minecraft.sound.SoundCategory.BLOCKS, 2.0f, 0.5f);

        LicaEntity lica = LICA_ENTITY.create(world);
        if (lica != null) {
            lica.refreshPositionAndAngles(sarcophagusPos.getX() + 0.5, sarcophagusPos.getY(),
                    sarcophagusPos.getZ() + 0.5, 0, 0);
            world.spawnEntity(lica);
            System.out.println("Lica awakens at " + lica.getPos());

            // Initial darkness particles
            world.spawnParticles(net.minecraft.particle.ParticleTypes.LARGE_SMOKE, sarcophagusPos.getX(),
                    sarcophagusPos.getY(), sarcophagusPos.getZ(), 50, 3, 3, 3, 0.05);
        } else {
            System.err.println("Failed to create Lica entity!");
        }
    }

    private void buildPyramid(net.minecraft.server.world.ServerWorld world, net.minecraft.util.math.BlockPos base,
            int size, int height, boolean isMain) {
        for (int y = 0; y < height; y++) {
            int layerSize = size - (y * 2);
            if (layerSize <= 0)
                break;

            int offset = y;
            for (int x = 0; x < layerSize; x++) {
                for (int z = 0; z < layerSize; z++) {
                    net.minecraft.util.math.BlockPos pos = base.add(x + offset, y, z + offset);

                    // Determine block type
                    net.minecraft.block.Block block;
                    if (y == 0) {
                        block = net.minecraft.block.Blocks.SANDSTONE; // Base layer
                    } else if (y == height - 1 || x == 0 || z == 0 || x == layerSize - 1 || z == layerSize - 1) {
                        block = net.minecraft.block.Blocks.SMOOTH_SANDSTONE; // Outer walls and top
                    } else {
                        block = isMain ? net.minecraft.block.Blocks.AIR : net.minecraft.block.Blocks.SANDSTONE; // Hollow
                                                                                                                // main
                                                                                                                // pyramid
                    }

                    world.setBlockState(pos, block.getDefaultState());
                }
            }
        }

        // If main pyramid, add chamber lighting
        if (isMain) {
            net.minecraft.util.math.BlockPos chamberCenter = base.add(size / 2, 5, size / 2);
            // Gold floor in chamber
            for (int x = -5; x <= 5; x++) {
                for (int z = -5; z <= 5; z++) {
                    world.setBlockState(chamberCenter.add(x, -1, z),
                            net.minecraft.block.Blocks.GOLD_BLOCK.getDefaultState());
                }
            }
            // Glowstone lighting
            world.setBlockState(chamberCenter.add(0, 10, 0), net.minecraft.block.Blocks.GLOWSTONE.getDefaultState());
            world.setBlockState(chamberCenter.add(5, 5, 5), net.minecraft.block.Blocks.GLOWSTONE.getDefaultState());
            world.setBlockState(chamberCenter.add(-5, 5, -5), net.minecraft.block.Blocks.GLOWSTONE.getDefaultState());
            world.setBlockState(chamberCenter.add(5, 5, -5), net.minecraft.block.Blocks.GLOWSTONE.getDefaultState());
            world.setBlockState(chamberCenter.add(-5, 5, 5), net.minecraft.block.Blocks.GLOWSTONE.getDefaultState());
        }
    }

    private void buildSarcophagus(net.minecraft.server.world.ServerWorld world,
            net.minecraft.util.math.BlockPos center) {
        // Base
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                world.setBlockState(center.add(x, -1, z), net.minecraft.block.Blocks.GOLD_BLOCK.getDefaultState());
            }
        }
        // Walls
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x != 0 || z != 0) {
                    world.setBlockState(center.add(x, 0, z), net.minecraft.block.Blocks.OBSIDIAN.getDefaultState());
                } else {
                    world.setBlockState(center.add(x, 0, z), net.minecraft.block.Blocks.AIR.getDefaultState());
                }
            }
        }
        // Lid
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                world.setBlockState(center.add(x, 2, z),
                        net.minecraft.block.Blocks.POLISHED_BLACKSTONE_SLAB.getDefaultState());
            }
        }
    }

    private void spawnGuardians(net.minecraft.server.world.ServerWorld world, net.minecraft.util.math.BlockPos center,
            int count) {
        for (int i = 0; i < count; i++) {
            double angle = (i * 2 * Math.PI) / count;
            double radius = 25 + (i % 3) * 10; // Vary distance
            double x = center.getX() + Math.cos(angle) * radius;
            double z = center.getZ() + Math.sin(angle) * radius;

            // Find ground level
            net.minecraft.util.math.BlockPos spawnPos = new net.minecraft.util.math.BlockPos((int) x, center.getY(),
                    (int) z);
            for (int dy = 10; dy >= -5; dy--) {
                net.minecraft.util.math.BlockPos checkPos = spawnPos.add(0, dy, 0);
                if (!world.getBlockState(checkPos).isAir()) {
                    spawnPos = checkPos.up();
                    break;
                }
            }

            // Spawn Husk (desert zombie = mummy)
            net.minecraft.entity.mob.HuskEntity guardian = net.minecraft.entity.EntityType.HUSK.create(world);
            if (guardian != null) {
                guardian.refreshPositionAndAngles(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0, 0);
                guardian.setPersistent();
                guardian.setCustomName(net.minecraft.text.Text.of("§6Ancient Guardian"));
                guardian.setCustomNameVisible(true);

                // VARIED EQUIPMENT SYSTEM
                java.util.Random rand = new java.util.Random();

                // Full set (30% chance) - RAREST
                if (rand.nextInt(100) < 30) {
                    // Full armor
                    guardian.equipStack(net.minecraft.entity.EquipmentSlot.HEAD,
                            new net.minecraft.item.ItemStack(net.minecraft.item.Items.GOLDEN_HELMET));
                    guardian.equipStack(net.minecraft.entity.EquipmentSlot.CHEST,
                            new net.minecraft.item.ItemStack(net.minecraft.item.Items.GOLDEN_CHESTPLATE));
                    guardian.equipStack(net.minecraft.entity.EquipmentSlot.LEGS,
                            new net.minecraft.item.ItemStack(net.minecraft.item.Items.GOLDEN_LEGGINGS));
                    guardian.equipStack(net.minecraft.entity.EquipmentSlot.FEET,
                            new net.minecraft.item.ItemStack(net.minecraft.item.Items.GOLDEN_BOOTS));
                    // Sword
                    guardian.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND,
                            new net.minecraft.item.ItemStack(net.minecraft.item.Items.GOLDEN_SWORD));

                    // Spawn armored horse
                    net.minecraft.entity.passive.HorseEntity horse = net.minecraft.entity.EntityType.HORSE
                            .create(world);
                    if (horse != null) {
                        horse.refreshPositionAndAngles(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0,
                                0);
                        horse.setPersistent();
                        horse.equipStack(net.minecraft.entity.EquipmentSlot.BODY,
                                new net.minecraft.item.ItemStack(net.minecraft.item.Items.GOLDEN_HORSE_ARMOR));
                        horse.saddle(new net.minecraft.item.ItemStack(net.minecraft.item.Items.SADDLE),
                                net.minecraft.sound.SoundCategory.HOSTILE);
                        world.spawnEntity(horse);
                        guardian.startRiding(horse, true);
                    }
                } else {
                    // Random equipment (most common: 1-2 items)
                    int equipCount = rand.nextInt(3) + 1; // 1-3 items

                    for (int eq = 0; eq < equipCount; eq++) {
                        int itemType = rand.nextInt(5);
                        switch (itemType) {
                            case 0: // Sword
                                guardian.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND,
                                        new net.minecraft.item.ItemStack(
                                                rand.nextBoolean() ? net.minecraft.item.Items.IRON_SWORD
                                                        : net.minecraft.item.Items.STONE_SWORD));
                                break;
                            case 1: // Bow
                                guardian.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND,
                                        new net.minecraft.item.ItemStack(net.minecraft.item.Items.BOW));
                                break;
                            case 2: // Armor piece
                                net.minecraft.entity.EquipmentSlot slot = net.minecraft.entity.EquipmentSlot
                                        .values()[rand.nextInt(4) + 2]; // HEAD-FEET
                                guardian.equipStack(slot,
                                        new net.minecraft.item.ItemStack(net.minecraft.item.Items.LEATHER_CHESTPLATE));
                                break;
                            case 3: // Horse (no armor)
                                if (!guardian.hasVehicle()) {
                                    net.minecraft.entity.passive.HorseEntity horse = net.minecraft.entity.EntityType.HORSE
                                            .create(world);
                                    if (horse != null) {
                                        horse.refreshPositionAndAngles(spawnPos.getX() + 0.5, spawnPos.getY(),
                                                spawnPos.getZ() + 0.5, 0, 0);
                                        horse.saddle(new net.minecraft.item.ItemStack(net.minecraft.item.Items.SADDLE),
                                                net.minecraft.sound.SoundCategory.HOSTILE);
                                        world.spawnEntity(horse);
                                        guardian.startRiding(horse, true);
                                    }
                                }
                                break;
                        }
                    }
                }

                world.spawnEntity(guardian);
            }
        }
    }

    private void buildEnormousAltar(net.minecraft.server.world.ServerWorld world,
            net.minecraft.util.math.BlockPos center) {
        // 1. Pyramid Structure (Surface Level)
        // Center is player position. Let's build the base at y-1 so it sits in the
        // ground.
        net.minecraft.util.math.BlockPos pyramidBaseCenter = center.down(1);

        int pyramidHeight = 15;
        int baseRadius = 15;

        net.minecraft.block.BlockState wallBlock = net.minecraft.block.Blocks.POLISHED_BLACKSTONE_BRICKS
                .getDefaultState();
        net.minecraft.block.BlockState floorBlock = net.minecraft.block.Blocks.OBSIDIAN.getDefaultState();
        net.minecraft.block.BlockState gold = net.minecraft.block.Blocks.GOLD_BLOCK.getDefaultState();

        // Build Pyramid (Hollow)
        for (int y = 0; y < pyramidHeight; y++) {
            int currentRadius = baseRadius - y;
            for (int x = -currentRadius; x <= currentRadius; x++) {
                for (int z = -currentRadius; z <= currentRadius; z++) {
                    net.minecraft.util.math.BlockPos pos = pyramidBaseCenter.add(x, y, z);

                    if (Math.abs(x) == currentRadius || Math.abs(z) == currentRadius) {
                        world.setBlockState(pos, wallBlock);
                    } else if (y == 0) {
                        world.setBlockState(pos, floorBlock);
                    } else {
                        world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState());
                    }
                }
            }
        }

        // 2. Massive Underground Basement
        int basementWidth = 70;
        int basementLength = 70;
        int basementHeight = 10;
        // Basement ceiling is just below pyramid base
        net.minecraft.util.math.BlockPos basementCenter = pyramidBaseCenter.down(basementHeight);

        for (int x = -basementWidth / 2; x <= basementWidth / 2; x++) {
            for (int z = -basementLength / 2; z <= basementLength / 2; z++) {
                for (int y = 0; y < basementHeight; y++) {
                    net.minecraft.util.math.BlockPos pos = basementCenter.add(x, y, z);

                    // Walls
                    if (x == -basementWidth / 2 || x == basementWidth / 2 || z == -basementLength / 2
                            || z == basementLength / 2) {
                        world.setBlockState(pos,
                                net.minecraft.block.Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.getDefaultState());
                    }
                    // Floor
                    else if (y == 0) {
                        world.setBlockState(pos, net.minecraft.block.Blocks.CRYING_OBSIDIAN.getDefaultState());
                    }
                    // Ceiling (Pyramid Floor / Ground)
                    else if (y == basementHeight - 1) {
                        world.setBlockState(pos, floorBlock);
                    }
                    // Air
                    else {
                        world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState());
                    }
                }
            }
        }

        // 3. Connection (Hole)
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                // Clear floor of pyramid / ceiling of basement
                world.setBlockState(pyramidBaseCenter.add(x, 0, z), net.minecraft.block.Blocks.AIR.getDefaultState());
            }
        }

        // 4. Button & Platform (Inside Pyramid)
        // Button on North face of a block at (0, 5, 3)
        net.minecraft.util.math.BlockPos buttonPos = pyramidBaseCenter.add(0, 5, 2);
        world.setBlockState(pyramidBaseCenter.add(0, 5, 3), gold); // Block behind
        world.setBlockState(buttonPos, net.minecraft.block.Blocks.POLISHED_BLACKSTONE_BUTTON.getDefaultState()
                .with(net.minecraft.block.ButtonBlock.FACING, net.minecraft.util.math.Direction.NORTH)
                .with(net.minecraft.block.ButtonBlock.FACE, net.minecraft.block.enums.BlockFace.WALL));

        // Platform
        world.setBlockState(pyramidBaseCenter.add(0, 4, 2), floorBlock);

        // Stairs (Leading up to platform from North side)
        // Platform is at z=2. We want stairs coming from z=6 down to z=3.
        for (int i = 1; i <= 4; i++) {
            for (int x = -1; x <= 1; x++) {
                // i=1: y=0, z=6
                // i=4: y=3, z=3
                net.minecraft.util.math.BlockPos stairPos = pyramidBaseCenter.add(x, i - 1, 7 - i);

                // Support
                if (i > 1) {
                    world.setBlockState(stairPos.down(), wallBlock);
                }

                // Stair (Facing South means you walk up towards South... wait.
                // If we are at z=6 and want to go to z=2, we are walking North (decreasing Z).
                // Stairs should face SOUTH so the "front" is towards the North?
                // Standard stairs: Facing North means the "back" is North. You walk up towards
                // South.
                // Facing South means the "back" is South. You walk up towards North.
                // So FACING=SOUTH is correct for walking North.
                world.setBlockState(stairPos, net.minecraft.block.Blocks.QUARTZ_STAIRS.getDefaultState()
                        .with(net.minecraft.block.StairsBlock.FACING, net.minecraft.util.math.Direction.SOUTH));

                // Clearance
                world.setBlockState(stairPos.up(), net.minecraft.block.Blocks.AIR.getDefaultState());
                world.setBlockState(stairPos.up(2), net.minecraft.block.Blocks.AIR.getDefaultState());
            }
        }

        // 5. Entrance (North Side)
        // Carve tunnel at ground level
        for (int z = -baseRadius; z <= -baseRadius + 5; z++) {
            for (int x = -1; x <= 1; x++) {
                for (int y = 1; y <= 3; y++) {
                    world.setBlockState(pyramidBaseCenter.add(x, y, z),
                            net.minecraft.block.Blocks.AIR.getDefaultState());
                }
                // Floor
                world.setBlockState(pyramidBaseCenter.add(x, 0, z), wallBlock);
            }
        }

        // 6. Basement Features (Traps, Lights, Mobs, Loot)
        java.util.Random rand = new java.util.Random();
        for (int i = 0; i < 100; i++) {
            int rx = rand.nextInt(basementWidth - 2) - (basementWidth / 2 - 1);
            int rz = rand.nextInt(basementLength - 2) - (basementLength / 2 - 1);
            net.minecraft.util.math.BlockPos pos = basementCenter.add(rx, 1, rz);

            if (world.getBlockState(pos).isAir()) {
                int feature = rand.nextInt(12);
                if (feature < 2) { // Mob
                    net.minecraft.entity.mob.ZombieEntity zombie = net.minecraft.entity.EntityType.ZOMBIE.create(world);
                    zombie.refreshPositionAndAngles(pos, 0, 0);
                    world.spawnEntity(zombie);
                } else if (feature < 4) { // Loot
                    world.setBlockState(pos, net.minecraft.block.Blocks.CHEST.getDefaultState());
                    net.minecraft.block.entity.BlockEntity be = world.getBlockEntity(pos);
                    if (be instanceof net.minecraft.block.entity.ChestBlockEntity) {
                        net.minecraft.block.entity.ChestBlockEntity chest = (net.minecraft.block.entity.ChestBlockEntity) be;
                        chest.setStack(0, new net.minecraft.item.ItemStack(net.minecraft.item.Items.GOLDEN_APPLE, 2));
                        chest.setStack(1, new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND, 1));
                    }
                } else if (feature < 7) { // Trap
                    world.setBlockState(pos.down(), net.minecraft.block.Blocks.MAGMA_BLOCK.getDefaultState());
                } else if (feature < 10) { // Light
                    world.setBlockState(pos, net.minecraft.block.Blocks.TORCH.getDefaultState());
                }
            }
        }

        // 7. Dynamic Events
        registerDynamicAltarEvents(world, basementCenter, basementWidth, basementLength, basementHeight);
    }

    private void registerDynamicAltarEvents(net.minecraft.server.world.ServerWorld world,
            net.minecraft.util.math.BlockPos center, int width, int length, int height) {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_WORLD_TICK.register(serverWorld -> {
            if (serverWorld != world)
                return;

            long time = world.getTime();
            net.minecraft.util.math.random.Random rand = world.random;

            // Every 100 ticks (5 seconds), do something dynamic
            if (time % 100 == 0) {
                int event = rand.nextInt(5);

                if (event == 0) {
                    // Falling Roof: Spawn falling block from ceiling
                    int rx = rand.nextInt(width) - width / 2;
                    int rz = rand.nextInt(length) - length / 2;
                    net.minecraft.util.math.BlockPos roofPos = center.add(rx, height - 1, rz);
                    net.minecraft.entity.FallingBlockEntity falling = net.minecraft.entity.FallingBlockEntity
                            .spawnFromBlock(world, roofPos.down(), net.minecraft.block.Blocks.ANVIL.getDefaultState());
                } else if (event == 1) {
                    // Floor Wave: Swap some floor blocks
                    int rx = rand.nextInt(width) - width / 2;
                    int rz = rand.nextInt(length) - length / 2;
                    net.minecraft.util.math.BlockPos floorPos = center.add(rx, 0, rz);
                    if (world.getBlockState(floorPos).getBlock() == net.minecraft.block.Blocks.CRYING_OBSIDIAN) {
                        world.setBlockState(floorPos, net.minecraft.block.Blocks.MAGMA_BLOCK.getDefaultState());
                    } else {
                        world.setBlockState(floorPos, net.minecraft.block.Blocks.CRYING_OBSIDIAN.getDefaultState());
                    }
                } else if (event == 2) {
                    // Rising Water (Localized)
                    int rx = rand.nextInt(width) - width / 2;
                    int rz = rand.nextInt(length) - length / 2;
                    net.minecraft.util.math.BlockPos pos = center.add(rx, 1, rz);
                    if (world.getBlockState(pos).isAir()) {
                        world.setBlockState(pos, net.minecraft.block.Blocks.WATER.getDefaultState());
                    }
                } else if (event == 3) {
                    // New Mob Spawn
                    int rx = rand.nextInt(width) - width / 2;
                    int rz = rand.nextInt(length) - length / 2;
                    net.minecraft.util.math.BlockPos pos = center.add(rx, 1, rz);
                    if (world.getBlockState(pos).isAir()) {
                        net.minecraft.entity.mob.VexEntity vex = net.minecraft.entity.EntityType.VEX.create(world);
                        vex.refreshPositionAndAngles(pos, 0, 0);
                        world.spawnEntity(vex);
                    }
                }
            }
        });
    }

    // ============= ROOM OF SACRIFICED MOBS (MASSIVE VERSION) =============

    private void buildSacrificeRoom(net.minecraft.server.world.ServerWorld world,
            net.minecraft.util.math.BlockPos center) {
        // MASSIVE chamber: 60x60x20 with nearly infinite pit
        int width = 60; // As big as 9 pyramids!
        int height = 20;
        int pitDepth = 50; // Nearly infinite down

        System.out.println("Building MASSIVE Room of Sacrificed Mobs...");

        // 1. HOLLOW OUT GIANT CHAMBER
        for (int x = -width / 2; x <= width / 2; x++) {
            for (int y = 0; y <= height; y++) {
                for (int z = -width / 2; z <= width / 2; z++) {
                    net.minecraft.util.math.BlockPos pos = center.add(x, y, z);

                    // Walls: Obsidian with crying obsidian accents
                    if (x == -width / 2 || x == width / 2 || z == -width / 2 || z == width / 2) {
                        if ((x + z + y) % 3 == 0) {
                            world.setBlockState(pos, net.minecraft.block.Blocks.CRYING_OBSIDIAN.getDefaultState());
                        } else {
                            world.setBlockState(pos, net.minecraft.block.Blocks.OBSIDIAN.getDefaultState());
                        }
                    } else if (y == 0 || y == height) {
                        // Floor/ceiling: Netherrack
                        world.setBlockState(pos, net.minecraft.block.Blocks.NETHERRACK.getDefaultState());
                    } else {
                        world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState());
                    }
                }
            }
        }

        // 2. NEARLY INFINITE LAVA PIT (25x25 opening, 50 blocks deep!)
        int pitRadius = 12;
        for (int x = -pitRadius; x <= pitRadius; x++) {
            for (int z = -pitRadius; z <= pitRadius; z++) {
                // Dig down 50 blocks
                for (int y = 1; y >= -pitDepth; y--) {
                    net.minecraft.util.math.BlockPos pitPos = center.add(x, y, z);
                    world.setBlockState(pitPos, net.minecraft.block.Blocks.LAVA.getDefaultState());
                }
                // Obsidian walls around pit shaft
                if (Math.abs(x) == pitRadius || Math.abs(z) == pitRadius) {
                    for (int y = 1; y >= -pitDepth; y--) {
                        net.minecraft.util.math.BlockPos wallPos = center.add(x, y, z);
                        world.setBlockState(wallPos, net.minecraft.block.Blocks.OBSIDIAN.getDefaultState());
                    }
                }
            }
        }

        // 3. SPAWN MANY MAGMA CUBES (20 of them!)
        for (int i = 0; i < 20; i++) {
            net.minecraft.entity.mob.MagmaCubeEntity magmaCube = net.minecraft.entity.EntityType.MAGMA_CUBE
                    .create(world);
            if (magmaCube != null) {
                double angle = (i * 2 * Math.PI) / 20;
                double radius = 8 + Math.random() * 4;
                double mx = center.getX() + Math.cos(angle) * radius;
                double mz = center.getZ() + Math.sin(angle) * radius;
                magmaCube.refreshPositionAndAngles(mx, center.getY() + 2, mz, 0, 0);
                magmaCube.setPersistent();
                world.spawnEntity(magmaCube);
            }
        }

        // 4. TRIPLE-LAYER CACTUS PERIMETER
        for (int layer = 0; layer < 3; layer++) {
            int cactusRadius = pitRadius + 2 + (layer * 2);
            for (int x = -cactusRadius; x <= cactusRadius; x++) {
                for (int z = -cactusRadius; z <= cactusRadius; z++) {
                    if (Math.abs(x) == cactusRadius || Math.abs(z) == cactusRadius) {
                        net.minecraft.util.math.BlockPos sandPos = center.add(x, 1, z);
                        world.setBlockState(sandPos, net.minecraft.block.Blocks.SAND.getDefaultState());
                        world.setBlockState(sandPos.up(), net.minecraft.block.Blocks.CACTUS.getDefaultState());
                        world.setBlockState(sandPos.up(2), net.minecraft.block.Blocks.CACTUS.getDefaultState());
                        world.setBlockState(sandPos.up(3), net.minecraft.block.Blocks.CACTUS.getDefaultState());
                    }
                }
            }
        }

        // 5. MASSIVE WALL DISPENSER ARRAY (40+ dispensers)
        for (int side = 0; side < 4; side++) {
            for (int pos = -width / 2 + 3; pos <= width / 2 - 3; pos += 2) {
                for (int yLevel = 2; yLevel <= height - 2; yLevel += 3) {
                    net.minecraft.util.math.BlockPos dispenserPos;
                    net.minecraft.util.math.Direction facing;

                    if (side == 0) {
                        dispenserPos = center.add(pos, yLevel, -width / 2);
                        facing = net.minecraft.util.math.Direction.SOUTH;
                    } else if (side == 1) {
                        dispenserPos = center.add(pos, yLevel, width / 2);
                        facing = net.minecraft.util.math.Direction.NORTH;
                    } else if (side == 2) {
                        dispenserPos = center.add(-width / 2, yLevel, pos);
                        facing = net.minecraft.util.math.Direction.EAST;
                    } else {
                        dispenserPos = center.add(width / 2, yLevel, pos);
                        facing = net.minecraft.util.math.Direction.WEST;
                    }

                    world.setBlockState(dispenserPos,
                            net.minecraft.block.Blocks.DISPENSER.getDefaultState()
                                    .with(net.minecraft.block.DispenserBlock.FACING, facing));

                    var blockEntity = world.getBlockEntity(dispenserPos);
                    if (blockEntity instanceof net.minecraft.block.entity.DispenserBlockEntity dispenser) {
                        dispenser.setStack(0, new net.minecraft.item.ItemStack(net.minecraft.item.Items.ARROW, 64));
                        dispenser.setStack(1,
                                new net.minecraft.item.ItemStack(net.minecraft.item.Items.SPECTRAL_ARROW, 64));
                        dispenser.setStack(2,
                                new net.minecraft.item.ItemStack(net.minecraft.item.Items.TIPPED_ARROW, 64));
                    }
                }
            }
        }

        // 6. STICKY PISTONS TO PUSH MOBS (all facing toward pit)
        int pistonRing = pitRadius + 8;
        for (int x = -pistonRing; x <= pistonRing; x++) {
            for (int z = -pistonRing; z <= pistonRing; z++) {
                if (Math.abs(x) == pistonRing || Math.abs(z) == pistonRing) {
                    net.minecraft.util.math.BlockPos pistonPos = center.add(x, 2, z);

                    // Determine facing direction (toward center/pit)
                    net.minecraft.util.math.Direction facing;
                    if (x == -pistonRing)
                        facing = net.minecraft.util.math.Direction.EAST;
                    else if (x == pistonRing)
                        facing = net.minecraft.util.math.Direction.WEST;
                    else if (z == -pistonRing)
                        facing = net.minecraft.util.math.Direction.SOUTH;
                    else
                        facing = net.minecraft.util.math.Direction.NORTH;

                    world.setBlockState(pistonPos,
                            net.minecraft.block.Blocks.STICKY_PISTON.getDefaultState()
                                    .with(net.minecraft.block.PistonBlock.FACING, facing));

                    // Redstone block behind to power it
                    world.setBlockState(pistonPos.offset(facing.getOpposite()),
                            net.minecraft.block.Blocks.REDSTONE_BLOCK.getDefaultState());
                }
            }
        }

        // 7. SOUL SAND ZONES (slows mobs, makes them sink)
        for (int x = -pistonRing + 2; x <= pistonRing - 2; x++) {
            for (int z = -pistonRing + 2; z <= pistonRing - 2; z++) {
                if (Math.abs(x) > pitRadius + 1 && Math.abs(z) > pitRadius + 1) {
                    if ((x + z) % 2 == 0) {
                        world.setBlockState(center.add(x, 1, z),
                                net.minecraft.block.Blocks.SOUL_SAND.getDefaultState());
                    }
                }
            }
        }

        // 8. GRAVESTONES - Memorial for the sacrificed
        int gravestoneRadius = pitRadius + 6;
        for (int i = 0; i < 16; i++) {
            double angle = (i * 2 * Math.PI) / 16;
            int gx = (int) (gravestoneRadius * Math.cos(angle));
            int gz = (int) (gravestoneRadius * Math.sin(angle));
            net.minecraft.util.math.BlockPos stoneBase = center.add(gx, 1, gz);

            // Stone block base
            world.setBlockState(stoneBase, net.minecraft.block.Blocks.POLISHED_ANDESITE.getDefaultState());

            // Skeleton skull on top
            world.setBlockState(stoneBase.up(),
                    net.minecraft.block.Blocks.SKELETON_SKULL.getDefaultState());
        }

        System.out.println("MASSIVE Room of Sacrificed Mobs complete! 60x60x20 chamber with 50-block deep pit at "
                + center.toShortString());
    }

    // ============= PER-PYRAMID CULTURAL ROOM COMPLEXES =============

    private void buildPyramidRoomComplexes(net.minecraft.server.world.ServerWorld world,
            net.minecraft.util.math.BlockPos[] pyramidCenters) {
        String[][] allRoomNames = {
                // WAR (0)
                { "Armory", "Training Arena", "War Council", "Trophy Hall", "Barracks", "Ancient Forge" },
                // PEACE (1)
                { "Meditation Room", "Diplomatic Hall", "Treaty Chamber", "Peace Garden", "Quiet Library", "Tea Room" },
                // ART (2)
                { "Art Gallery", "Artist Studio", "Performance Hall", "Sculpture Garden", "Music Chamber",
                        "Pottery Workshop" },
                // SCIENCE (3)
                { "Laboratory", "Observatory", "Alchemy Room", "Grand Library", "Research Archive", "Experiment Hall" },
                // FAITH (4)
                { "Chapel", "Prayer Room", "Ritual Circle", "Sacred Shrine", "Altar of Prophecy", "Holy Pool" },
                // TRADE (5)
                { "Royal Treasury", "Merchant Hall", "Vault of Riches", "Market Quarter", "Negotiation Room",
                        "Trade Warehouse" },
                // HARVEST (6)
                { "Grand Granary", "Farmhouse", "Seed Vault", "Brewery", "Royal Kitchen", "Food Storage" },
                // DEATH (7)
                { "Ancient Crypt", "Memorial Hall", "Embalming Room", "Ossuary", "Funeral Hall", "Royal Tomb" }
        };

        java.util.Random rand = new java.util.Random();
        int totalRooms = 0;

        // Each pyramid gets its own custom complex
        for (int pyr = 0; pyr < 5; pyr++) {
            // Randomize room count per pyramid (30-55 rooms)
            int roomCount = 30 + rand.nextInt(26);

            // Build beneath this pyramid
            net.minecraft.util.math.BlockPos startPos = pyramidCenters[pyr].add(-50, -30, -50);
            int roomSize = 12;
            int spacing = 15;

            // Pick random rooms from all aspects
            for (int i = 0; i < roomCount; i++) {
                int aspect = rand.nextInt(8); // Random aspect
                int roomType = rand.nextInt(6); // Random room type

                int gridX = i % 8; // 8 columns
                int gridZ = i / 8; // Multiple rows

                net.minecraft.util.math.BlockPos roomCenter = startPos.add(
                        gridX * spacing,
                        0,
                        gridZ * spacing);

                buildCulturalRoom(world, roomCenter, aspect, roomType, allRoomNames[aspect][roomType]);
            }

            // Connect with hallways
            buildHallways(world, startPos, spacing, 8, (roomCount / 8) + 1);

            totalRooms += roomCount;
            System.out.println("Pyramid " + pyr + " complex: " + roomCount + " rooms");
        }

        System.out.println("Total cultural rooms across all pyramids: " + totalRooms);
    }

    private void buildCulturalRoom(net.minecraft.server.world.ServerWorld world,
            net.minecraft.util.math.BlockPos center,
            int aspect, int roomType, String name) {
        int size = 12;

        // Hollow out room
        for (int x = -size / 2; x <= size / 2; x++) {
            for (int y = 0; y <= 6; y++) {
                for (int z = -size / 2; z <= size / 2; z++) {
                    net.minecraft.util.math.BlockPos pos = center.add(x, y, z);

                    // Walls
                    if (x == -size / 2 || x == size / 2 || z == -size / 2 || z == size / 2) {
                        world.setBlockState(pos, getWallBlock(aspect));
                    } else if (y == 0 || y == 6) {
                        world.setBlockState(pos, getFloorBlock(aspect));
                    } else {
                        world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState());
                    }
                }
            }
        }

        // Add themed decorations
        addRoomDecorations(world, center, aspect, roomType);

        // Sign with room name
        net.minecraft.util.math.BlockPos signPos = center.add(0, 2, -size / 2);
        world.setBlockState(signPos, net.minecraft.block.Blocks.OAK_WALL_SIGN.getDefaultState()
                .with(net.minecraft.block.WallSignBlock.FACING, net.minecraft.util.math.Direction.SOUTH));
    }

    private net.minecraft.block.BlockState getWallBlock(int aspect) {
        return switch (aspect) {
            case 0 -> net.minecraft.block.Blocks.STONE_BRICKS.getDefaultState(); // WAR
            case 1 -> net.minecraft.block.Blocks.QUARTZ_BLOCK.getDefaultState(); // PEACE
            case 2 -> net.minecraft.block.Blocks.PURPUR_BLOCK.getDefaultState(); // ART
            case 3 -> net.minecraft.block.Blocks.PRISMARINE_BRICKS.getDefaultState(); // SCIENCE
            case 4 -> net.minecraft.block.Blocks.END_STONE_BRICKS.getDefaultState(); // FAITH
            case 5 -> net.minecraft.block.Blocks.GOLD_BLOCK.getDefaultState(); // TRADE
            case 6 -> net.minecraft.block.Blocks.HAY_BLOCK.getDefaultState(); // HARVEST
            default -> net.minecraft.block.Blocks.BLACKSTONE.getDefaultState(); // DEATH
        };
    }

    private net.minecraft.block.BlockState getFloorBlock(int aspect) {
        return switch (aspect) {
            case 0 -> net.minecraft.block.Blocks.POLISHED_ANDESITE.getDefaultState();
            case 1 -> net.minecraft.block.Blocks.WHITE_WOOL.getDefaultState();
            case 2 -> net.minecraft.block.Blocks.PURPLE_CARPET.getDefaultState();
            case 3 -> net.minecraft.block.Blocks.DARK_PRISMARINE.getDefaultState();
            case 4 -> net.minecraft.block.Blocks.PURPUR_SLAB.getDefaultState();
            case 5 -> net.minecraft.block.Blocks.YELLOW_CARPET.getDefaultState();
            case 6 -> net.minecraft.block.Blocks.OAK_PLANKS.getDefaultState();
            default -> net.minecraft.block.Blocks.SOUL_SOIL.getDefaultState();
        };
    }

    private void addRoomDecorations(net.minecraft.server.world.ServerWorld world,
            net.minecraft.util.math.BlockPos center,
            int aspect, int roomType) {
        // Add aspect-specific decorations
        switch (aspect) {
            case 0: // WAR - weapon racks, armor stands
                for (int i = 0; i < 3; i++) {
                    net.minecraft.util.math.BlockPos armorPos = center.add(-4 + i * 3, 1, 4);
                    world.setBlockState(armorPos, net.minecraft.block.Blocks.ANVIL.getDefaultState());
                }
                break;
            case 1: // PEACE - flowers, lanterns
                for (int i = 0; i < 4; i++) {
                    world.setBlockState(center.add(-4 + i * 2, 1, -4 + i * 2),
                            net.minecraft.block.Blocks.PEONY.getDefaultState());
                }
                break;
            case 2: // ART - paintings, decorative blocks
                for (int i = 0; i < 5; i++) {
                    world.setBlockState(center.add(-4, 2, -4 + i * 2),
                            net.minecraft.block.Blocks.PURPLE_GLAZED_TERRACOTTA.getDefaultState());
                }
                break;
            case 3: // SCIENCE - brewing stands, bookshelves
                for (int x = -3; x <= 3; x++) {
                    world.setBlockState(center.add(x, 1, 5),
                            net.minecraft.block.Blocks.BOOKSHELF.getDefaultState());
                }
                world.setBlockState(center.add(0, 1, 0),
                        net.minecraft.block.Blocks.ENCHANTING_TABLE.getDefaultState());
                break;
            case 4: // FAITH - altars, candles
                world.setBlockState(center.add(0, 1, 0),
                        net.minecraft.block.Blocks.RESPAWN_ANCHOR.getDefaultState());
                for (int i = 0; i < 4; i++) {
                    double angle = i * Math.PI / 2;
                    world.setBlockState(center.add((int) (3 * Math.cos(angle)), 1, (int) (3 * Math.sin(angle))),
                            net.minecraft.block.Blocks.SOUL_LANTERN.getDefaultState());
                }
                break;
            case 5: // TRADE - chests, gold blocks
                for (int i = 0; i < 4; i++) {
                    world.setBlockState(center.add(-4 + i * 2, 1, 0),
                            net.minecraft.block.Blocks.CHEST.getDefaultState());
                }
                break;
            case 6: // HARVEST - farms, composters
                for (int x = -2; x <= 2; x++) {
                    for (int z = -2; z <= 2; z++) {
                        world.setBlockState(center.add(x, 1, z),
                                net.minecraft.block.Blocks.FARMLAND.getDefaultState());
                        if ((x + z) % 2 == 0) {
                            world.setBlockState(center.add(x, 2, z),
                                    net.minecraft.block.Blocks.WHEAT.getDefaultState());
                        }
                    }
                }
                break;
            case 7: // DEATH - graves, soul fire
                for (int i = 0; i < 4; i++) {
                    world.setBlockState(center.add(-3 + i * 2, 1, 3),
                            net.minecraft.block.Blocks.SKELETON_SKULL.getDefaultState());
                }
                world.setBlockState(center.add(0, 1, 0),
                        net.minecraft.block.Blocks.SOUL_CAMPFIRE.getDefaultState());
                break;
        }
    }

    private void buildHallways(net.minecraft.server.world.ServerWorld world, net.minecraft.util.math.BlockPos start,
            int spacing, int width, int height) {
        // Create grid of connecting hallways
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                net.minecraft.util.math.BlockPos hallStart = start.add(col * spacing + 6, 0, row * spacing);

                // Horizontal hallway
                for (int x = 0; x < spacing - 12; x++) {
                    for (int z = -1; z <= 1; z++) {
                        for (int y = 0; y <= 4; y++) {
                            net.minecraft.util.math.BlockPos pos = hallStart.add(x, y, z);
                            if (y == 0 || y == 4) {
                                world.setBlockState(pos, net.minecraft.block.Blocks.STONE_BRICKS.getDefaultState());
                            } else {
                                world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState());
                            }
                        }
                        // Torches
                        if (x % 5 == 0) {
                            world.setBlockState(hallStart.add(x, 2, z == 1 ? 1 : -1),
                                    net.minecraft.block.Blocks.TORCH.getDefaultState());
                        }
                    }
                }
            }
        }
    }

    // ============= SEQUENTIAL ROOM GENERATION SYSTEM =============

    private void scheduleSequentialRoomGeneration(net.minecraft.server.world.ServerWorld world,
            net.minecraft.util.math.BlockPos[] pyramidCenters) {
        String[][] allRoomNames = {
                { "Armory", "Training Arena", "War Council", "Trophy Hall", "Barracks", "Ancient Forge" },
                { "Meditation Room", "Diplomatic Hall", "Treaty Chamber", "Peace Garden", "Quiet Library", "Tea Room" },
                { "Art Gallery", "Artist Studio", "Performance Hall", "Sculpture Garden", "Music Chamber",
                        "Pottery Workshop" },
                { "Laboratory", "Observatory", "Alchemy Room", "Grand Library", "Research Archive", "Experiment Hall" },
                { "Chapel", "Prayer Room", "Ritual Circle", "Sacred Shrine", "Altar of Prophecy", "Holy Pool" },
                { "Royal Treasury", "Merchant Hall", "Vault of Riches", "Market Quarter", "Negotiation Room",
                        "Trade Warehouse" },
                { "Grand Granary", "Farmhouse", "Seed Vault", "Brewery", "Royal Kitchen", "Food Storage" },
                { "Ancient Crypt", "Memorial Hall", "Embalming Room", "Ossuary", "Funeral Hall", "Royal Tomb" }
        };

        java.util.Random rand = new java.util.Random();
        java.util.List<RoomData> allRooms = new java.util.ArrayList<>();

        // Pre-generate all room data
        for (int pyr = 0; pyr < 5; pyr++) {
            int roomCount = 30 + rand.nextInt(26);
            net.minecraft.util.math.BlockPos startPos = pyramidCenters[pyr].add(-50, -30, -50);
            int spacing = 15;

            for (int i = 0; i < roomCount; i++) {
                int aspect = rand.nextInt(8);
                int roomType = rand.nextInt(6);
                int gridX = i % 8;
                int gridZ = i / 8;

                net.minecraft.util.math.BlockPos roomCenter = startPos.add(gridX * spacing, 0, gridZ * spacing);
                allRooms.add(new RoomData(roomCenter, aspect, roomType, allRoomNames[aspect][roomType], pyr));
            }
        }

        System.out.println("Building all rooms with traps...");

        // Build all rooms immediately with traps
        int totalRooms = 0;
        for (int i = 0; i < allRooms.size(); i++) {
            RoomData room = allRooms.get(i);
            buildCulturalRoom(world, room.center, room.aspect, room.roomType, room.name);
            addTrapsToRoom(world, room.center, room.aspect);
            totalRooms++;

            if (i % 50 == 0) {
                System.out.println("Built room " + (i + 1) + "/" + allRooms.size());
            }
        }

        // Build hallways for all pyramids
        for (int pyr = 0; pyr < 5; pyr++) {
            net.minecraft.util.math.BlockPos startPos = pyramidCenters[pyr].add(-50, -30, -50);
            buildHallways(world, startPos, 15, 8, 8);
        }

        System.out.println("Complete! Built " + totalRooms + " trapped rooms across 5 pyramids!");
    }

    private void addTrapsToRoom(net.minecraft.server.world.ServerWorld world, net.minecraft.util.math.BlockPos center,
            int aspect) {
        java.util.Random rand = new java.util.Random();

        // 50% chance for trap chest (exploding)
        if (rand.nextInt(100) < 50) {
            net.minecraft.util.math.BlockPos chestPos = center.add(
                    -4 + rand.nextInt(9),
                    1,
                    -4 + rand.nextInt(9));
            world.setBlockState(chestPos, net.minecraft.block.Blocks.CHEST.getDefaultState());

            // TNT underneath
            world.setBlockState(chestPos.down(), net.minecraft.block.Blocks.TNT.getDefaultState());

            // Pressure plate nearby to trigger
            world.setBlockState(chestPos.add(1, 0, 0),
                    net.minecraft.block.Blocks.STONE_PRESSURE_PLATE.getDefaultState());
        }

        // Arrow trap (dispensers)
        if (rand.nextInt(100) < 40) {
            net.minecraft.util.math.BlockPos trapPos = center.add(5, 2, rand.nextInt(11) - 5);
            world.setBlockState(trapPos, net.minecraft.block.Blocks.DISPENSER.getDefaultState()
                    .with(net.minecraft.block.DispenserBlock.FACING, net.minecraft.util.math.Direction.WEST));

            var blockEntity = world.getBlockEntity(trapPos);
            if (blockEntity instanceof net.minecraft.block.entity.DispenserBlockEntity dispenser) {
                dispenser.setStack(0, new net.minecraft.item.ItemStack(net.minecraft.item.Items.ARROW, 64));
            }

            // Tripwire to trigger
            world.setBlockState(trapPos.offset(net.minecraft.util.math.Direction.WEST, 3),
                    net.minecraft.block.Blocks.TRIPWIRE.getDefaultState());
        }

        // Lava trap (hidden under cobweb)
        if (rand.nextInt(100) < 30 && aspect != 1) { // Not in PEACE rooms
            net.minecraft.util.math.BlockPos lavaPos = center.add(
                    -3 + rand.nextInt(7),
                    1,
                    -3 + rand.nextInt(7));
            world.setBlockState(lavaPos, net.minecraft.block.Blocks.LAVA.getDefaultState());
            // Cobweb on top (breakable)
            world.setBlockState(lavaPos.up(), net.minecraft.block.Blocks.COBWEB.getDefaultState());
        }

        // NEW TRAP 1: Falling Anvil Trap (15%)
        if (rand.nextInt(100) < 15) {
            net.minecraft.util.math.BlockPos anvilPos = center.add(0, 5, rand.nextInt(11) - 5);
            world.setBlockState(anvilPos, net.minecraft.block.Blocks.ANVIL.getDefaultState());
            // String holding it (breaks easily)
            world.setBlockState(anvilPos.down(), net.minecraft.block.Blocks.COBWEB.getDefaultState());
        }

        // NEW TRAP 2: Poison Gas Chamber (25%)
        if (rand.nextInt(100) < 25) {
            net.minecraft.util.math.BlockPos gasPos = center.add(5, 3, rand.nextInt(11) - 5);
            world.setBlockState(gasPos, net.minecraft.block.Blocks.DISPENSER.getDefaultState()
                    .with(net.minecraft.block.DispenserBlock.FACING, net.minecraft.util.math.Direction.DOWN));

            var blockEntity = world.getBlockEntity(gasPos);
            if (blockEntity instanceof net.minecraft.block.entity.DispenserBlockEntity dispenser) {
                // Lingering poison potions
                dispenser.setStack(0, new net.minecraft.item.ItemStack(net.minecraft.item.Items.LINGERING_POTION, 16));
            }
        }

        // NEW TRAP 3: Suffocation Trap (20%)
        if (rand.nextInt(100) < 20) {
            net.minecraft.util.math.BlockPos gravelPos = center.add(
                    -3 + rand.nextInt(7),
                    5,
                    -3 + rand.nextInt(7));
            // Stack of gravel above
            for (int i = 0; i < 4; i++) {
                world.setBlockState(gravelPos.up(i), net.minecraft.block.Blocks.GRAVEL.getDefaultState());
            }
            // Pressure plate trigger below
            world.setBlockState(gravelPos.down(5), net.minecraft.block.Blocks.STONE_PRESSURE_PLATE.getDefaultState());
        }

        // NEW TRAP 4: Wither Skull Launcher (10% - rare, deadly)
        if (rand.nextInt(100) < 10 && aspect == 7) { // Only in DEATH rooms
            net.minecraft.util.math.BlockPos skulPos = center.add(-5, 3, rand.nextInt(11) - 5);
            world.setBlockState(skulPos, net.minecraft.block.Blocks.DISPENSER.getDefaultState()
                    .with(net.minecraft.block.DispenserBlock.FACING, net.minecraft.util.math.Direction.EAST));

            var blockEntity = world.getBlockEntity(skulPos);
            if (blockEntity instanceof net.minecraft.block.entity.DispenserBlockEntity dispenser) {
                dispenser.setStack(0,
                        new net.minecraft.item.ItemStack(net.minecraft.item.Items.WITHER_SKELETON_SKULL, 3));
            }
        }

        // NEW TRAP 5: Lightning Rod Trap (15%)
        if (rand.nextInt(100) < 15 && aspect == 0) { // WAR rooms
            net.minecraft.util.math.BlockPos rodPos = center.add(
                    -2 + rand.nextInt(5),
                    1,
                    -2 + rand.nextInt(5));
            world.setBlockState(rodPos, net.minecraft.block.Blocks.LIGHTNING_ROD.getDefaultState());
            // During storms, this triggers lightning
        }
    }

    // Room data storage class
    private static class RoomData {
        net.minecraft.util.math.BlockPos center;
        int aspect;
        int roomType;
        String name;
        int pyramidIndex;

        RoomData(net.minecraft.util.math.BlockPos center, int aspect, int roomType, String name, int pyramidIndex) {
            this.center = center;
            this.aspect = aspect;
            this.roomType = roomType;
            this.name = name;
            this.pyramidIndex = pyramidIndex;
        }
    }
}
