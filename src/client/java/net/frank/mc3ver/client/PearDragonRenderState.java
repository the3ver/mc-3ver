package net.frank.mc3ver.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

final class PearDragonRenderState extends LivingEntityRenderState {
    /** 0 = Flügel angelegt, 1 = ausgebreitet. */
    float wingSpread;

    boolean grown;
    boolean saddled;
}
