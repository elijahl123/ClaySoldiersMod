/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.network.packet;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Spawns particles on the client. */
public record PacketParticle(EnumParticle particle, double x, double y, double z, ItemStack stack)
        implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<PacketParticle> TYPE = new CustomPacketPayload.Type<>(CsmConstants.id("particle"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketParticle> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.idMapper(id -> EnumParticle.VALUES[Math.clamp(id, 0, EnumParticle.VALUES.length - 1)], EnumParticle::ordinal), PacketParticle::particle,
                                  ByteBufCodecs.DOUBLE, PacketParticle::x,
                                  ByteBufCodecs.DOUBLE, PacketParticle::y,
                                  ByteBufCodecs.DOUBLE, PacketParticle::z,
                                  ItemStack.OPTIONAL_STREAM_CODEC, PacketParticle::stack,
                                  PacketParticle::new);

    public void handle(Level level) {
        ClaySoldiersMod.proxy.spawnParticle(this.particle, level, this.x, this.y, this.z, this.stack);
    }

    @Override
    public CustomPacketPayload.Type<PacketParticle> type() {
        return TYPE;
    }
}
