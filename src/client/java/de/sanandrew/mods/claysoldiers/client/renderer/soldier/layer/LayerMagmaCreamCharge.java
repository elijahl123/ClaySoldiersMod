/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer;

import de.sanandrew.mods.claysoldiers.api.client.soldier.ISoldierRender;
import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.client.model.CsmModelLayers;
import de.sanandrew.mods.claysoldiers.registry.effect.Effects;
import de.sanandrew.mods.claysoldiers.registry.upgrade.misc.UpgradeMagmaCream;
import de.sanandrew.mods.claysoldiers.util.Resources;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;

/**
 * Renders the charge around a soldier who is about to explode. It turns from green to red while the time runs out.
 */
public class LayerMagmaCreamCharge
        extends SoldierLayer
{
    private final HumanoidModel<SoldierRenderState> model;

    public LayerMagmaCreamCharge(ISoldierRender renderer) {
        super(renderer);
        this.model = renderer.createSoldierModel(CsmModelLayers.SOLDIER_CHARGE);
    }

    @Override
    void submit(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if( soldier.hasEffect(Effects.TIME_BOMB) ) {
            float timeLeft = Math.clamp(soldier.getEffectDurationLeft(Effects.TIME_BOMB) / (float) UpgradeMagmaCream.MAX_TIME_DETONATION, 0.0F, 1.0F);
            float offset = state.ageInTicks * 0.01F % 1.0F;
            int color = ARGB.colorFromFloat(1.0F, 0.5F * (1.0F - timeLeft), 0.5F * timeLeft, 0.0F);

            collector.order(3).submitModel(this.model, state, poseStack, RenderTypes.energySwirl(Resources.LIGHTNING_OVERLAY.resource, offset, offset), state.lightCoords,
                                           OverlayTexture.NO_OVERLAY, color, null, state.outlineColor);
        }
    }
}
