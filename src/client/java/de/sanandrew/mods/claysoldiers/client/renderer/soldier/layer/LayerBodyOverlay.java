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

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/**
 * Renders an additional texture on the whole body of a soldier who has a certain upgrade.
 */
public class LayerBodyOverlay
        extends SoldierLayer
{
    private final HumanoidModel<SoldierRenderState> model;
    private final Identifier texture;
    private final UUID upgradeId;
    private final EnumUpgradeType upgradeType;
    private final int order;

    public LayerBodyOverlay(ISoldierRender renderer, ModelLayerLocation layer, Identifier texture, UUID upgradeId, EnumUpgradeType upgradeType, int order) {
        super(renderer);
        this.model = renderer.createSoldierModel(layer);
        this.texture = texture;
        this.upgradeId = upgradeId;
        this.upgradeType = upgradeType;
        this.order = order;
    }

    @Override
    void submit(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if( soldier.hasUpgrade(this.upgradeId, this.upgradeType) ) {
            submitModel(this.model, this.texture, WHITE, this.order, state, poseStack, collector);
        }
    }
}
