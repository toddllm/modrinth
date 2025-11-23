package com.mirdagames.licamod.client;

import com.mirdagames.licamod.LicaMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;

public class LicaModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(LicaMod.LICA_ENTITY, LicaEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(LicaEntityModel.LAYER_LOCATION,
                LicaEntityModel::getTexturedModelData);
    }
}
