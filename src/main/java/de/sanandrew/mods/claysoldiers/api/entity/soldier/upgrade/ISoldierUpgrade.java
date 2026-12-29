/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jspecify.annotations.Nullable;

public interface ISoldierUpgrade
{
    /** @return All items a soldier can pick up in order to get this upgrade. */
    Item[] getItems();

    /** @return <tt>true</tt>, if a soldier can pick up the item in order to get this upgrade. */
    default boolean isUpgradeItem(ItemStack stack) {
        for( Item item : this.getItems() ) {
            if( stack.is(item) ) {
                return true;
            }
        }

        return false;
    }

    EnumUpgradeType getType(IHandedUpgradeable checker);

    String getModId();

    String getShortName();

    default int getPriority() { return 0; }

    default boolean syncData() { return false; }

    default boolean syncNbtData() { return false; }

    default void writeSyncData(RegistryFriendlyByteBuf buf, CompoundTag nbt) { }

    default void readSyncData(RegistryFriendlyByteBuf buf, CompoundTag nbt) { }

    default boolean isApplicable(ISoldier<?> soldier, ItemStack stack) { return true; }

    default void onAdded(ISoldier<?> soldier, ItemStack stack, ISoldierUpgradeInst upgradeInst) { }

    default void onPickup(ISoldier<?> soldier, ItemEntity item, ISoldierUpgradeInst upgradeInst) { }

    default void onTick(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst) { }

    default void onLoad(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, CompoundTag nbt) { }

    default void onSave(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, CompoundTag nbt) { }

    default void onDestroyed(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst) { }

    default void onUpgradeDestroyed(ISoldier soldier, ISoldierUpgradeInst upgradeInst, ISoldierUpgradeInst destroyedUpgInst) { }

    default void onUpgradeAdded(ISoldier soldier, ISoldierUpgradeInst upgradeInst, ISoldierUpgradeInst addedUpgInst) { }

    default void onAttack(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity target, @Nullable DamageSource dmgSource, @Nullable MutableFloat damage) { }

    default void onAttackSuccess(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity target) { }

    default void onDamaged(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity attacker, DamageSource dmgSource, MutableFloat damage) { }

    default void onDamagedSuccess(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity attacker, DamageSource dmgSource, float damage) { }

    default void onDeath(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, DamageSource dmgSource, NonNullList<ItemStack> drops) { }

    default void onSetFire(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, MutableInt fireInTicks) { }
}
