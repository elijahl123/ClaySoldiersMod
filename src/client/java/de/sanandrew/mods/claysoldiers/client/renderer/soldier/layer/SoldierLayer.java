/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.client.soldier.ISoldierRender;
import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

/**
 * Base class for everything a soldier wears.
 */
abstract class SoldierLayer
        extends RenderLayer<SoldierRenderState, HumanoidModel<SoldierRenderState>>
{
    static final int WHITE = -1;

    SoldierLayer(ISoldierRender renderer) {
        super(renderer);
    }

    @Override
    public final void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, SoldierRenderState state, float yRot, float xRot) {
        if( state.soldier != null ) {
            this.submit(state.soldier, state, poseStack, collector);
        }
    }

    abstract void submit(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector);

    static void submitModel(Model<? super SoldierRenderState> model, Identifier texture, int color, int order, SoldierRenderState state, PoseStack poseStack,
                            SubmitNodeCollector collector)
    {
        renderColoredCutoutModel(model, texture, poseStack, collector, state.lightCoords, state, color, order);
    }

    static Identifier wearableTexture(String name) {
        return CsmConstants.id("textures/entities/wearables/" + name + ".png");
    }
}
