/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.upgrade.enhancement;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;
import de.sanandrew.mods.claysoldiers.util.UuidUtils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.apache.commons.lang3.mutable.MutableFloat;

import java.util.UUID;

@UpgradeFunctions({EnumUpgFunctions.ON_OTHR_DESTROYED, EnumUpgFunctions.ON_DAMAGED})
public class UpgradeWool
        implements ISoldierUpgrade
{
    private static final Item[] UPG_ITEMS = Items.WOOL.asList().toArray(new Item[0]);

    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public String getShortName() {
        return "wool";
    }

    @Override
    public EnumUpgradeType getType(IHandedUpgradeable checker) {
        return EnumUpgradeType.ENHANCEMENT;
    }

    @Override
    public Item[] getItems() {
        return UPG_ITEMS;
    }

    @Override
    public boolean isApplicable(ISoldier<?> soldier, ItemStack stack) {
        return soldier.hasUpgrade(Upgrades.MC_LEATHER, EnumUpgradeType.MISC) || soldier.hasUpgrade(Upgrades.MC_RABBITHIDE, EnumUpgradeType.MISC);
    }

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public boolean syncData() {
        return true;
    }

    @Override
    public boolean syncNbtData() {
        return true;
    }

    @Override
    public void writeSyncData(RegistryFriendlyByteBuf buf, CompoundTag nbt) {
        buf.writeInt(nbt.getIntOr("color", 0));
    }

    @Override
    public void readSyncData(RegistryFriendlyByteBuf buf, CompoundTag nbt) {
        nbt.putInt("color", buf.readInt());
    }

    @Override
    public void onAdded(ISoldier<?> soldier, ItemStack stack, ISoldierUpgradeInst upgradeInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            soldier.getEntity().playSound(CsmSounds.WOOL_BREAK, 0.2F, MiscUtils.randomPitch());
            upgradeInst.getNbtData().putInt("color", MiscUtils.getColor(stack, Items.WOOL).getId());
        }
    }

    @Override
    public void onDamaged(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity attacker, DamageSource dmgSource, MutableFloat damage) {
        damage.subtract(1.0F);
    }

    @Override
    public void onUpgradeDestroyed(ISoldier soldier, ISoldierUpgradeInst upgradeInst, ISoldierUpgradeInst destroyedUpgInst) {
        UUID dUpgId = UpgradeRegistry.INSTANCE.getId(destroyedUpgInst.getUpgrade());
        if( !soldier.getEntity().level().isClientSide() && (UuidUtils.areUuidsEqual(dUpgId, Upgrades.MC_LEATHER) || UuidUtils.areUuidsEqual(dUpgId, Upgrades.MC_RABBITHIDE)) ) {
            soldier.destroyUpgrade(this, this.getType(soldier), true);
        }
    }
}
