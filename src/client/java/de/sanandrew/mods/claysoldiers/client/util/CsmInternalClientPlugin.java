/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.util;

import de.sanandrew.mods.claysoldiers.api.client.ICsmClientPlugin;
import de.sanandrew.mods.claysoldiers.api.client.IRenderHookRegistry;
import de.sanandrew.mods.claysoldiers.api.client.event.ClayModelRotationEvent;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.ILexiconRegistry;
import de.sanandrew.mods.claysoldiers.api.client.soldier.ISoldierRender;
import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.client.gui.lexicon.LexiconGroupInfo;
import de.sanandrew.mods.claysoldiers.client.gui.lexicon.LexiconGroupMisc;
import de.sanandrew.mods.claysoldiers.client.gui.lexicon.LexiconGroupMounts;
import de.sanandrew.mods.claysoldiers.client.gui.lexicon.LexiconGroupSoldiers;
import de.sanandrew.mods.claysoldiers.client.gui.lexicon.LexiconGroupUpgrades;
import de.sanandrew.mods.claysoldiers.client.model.CsmModelLayers;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.RenderHookBody;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer.LayerBodyOverlay;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer.LayerCape;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer.LayerCrown;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer.LayerGoggles;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer.LayerHeldItem;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer.LayerLeatherArmor;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer.LayerLilyPants;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer.LayerMagmaCreamCharge;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.Resources;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;

public class CsmInternalClientPlugin
        implements ICsmClientPlugin
{
    @Override
    public void registerCsmClientEvents() {
        ClayModelRotationEvent.EVENT.register(CsmInternalClientPlugin::rotateArms);
    }

    @Override
    public void registerSoldierRenderLayer(ISoldierRender renderer) {
        renderer.addRenderLayer(new LayerHeldItem(renderer));
        renderer.addRenderLayer(new LayerGoggles(renderer));
        renderer.addRenderLayer(new LayerLeatherArmor(renderer));
        renderer.addRenderLayer(new LayerMagmaCreamCharge(renderer));
        renderer.addRenderLayer(new LayerCrown(renderer));
        renderer.addRenderLayer(new LayerBodyOverlay(renderer, CsmModelLayers.SOLDIER_GUNPOWDER, Resources.ENTITY_WEARABLE_GUNPOWDER.resource,
                                                     Upgrades.MC_GUNPOWDER, EnumUpgradeType.MISC, 1));
        renderer.addRenderLayer(new LayerCape(renderer));
        renderer.addRenderLayer(new LayerLilyPants(renderer));
        renderer.addRenderLayer(new LayerBodyOverlay(renderer, CsmModelLayers.SOLDIER_GOLD_HOODIE, Resources.ENTITY_WEARABLE_GOLD_HOODIE.resource,
                                                     Upgrades.EM_GOLDINGOT, EnumUpgradeType.ENHANCEMENT, 2));
    }

    @Override
    public void registerSoldierRenderHook(IRenderHookRegistry registry) {
        registry.registerSoldierHook(new RenderHookBody(Minecraft.getInstance().getItemModelResolver()));
    }

    @Override
    public void registerLexicon(ILexiconRegistry registry) {
        LexiconGroupSoldiers.register(registry);
        LexiconGroupUpgrades.register(registry);
        LexiconGroupMounts.register(registry);
        LexiconGroupMisc.register(registry);
        LexiconGroupInfo.register(registry);
    }

    private static void rotateArms(HumanoidModel<SoldierRenderState> model, SoldierRenderState state) {
        ISoldier<?> soldier = state.soldier;
        if( soldier == null ) {
            return;
        }

        if( soldier.hasUpgrade(Upgrades.MC_FEATHER, EnumUpgradeType.MISC) && !state.onGround ) {
            model.leftArm.xRot += Mth.PI;
            model.rightArm.xRot += Mth.PI;
        } else if( soldier.hasMainHandUpgrade() ) {
            model.getArm(state.mainArm).xRot -= 0.25F;
        } else if( soldier.hasOffHandUpgrade() ) {
            model.getArm(state.mainArm.getOpposite()).xRot -= 0.25F;
        }
    }
}
