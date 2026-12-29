/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.entity.soldier.effect;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;

public interface ISoldierEffect
{
    default boolean syncData() { return false; }

    default boolean syncNbtData() { return false; }

    default void writeSyncData(RegistryFriendlyByteBuf buf, CompoundTag nbt) { }

    default void readSyncData(RegistryFriendlyByteBuf buf, CompoundTag nbt) { }

    default void onAdded(ISoldier<?> soldier, ISoldierEffectInst effectInst) { }

    default void onTick(ISoldier<?> soldier, ISoldierEffectInst effectInst) { }

    default void onExpired(ISoldier<?> soldier, ISoldierEffectInst effectInst) { }

    default void onLoad(ISoldier<?> soldier, ISoldierEffectInst effectInst, CompoundTag nbt) { }

    default void onSave(ISoldier<?> soldier, ISoldierEffectInst effectInst, CompoundTag nbt) { }
}
