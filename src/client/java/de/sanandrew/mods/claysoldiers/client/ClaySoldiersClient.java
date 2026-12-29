/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client;

import de.sanandrew.mods.claysoldiers.api.client.ICsmClientPlugin;
import de.sanandrew.mods.claysoldiers.client.eventhandler.ClientEventHandler;
import de.sanandrew.mods.claysoldiers.client.gui.lexicon.LexiconRecipes;
import de.sanandrew.mods.claysoldiers.client.gui.lexicon.LexiconRegistry;
import de.sanandrew.mods.claysoldiers.client.model.CsmModelLayers;
import de.sanandrew.mods.claysoldiers.client.model.item.ItemModelRegistry;
import de.sanandrew.mods.claysoldiers.client.model.mount.ModelClayHorse;
import de.sanandrew.mods.claysoldiers.client.model.mount.ModelSmallMount;
import de.sanandrew.mods.claysoldiers.client.renderer.mount.RenderClayMount;
import de.sanandrew.mods.claysoldiers.client.renderer.projectile.RenderProjectile;
import de.sanandrew.mods.claysoldiers.client.renderer.soldier.RenderClaySoldier;
import de.sanandrew.mods.claysoldiers.client.util.ClientProxy;
import de.sanandrew.mods.claysoldiers.client.util.CsmInternalClientPlugin;
import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.network.packet.PacketParticle;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncEffects;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncRecipes;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncUpgrades;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public class ClaySoldiersClient
        implements ClientModInitializer
{
    public static final List<ICsmClientPlugin> PLUGINS = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        ClaySoldiersMod.proxy = new ClientProxy();

        PLUGINS.add(new CsmInternalClientPlugin());
        PLUGINS.addAll(FabricLoader.getInstance().getEntrypoints(ICsmClientPlugin.ENTRYPOINT, ICsmClientPlugin.class));

        CsmModelLayers.register();
        registerRenderers();
        ItemModelRegistry.initialize();
        registerPacketHandlers();
        ClientEventHandler.initialize();

        PLUGINS.forEach(ICsmClientPlugin::registerCsmClientEvents);
        PLUGINS.forEach(plugin -> plugin.registerLexicon(LexiconRegistry.INSTANCE));
    }

    private static void registerRenderers() {
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.CLAY_SOLDIER, RenderClaySoldier::new);

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.PROJECTILE_GRAVEL, context -> new RenderProjectile<>(context, Blocks.GRAVEL));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.PROJECTILE_SNOW, context -> new RenderProjectile<>(context, Blocks.SNOW_BLOCK));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.PROJECTILE_FIRECHARGE, context -> new RenderProjectile<>(context, Blocks.MAGMA_BLOCK));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.PROJECTILE_EMERALD, context -> new RenderProjectile<>(context, Blocks.EMERALD_BLOCK));

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.MOUNT_HORSE,
                                 context -> new RenderClayMount<>(context, new ModelClayHorse(context.bakeLayer(CsmModelLayers.MOUNT_HORSE)), 0.2F));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.MOUNT_PEGASUS, RenderClayMount.Pegasus::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.MOUNT_TURTLE,
                                 context -> new RenderClayMount<>(context, ModelSmallMount.turtle(context.bakeLayer(CsmModelLayers.MOUNT_TURTLE)), 0.2F));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.MOUNT_BUNNY,
                                 context -> new RenderClayMount<>(context, ModelSmallMount.woolBunny(context.bakeLayer(CsmModelLayers.MOUNT_BUNNY)), 0.1F));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.MOUNT_GECKO, RenderClayMount.Gecko::new);
    }

    private static void registerPacketHandlers() {
        ClientPlayNetworking.registerGlobalReceiver(PacketParticle.TYPE, (payload, context) -> payload.handle(context.player().level()));
        ClientPlayNetworking.registerGlobalReceiver(PacketSyncUpgrades.TYPE, (payload, context) -> payload.handle(context.player().level()));
        ClientPlayNetworking.registerGlobalReceiver(PacketSyncRecipes.TYPE, (payload, context) -> LexiconRecipes.setRecipes(payload.recipes()));
        ClientPlayNetworking.registerGlobalReceiver(PacketSyncEffects.TYPE, (payload, context) -> payload.handle(context.player().level()));
    }
}
