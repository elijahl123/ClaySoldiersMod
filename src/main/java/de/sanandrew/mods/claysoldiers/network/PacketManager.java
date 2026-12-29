/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.network;

import de.sanandrew.mods.claysoldiers.network.packet.PacketParticle;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSwitchDisruptorState;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncEffects;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncRecipes;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncUpgrades;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class PacketManager
{
    private static final int MAX_RECIPES_SIZE = 8 * 1024 * 1024;

    private PacketManager() { }

    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(PacketParticle.TYPE, PacketParticle.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PacketSyncUpgrades.TYPE, PacketSyncUpgrades.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PacketSyncEffects.TYPE, PacketSyncEffects.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().registerLarge(PacketSyncRecipes.TYPE, PacketSyncRecipes.STREAM_CODEC, MAX_RECIPES_SIZE);
        PayloadTypeRegistry.serverboundPlay().register(PacketSwitchDisruptorState.TYPE, PacketSwitchDisruptorState.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(PacketSwitchDisruptorState.TYPE, (payload, context) -> payload.handle(context.player()));

        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> sendToPlayer(PacketSyncRecipes.create(player.level().getServer()), player));
    }

    public static void sendToAllAround(CustomPacketPayload message, ServerLevel level, double x, double y, double z, double range) {
        PlayerLookup.around(level, new Vec3(x, y, z), range).forEach(player -> sendToPlayer(message, player));
    }

    public static void sendToAllTracking(CustomPacketPayload message, Entity entity) {
        PlayerLookup.tracking(entity).forEach(player -> sendToPlayer(message, player));
    }

    public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player) {
        if( ServerPlayNetworking.canSend(player, message.type()) ) {
            ServerPlayNetworking.send(player, message);
        }
    }
}
