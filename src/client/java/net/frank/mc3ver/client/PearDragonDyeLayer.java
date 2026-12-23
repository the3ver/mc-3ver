package net.frank.mc3ver.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.frank.mc3ver.Mc3verMod;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

/** Färbt Nackenkamm, Flügel- und Schwanzblattrand des ausgewachsenen Drachen; die Textur enthält nur diese Teile. */
final class PearDragonDyeLayer extends RenderLayer<PearDragonRenderState, PearDragonModel> {

    private static final Identifier TEXTURE = Mc3verMod.id("textures/entity/pear_dragon_grown_dye.png");

    PearDragonDyeLayer(RenderLayerParent<PearDragonRenderState, PearDragonModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(
            PoseStack pose,
            SubmitNodeCollector collector,
            int light,
            PearDragonRenderState state,
            float yRot,
            float xRot) {
        if (state.grown && state.dye != null) {
            coloredCutoutModelCopyLayerRender(
                    getParentModel(), TEXTURE, pose, collector, light, state, state.dye.getTextureDiffuseColor(), 1);
        }
    }
}
