/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.network.packet;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;
import de.sanandrew.mods.claysoldiers.util.UuidUtils;

import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/** Adds upgrades to or removes them from a soldier on the client. */
public record PacketSyncUpgrades(int soldierId, boolean add, List<Entry> upgrades)
        implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<PacketSyncUpgrades> TYPE = new CustomPacketPayload.Type<>(CsmConstants.id("sync_upgrades"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSyncUpgrades> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, PacketSyncUpgrades::soldierId,
                                  ByteBufCodecs.BOOL, PacketSyncUpgrades::add,
                                  Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), PacketSyncUpgrades::upgrades,
                                  PacketSyncUpgrades::new);

    public static PacketSyncUpgrades create(EntityClaySoldier soldier, boolean add, Collection<ISoldierUpgradeInst> upgrades) {
        return new PacketSyncUpgrades(soldier.getId(), add, upgrades.stream().map(inst -> new Entry(inst.getUpgrade(), inst.getUpgradeType(), inst.getSavedStack(),
                                                                                                   inst.getNbtData().copy())).toList());
    }

    public void handle(Level level) {
        if( level.getEntity(this.soldierId) instanceof EntityClaySoldier soldier ) {
            for( Entry entry : this.upgrades ) {
                if( entry.upgrade == null ) {
                    continue;
                }

                if( this.add ) {
                    if( !soldier.hasUpgrade(entry.upgrade, entry.type) ) {
                        ISoldierUpgradeInst inst = soldier.addUpgrade(entry.upgrade, entry.type, entry.stack);
                        if( entry.upgrade.syncNbtData() ) {
                            inst.setNbtData(entry.nbt);
                        }
                    }
                } else {
                    soldier.destroyUpgrade(entry.upgrade, entry.type, true);
                }
            }
        }
    }

    @Override
    public CustomPacketPayload.Type<PacketSyncUpgrades> type() {
        return TYPE;
    }

    /** The upgrade is <tt>null</tt>, if it isn't known by the receiver. */
    public record Entry(@Nullable ISoldierUpgrade upgrade, EnumUpgradeType type, ItemStack stack, CompoundTag nbt)
    {
        private static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.of(Entry::write, Entry::read);

        private static void write(RegistryFriendlyByteBuf buf, Entry entry) {
            UUIDUtil.STREAM_CODEC.encode(buf, MiscUtils.defIfNull(entry.upgrade == null ? null : UpgradeRegistry.INSTANCE.getId(entry.upgrade), UuidUtils.EMPTY_UUID));
            buf.writeByte(entry.type.ordinal());
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, entry.stack);
            if( entry.upgrade != null && entry.upgrade.syncNbtData() ) {
                entry.upgrade.writeSyncData(buf, entry.nbt);
            }
        }

        private static Entry read(RegistryFriendlyByteBuf buf) {
            ISoldierUpgrade upgrade = UpgradeRegistry.INSTANCE.getUpgrade(UUIDUtil.STREAM_CODEC.decode(buf));
            EnumUpgradeType type = EnumUpgradeType.VALUES[buf.readByte()];
            ItemStack stack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            CompoundTag nbt = new CompoundTag();
            if( upgrade != null && upgrade.syncNbtData() ) {
                upgrade.readSyncData(buf, nbt);
            }

            return new Entry(upgrade, type, stack, nbt);
        }
    }
}
