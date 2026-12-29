/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.mount;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

public class LayerGeckoSpots
        extends RenderLayer<MountRenderState, EntityModel<MountRenderState>>
{
    public LayerGeckoSpots(RenderLayerParent<MountRenderState, EntityModel<MountRenderState>> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, MountRenderState state, float yRot, float xRot) {
        if( state.spotsTexture != null ) {
            coloredCutoutModelCopyLayerRender(this.getParentModel(), state.spotsTexture, poseStack, collector, lightCoords, state, -1, 1);
        }
    }
}
