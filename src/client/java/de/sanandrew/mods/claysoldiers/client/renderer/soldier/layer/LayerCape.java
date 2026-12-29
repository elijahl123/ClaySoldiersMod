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
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.client.model.CsmModelLayers;
import de.sanandrew.mods.claysoldiers.client.model.accessory.ModelCape;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.Resources;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;

public class LayerCape
        extends SoldierLayer
{
    private final ModelCape model;

    public LayerCape(ISoldierRender renderer) {
        super(renderer);
        this.model = new ModelCape(renderer.getModelSet().bakeLayer(CsmModelLayers.SOLDIER_CAPE));
    }

    @Override
    void submit(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if( soldier.hasUpgrade(Upgrades.MC_DIAMOND, EnumUpgradeType.MISC) || soldier.hasUpgrade(Upgrades.MC_DIAMONDBLOCK, EnumUpgradeType.MISC) ) {
            submitModel(this.model, Resources.ENTITY_WEARABLE_CAPE_DIAMOND.resource, WHITE, 1, state, poseStack, collector);
        } else if( soldier.hasUpgrade(Upgrades.MC_PAPER, EnumUpgradeType.MISC) ) {
            ISoldierUpgradeInst powder = soldier.getUpgradeInstance(Upgrades.MC_CONCRETEPOWDER, EnumUpgradeType.MISC);
            int color = powder == null ? WHITE : CommonColors.TEXTURE_TINT_COLORS.pick(DyeColor.byId(powder.getNbtData().getIntOr("color", DyeColor.WHITE.getId())));
            submitModel(this.model, Resources.ENTITY_WEARABLE_CAPE_PAPER.resource, color, 1, state, poseStack, collector);
        }
    }
}
