/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.network.packet;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffect;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffectInst;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.registry.effect.EffectRegistry;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;
import de.sanandrew.mods.claysoldiers.util.UuidUtils;

import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/** Adds effects to or removes them from a soldier on the client. */
public record PacketSyncEffects(int soldierId, boolean add, List<Entry> effects)
        implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<PacketSyncEffects> TYPE = new CustomPacketPayload.Type<>(CsmConstants.id("sync_effects"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSyncEffects> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, PacketSyncEffects::soldierId,
                                  ByteBufCodecs.BOOL, PacketSyncEffects::add,
                                  Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), PacketSyncEffects::effects,
                                  PacketSyncEffects::new);

    public static PacketSyncEffects create(EntityClaySoldier soldier, boolean add, Collection<ISoldierEffectInst> effects) {
        return new PacketSyncEffects(soldier.getId(), add, effects.stream().map(inst -> new Entry(inst.getEffect(), inst.getDurationLeft(), inst.getNbtData().copy())).toList());
    }

    public void handle(Level level) {
        if( level.getEntity(this.soldierId) instanceof EntityClaySoldier soldier ) {
            for( Entry entry : this.effects ) {
                if( entry.effect == null ) {
                    continue;
                }

                if( this.add ) {
                    ISoldierEffectInst inst = soldier.addEffect(entry.effect, entry.duration);
                    if( entry.effect.syncNbtData() ) {
                        inst.setNbtData(entry.nbt);
                    }
                } else {
                    soldier.expireEffect(entry.effect);
                }
            }
        }
    }

    @Override
    public CustomPacketPayload.Type<PacketSyncEffects> type() {
        return TYPE;
    }

    /** The effect is <tt>null</tt>, if it isn't known by the receiver. */
    public record Entry(@Nullable ISoldierEffect effect, int duration, CompoundTag nbt)
    {
        private static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.of(Entry::write, Entry::read);

        private static void write(RegistryFriendlyByteBuf buf, Entry entry) {
            UUIDUtil.STREAM_CODEC.encode(buf, MiscUtils.defIfNull(entry.effect == null ? null : EffectRegistry.INSTANCE.getId(entry.effect), UuidUtils.EMPTY_UUID));
            buf.writeVarInt(entry.duration);
            if( entry.effect != null && entry.effect.syncNbtData() ) {
                entry.effect.writeSyncData(buf, entry.nbt);
            }
        }

        private static Entry read(RegistryFriendlyByteBuf buf) {
            ISoldierEffect effect = EffectRegistry.INSTANCE.getEffect(UUIDUtil.STREAM_CODEC.decode(buf));
            int duration = buf.readVarInt();
            CompoundTag nbt = new CompoundTag();
            if( effect != null && effect.syncNbtData() ) {
                effect.readSyncData(buf, nbt);
            }

            return new Entry(effect, duration, nbt);
        }
    }
}
