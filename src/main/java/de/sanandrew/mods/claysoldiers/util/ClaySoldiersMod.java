/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.util;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.ICsmPlugin;
import de.sanandrew.mods.claysoldiers.api.attribute.CsmMobAttributes;
import de.sanandrew.mods.claysoldiers.config.CsmConfig;
import de.sanandrew.mods.claysoldiers.crafting.CraftingRecipes;
import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.eventhandler.LivingEventHandler;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.network.PacketManager;
import de.sanandrew.mods.claysoldiers.network.datasync.DataSerializerUUID;
import de.sanandrew.mods.claysoldiers.registry.CsmDataComponents;
import de.sanandrew.mods.claysoldiers.registry.DispenserBehaviorRegistry;
import de.sanandrew.mods.claysoldiers.registry.effect.EffectRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.List;

public class ClaySoldiersMod
        implements ModInitializer
{
    /** Gets replaced by the client. */
    public static CommonProxy proxy = new CommonProxy();

    @Override
    public void onInitialize() {
        CsmConfig.initialize();

        List<ICsmPlugin> plugins = new ArrayList<>();
        plugins.add(new CsmInternalPlugin());
        plugins.addAll(FabricLoader.getInstance().getEntrypoints(CsmConstants.PLUGIN_ENTRYPOINT, ICsmPlugin.class));

        CsmMobAttributes.initialize();
        CsmDataComponents.initialize();
        DataSerializerUUID.initialize();
        DispenserBehaviorRegistry.initialize();

        plugins.forEach(plugin -> plugin.registerTeams(TeamRegistry.INSTANCE));

        ItemRegistry.initialize();
        CsmCreativeTabs.initialize();
        EntityRegistry.initialize();
        PacketManager.initialize();
        CraftingRecipes.initialize();

        plugins.forEach(plugin -> plugin.registerUpgrades(UpgradeRegistry.INSTANCE));
        plugins.forEach(plugin -> plugin.registerEffects(EffectRegistry.INSTANCE));

        LivingEventHandler.initialize();
        plugins.forEach(ICsmPlugin::registerCsmEvents);
    }
}
