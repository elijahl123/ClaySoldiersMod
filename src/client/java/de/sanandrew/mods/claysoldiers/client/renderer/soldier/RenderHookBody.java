/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.soldier;

import de.sanandrew.mods.claysoldiers.api.client.ISoldierRenderHook;
import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;
import de.sanandrew.mods.claysoldiers.api.client.soldier.WornItem;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RenderHookBody
        implements ISoldierRenderHook
{
    private static final int COLOR_EGG = ARGB.white(0.35F);

    private final WornItem feather;

    public RenderHookBody(ItemModelResolver modelResolver) {
        this.feather = new WornItem(modelResolver, () -> new ItemStack(Items.FEATHER));
    }

    @Override
    public int getPriority() {
        return 0;
    }

    @Override
    public void renderModelPre(SoldierRenderState state, PoseStack poseStack) {
        ISoldier<?> soldier = state.soldier;

        if( soldier.hasUpgrade(Upgrades.MC_EGG, EnumUpgradeType.MISC) ) {
            state.translucentBody = true;
            state.bodyColor = COLOR_EGG;
        } else if( soldier.getSoldierTeam().getName().contains("glass") ) {
            state.translucentBody = true;
        }

        if( soldier.hasUpgrade(Upgrades.MC_GLOWSTONE, EnumUpgradeType.MISC) ) {
            state.lightCoords = LightCoordsUtil.pack(15, LightCoordsUtil.sky(state.lightCoords));
        } else if( soldier.hasUpgrade(Upgrades.MC_ENDERPEARL, EnumUpgradeType.MISC) ) {
            state.lightCoords = LightCoordsUtil.pack(8, 0);
        }

        if( soldier.hasUpgrade(Upgrades.CR_IRONINGOT, EnumUpgradeType.CORE) ) {
            poseStack.translate(0.0F, -0.2F, 0.0F);
            poseStack.scale(1.2F, 1.2F, 1.2F);
        }
    }

    @Override
    public void renderModelPost(SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if( state.soldier.hasUpgrade(Upgrades.MC_FEATHER, EnumUpgradeType.MISC) && !state.onGround ) {
            this.feather.submit(state, poseStack, collector, 0.0D, -0.55D, 0.1D, 90.0F, 0.0F, 125.0F, 1.75F);
        }
    }
}
