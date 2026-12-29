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
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.client.model.CsmModelLayers;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class LayerCrown
        extends SoldierLayer
{
    private static final Identifier TEXTURE = wearableTexture("crown");
    private static final int COLOR_DIAMOND = ARGB.colorFromFloat(1.0F, 0.0F, 0.9F, 1.0F);
    private static final int COLOR_GOLD = ARGB.colorFromFloat(1.0F, 1.0F, 0.9F, 0.0F);

    private final HumanoidModel<SoldierRenderState> model;

    public LayerCrown(ISoldierRender renderer) {
        super(renderer);
        this.model = renderer.createSoldierModel(CsmModelLayers.SOLDIER_CROWN);
    }

    @Override
    void submit(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if( soldier.hasUpgrade(Upgrades.MC_DIAMOND, EnumUpgradeType.MISC) || soldier.hasUpgrade(Upgrades.MC_DIAMONDBLOCK, EnumUpgradeType.MISC) ) {
            submitModel(this.model, TEXTURE, COLOR_DIAMOND, 1, state, poseStack, collector);
        } else if( soldier.hasUpgrade(Upgrades.MC_GOLDNUGGET, EnumUpgradeType.MISC) ) {
            submitModel(this.model, TEXTURE, COLOR_GOLD, 1, state, poseStack, collector);
        }
    }
}
