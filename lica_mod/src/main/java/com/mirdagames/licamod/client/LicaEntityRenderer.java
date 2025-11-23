package com.mirdagames.licamod.client;

import com.mirdagames.licamod.LicaMod;
import com.mirdagames.licamod.entity.LicaEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class LicaEntityRenderer extends MobEntityRenderer<LicaEntity, LicaEntityModel> {

    public LicaEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new LicaEntityModel(context.getPart(LicaEntityModel.LAYER_LOCATION)), 0.5f);
    }

    @Override
    public Identifier getTexture(LicaEntity entity) {
        return Identifier.of(LicaMod.MOD_ID, "textures/entity/lica.png");
    }
}
