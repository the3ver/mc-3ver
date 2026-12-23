package net.frank.mc3ver.client;

import net.frank.mc3ver.Mc3verMod;
import net.frank.mc3ver.dragon.PearDragon;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

final class PearDragonRenderer extends MobRenderer<PearDragon, PearDragonRenderState, PearDragonModel> {

    private static final Identifier TEXTURE = Mc3verMod.id("textures/entity/pear_dragon.png");

    PearDragonRenderer(EntityRendererProvider.Context context) {
        super(context, new PearDragonModel(context.bakeLayer(PearDragonClient.LAYER)), 0.4f);
    }

    @Override
    public PearDragonRenderState createRenderState() {
        return new PearDragonRenderState();
    }

    @Override
    public void extractRenderState(PearDragon dragon, PearDragonRenderState state, float partialTicks) {
        super.extractRenderState(dragon, state, partialTicks);
        state.wingSpread = dragon.wingSpread(partialTicks);
        state.saddled = dragon.isSaddled();
    }

    @Override
    public Identifier getTextureLocation(PearDragonRenderState state) {
        return TEXTURE;
    }
}
