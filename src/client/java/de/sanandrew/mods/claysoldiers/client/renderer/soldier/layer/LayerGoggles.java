/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer;

import de.sanandrew.mods.claysoldiers.api.client.soldier.ISoldierRender;
import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;
import de.sanandrew.mods.claysoldiers.api.client.soldier.WornItem;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.client.model.CsmModelLayers;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumMap;
import java.util.Map;

public class LayerGoggles
        extends SoldierLayer
{
    private static final Identifier TEXTURE = wearableTexture("goggles");

    private final HumanoidModel<SoldierRenderState> model;
    private final WornItem glass;
    private final Map<DyeColor, WornItem> stainedGlass = new EnumMap<>(DyeColor.class);

    public LayerGoggles(ISoldierRender renderer) {
        super(renderer);
        this.model = renderer.createSoldierModel(CsmModelLayers.SOLDIER_GOGGLES);
        this.glass = renderer.createWornItem(() -> new ItemStack(Items.GLASS));
        for( DyeColor color : DyeColor.values() ) {
            this.stainedGlass.put(color, renderer.createWornItem(() -> new ItemStack(Items.STAINED_GLASS.pick(color))));
        }
    }

    @Override
    void submit(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        ISoldierUpgradeInst goggles = soldier.getUpgradeInstance(Upgrades.MC_GLASS, EnumUpgradeType.MISC);
        if( goggles != null ) {
            submitModel(this.model, TEXTURE, WHITE, 1, state, poseStack, collector);

            WornItem glass = goggles.getNbtData().getByte("color").map(color -> this.stainedGlass.get(DyeColor.byId(color))).orElse(this.glass);
            poseStack.pushPose();
            this.getParentModel().translateToHead(poseStack);
            glass.submit(state, poseStack, collector, 0.15D, -0.3D, -0.1825D, 0.0F, 0.0F, 0.0F, 0.375F);
            glass.submit(state, poseStack, collector, -0.15D, -0.3D, -0.1825D, 0.0F, 0.0F, 0.0F, 0.375F);
            poseStack.popPose();
        }
    }
}
