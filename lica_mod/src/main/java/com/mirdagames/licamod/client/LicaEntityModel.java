package com.mirdagames.licamod.client;

import com.mirdagames.licamod.LicaMod;
import com.mirdagames.licamod.entity.LicaEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class LicaEntityModel extends EntityModel<LicaEntity> {
        public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(
                        Identifier.of(LicaMod.MOD_ID, "lica"), "main");
        private final ModelPart root;
        private final ModelPart head;
        private final ModelPart body;
        private final ModelPart leftWing;
        private final ModelPart rightWing;

        public LicaEntityModel(ModelPart root) {
                this.root = root;
                this.head = root.getChild("head");
                this.body = root.getChild("body");
                this.leftWing = root.getChild("left_wing");
                this.rightWing = root.getChild("right_wing");
        }

        public static TexturedModelData getTexturedModelData() {
                ModelData modelData = new ModelData();
                ModelPartData modelPartData = modelData.getRoot();

                // Head
                modelPartData.addChild("head",
                                ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                                ModelTransform.pivot(0.0F, 0.0F, 0.0F));

                // Body
                modelPartData.addChild("body",
                                ModelPartBuilder.create().uv(16, 16).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                                ModelTransform.pivot(0.0F, 0.0F, 0.0F));

                // Wings (Vex-like)
                modelPartData.addChild("left_wing",
                                ModelPartBuilder.create().uv(0, 32).cuboid(0.0F, 0.0F, 0.0F, 20.0F, 12.0F, 1.0F),
                                ModelTransform.pivot(4.0F, 1.0F, 2.0F));
                modelPartData.addChild("right_wing",
                                ModelPartBuilder.create().uv(0, 32).mirrored().cuboid(-20.0F, 0.0F, 0.0F, 20.0F, 12.0F,
                                                1.0F),
                                ModelTransform.pivot(-4.0F, 1.0F, 2.0F));

                return TexturedModelData.of(modelData, 64, 64);
        }

        @Override
        public void setAngles(LicaEntity entity, float limbAngle, float limbDistance, float animationProgress,
                        float headYaw, float headPitch) {
                this.head.yaw = headYaw * 0.017453292F;
                this.head.pitch = headPitch * 0.017453292F;

                // Flapping animation
                this.leftWing.roll = 0.47123894F
                                + net.minecraft.util.math.MathHelper.cos(animationProgress * 0.8F) * 3.1415927F * 0.05F;
                this.rightWing.roll = -0.47123894F
                                - net.minecraft.util.math.MathHelper.cos(animationProgress * 0.8F) * 3.1415927F * 0.05F;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
                root.render(matrices, vertices, light, overlay, color);
        }
}
