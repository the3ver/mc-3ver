package net.frank.mc3ver.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.frank.mc3ver.Mc3verMod;
import net.frank.mc3ver.dragon.PearDragon;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

final class PearDragonRenderer extends MobRenderer<PearDragon, PearDragonRenderState, PearDragonModel> {

    private static final Identifier YOUNG_TEXTURE = Mc3verMod.id("textures/entity/pear_dragon.png");
    private static final Identifier GROWN_TEXTURE = Mc3verMod.id("textures/entity/pear_dragon_grown.png");

    private final PearDragonModel youngModel;
    private final PearDragonModel grownModel;

    PearDragonRenderer(EntityRendererProvider.Context context) {
        super(context, new PearDragonModel(context.bakeLayer(PearDragonClient.YOUNG_LAYER)), 0.4f);
        this.youngModel = model;
        this.grownModel = new PearDragonModel(context.bakeLayer(PearDragonClient.GROWN_LAYER));
        addLayer(new PearDragonDyeLayer(this));
    }

    @Override
    public void submit(
            PearDragonRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        model = state.grown ? grownModel : youngModel;
        super.submit(state, pose, collector, camera);
    }

    @Override
    public PearDragonRenderState createRenderState() {
        return new PearDragonRenderState();
    }

    @Override
    public void extractRenderState(PearDragon dragon, PearDragonRenderState state, float partialTicks) {
        super.extractRenderState(dragon, state, partialTicks);
        state.wingSpread = dragon.wingSpread(partialTicks);
        state.grown = dragon.isGrown();
        state.dye = dragon.getDye();
        state.saddled = dragon.isSaddled();
    }

    @Override
    public Identifier getTextureLocation(PearDragonRenderState state) {
        return state.grown ? GROWN_TEXTURE : YOUNG_TEXTURE;
    }
}
