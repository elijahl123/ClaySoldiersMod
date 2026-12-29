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
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;

public class LayerLeatherArmor
        extends SoldierLayer
{
    private static final Identifier TEXTURE_LEATHER = wearableTexture("leather");
    private static final Identifier TEXTURE_RABBIT_HIDE = wearableTexture("rabbithide");
    private static final Identifier TEXTURE_PADDING = wearableTexture("padding");

    private final HumanoidModel<SoldierRenderState> modelArmor;
    private final HumanoidModel<SoldierRenderState> modelPadding;

    public LayerLeatherArmor(ISoldierRender renderer) {
        super(renderer);
        this.modelArmor = renderer.createSoldierModel(CsmModelLayers.SOLDIER_LEATHER_ARMOR);
        this.modelPadding = renderer.createSoldierModel(CsmModelLayers.SOLDIER_WOOL_PADDING);
    }

    @Override
    void submit(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if( soldier.hasUpgrade(Upgrades.MC_LEATHER, EnumUpgradeType.MISC) ) {
            submitModel(this.modelArmor, TEXTURE_LEATHER, WHITE, 1, state, poseStack, collector);
        } else if( soldier.hasUpgrade(Upgrades.MC_RABBITHIDE, EnumUpgradeType.MISC) ) {
            submitModel(this.modelArmor, TEXTURE_RABBIT_HIDE, WHITE, 1, state, poseStack, collector);
        }

        ISoldierUpgradeInst wool = soldier.getUpgradeInstance(Upgrades.EM_WOOL, EnumUpgradeType.ENHANCEMENT);
        if( wool != null ) {
            DyeColor color = DyeColor.byId(wool.getNbtData().getIntOr("color", DyeColor.WHITE.getId()));
            submitModel(this.modelPadding, TEXTURE_PADDING, CommonColors.TEXTURE_TINT_COLORS.pick(color), 2, state, poseStack, collector);
        }
    }
}
