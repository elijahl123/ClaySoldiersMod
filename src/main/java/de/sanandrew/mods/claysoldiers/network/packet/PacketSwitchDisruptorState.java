/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.network.packet;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.item.ItemDisruptor;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Sent to the server when the player switches the mode of the disruptor. */
public record PacketSwitchDisruptorState(boolean forward)
        implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<PacketSwitchDisruptorState> TYPE = new CustomPacketPayload.Type<>(CsmConstants.id("switch_disruptor_state"));
    public static final StreamCodec<ByteBuf, PacketSwitchDisruptorState> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, PacketSwitchDisruptorState::forward, PacketSwitchDisruptorState::new);

    public void handle(Player player) {
        ItemStack stack = player.getMainHandItem();
        if( ItemStackUtils.isItem(stack, ItemRegistry.DISRUPTOR) ) {
            int states = IDisruptable.DisruptState.VALUES.length;
            int stateId = Math.floorMod(ItemDisruptor.getState(stack).ordinal() + (this.forward ? 1 : -1), states);
            ItemDisruptor.setState(stack, IDisruptable.DisruptState.VALUES[stateId]);
        }
    }

    @Override
    public CustomPacketPayload.Type<PacketSwitchDisruptorState> type() {
        return TYPE;
    }
}
