package net.frank.mc3ver.client;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.frank.mc3ver.Mc3verMod;
import net.frank.mc3ver.dragon.ModPearDragon;
import net.minecraft.client.model.geom.ModelLayerLocation;

final class PearDragonClient {

    static final ModelLayerLocation YOUNG_LAYER = new ModelLayerLocation(Mc3verMod.id("pear_dragon"), "main");
    static final ModelLayerLocation GROWN_LAYER = new ModelLayerLocation(Mc3verMod.id("pear_dragon_grown"), "main");

    private PearDragonClient() {}

    static void register() {
        ModelLayerRegistry.registerModelLayer(YOUNG_LAYER, PearDragonModel::createYoungLayer);
        ModelLayerRegistry.registerModelLayer(GROWN_LAYER, PearDragonModel::createGrownLayer);
        EntityRendererRegistry.register(ModPearDragon.PEAR_DRAGON, PearDragonRenderer::new);
    }
}
