package com.mirdagames.licamod.item;

import com.mirdagames.licamod.LicaMod;
import com.mirdagames.licamod.entity.LicaEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class LicaLocatorItem extends Item {
    public LicaLocatorItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            // Find nearest Lica
            List<LicaEntity> licas = world.getEntitiesByClass(LicaEntity.class,
                    new Box(user.getBlockPos()).expand(5000), // Search within 5000 blocks
                    entity -> true);

            Vec3d targetPos;
            String label;

            if (licas.isEmpty()) {
                // Fallback to Altar position
                targetPos = new Vec3d(50, 10, 50);
                label = "Altar Signal (Lica not detected)";
            } else {
                targetPos = licas.get(0).getPos();
                label = "Lica Signal";
            }

            Vec3d direction = targetPos.subtract(user.getPos()).normalize();
            double distance = user.getPos().distanceTo(targetPos);

            String dirStr = getDirectionString(direction);
            String coords = String.format("(%d, %d, %d)", (int) targetPos.x, (int) targetPos.y, (int) targetPos.z);
            user.sendMessage(Text.of("§e" + label + ": " + (int) distance + "m " + dirStr + " at " + coords), true);

            // Visual "Rug" Path
            // Spawn particles along the ground towards the target
            for (int i = 1; i <= 20; i++) { // 20 blocks distance
                double d = i * 1.0;
                double targetX = user.getX() + direction.x * d;
                double targetZ = user.getZ() + direction.z * d;

                // Find ground height at this x,z (simple approximation: start at player y and
                // go down/up)
                // Since we are on server, we can use world.getTopY? Or just spawn at player Y
                // for now if flying.
                // Let's try to spawn at the block below the player's current Y level projected
                // out,
                // or use world.getTopPosition if available.

                // Using world.getTopY is safer for "rug" effect on surface.
                // Heightmap.Type.MOTION_BLOCKING gives the top opaque block.
                int groundY = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, (int) targetX,
                        (int) targetZ);

                world.addParticle(net.minecraft.particle.ParticleTypes.FLAME,
                        targetX,
                        groundY + 0.1, // Slightly above ground
                        targetZ,
                        0, 0, 0);
            }
        }
        return TypedActionResult.success(user.getStackInHand(hand));
    }

    private String getDirectionString(Vec3d dir) {
        if (Math.abs(dir.x) > Math.abs(dir.z)) {
            return dir.x > 0 ? "East" : "West";
        } else {
            return dir.z > 0 ? "South" : "North";
        }
    }
}
