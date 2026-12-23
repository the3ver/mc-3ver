package net.frank.mc3ver.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.DyeColor;
import org.jspecify.annotations.Nullable;

final class PearDragonRenderState extends LivingEntityRenderState {
    /** 0 = Flügel angelegt, 1 = ausgebreitet. */
    float wingSpread;

    @Nullable
    DyeColor dye;

    boolean grown;
    boolean saddled;
}
