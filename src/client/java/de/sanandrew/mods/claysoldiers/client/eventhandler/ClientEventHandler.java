/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.eventhandler;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.client.renderer.world.RenderDisruptorOverlay;
import de.sanandrew.mods.claysoldiers.client.renderer.world.RenderEmeraldLightning;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSwitchDisruptorState;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.client.player.ClientHotbarScrollEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public final class ClientEventHandler
{
    public static int ticksInGame;

    private ClientEventHandler() { }

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            if( !minecraft.isPaused() ) {
                ticksInGame++;
            }
        });
        ClientHotbarScrollEvents.ALLOW.register(ClientEventHandler::onHotbarScroll);
        LevelRenderEvents.COLLECT_SUBMITS.register(RenderEmeraldLightning.INSTANCE::submit);
        HudElementRegistry.attachElementBefore(VanillaHudElements.HOTBAR, CsmConstants.id("disruptor"), RenderDisruptorOverlay.INSTANCE);
    }

    /** Switches the state of a held disruptor instead of the selected slot while the player is sneaking. */
    private static boolean onHotbarScroll(Inventory inventory, int currentSlot, int newSlot, double xOffset, double yOffset) {
        Player player = inventory.player;
        double offset = yOffset == 0.0D ? -xOffset : yOffset;

        if( offset != 0.0D && player.isShiftKeyDown() && !player.isSpectator() && ItemStackUtils.isItem(player.getMainHandItem(), ItemRegistry.DISRUPTOR) ) {
            ClientPlayNetworking.send(new PacketSwitchDisruptorState(offset > 0.0D));
            return false;
        }

        return true;
    }
}
