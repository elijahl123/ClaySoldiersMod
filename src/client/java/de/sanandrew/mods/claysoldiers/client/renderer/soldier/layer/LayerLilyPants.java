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

public class LayerLilyPants
        extends SoldierLayer
{
    private static final Identifier TEXTURE = wearableTexture("lilypants");

    private final HumanoidModel<SoldierRenderState> model;

    public LayerLilyPants(ISoldierRender renderer) {
        super(renderer);
        this.model = renderer.createSoldierModel(CsmModelLayers.SOLDIER_LILY_PANTS);
    }

    @Override
    void submit(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if( soldier.hasUpgrade(Upgrades.MC_LILYPAD, EnumUpgradeType.MISC) ) {
            submitModel(this.model, TEXTURE, WHITE, 1, state, poseStack, collector);
        }
    }
}
