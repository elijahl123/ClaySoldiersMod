/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.soldier;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

public class SoldierUpgrade
        implements ISoldierUpgradeInst
{
    private final ISoldierUpgrade upgrade;
    private final CompoundTag nbt;
    private final ItemStack stack;
    private final EnumUpgradeType type;

    public SoldierUpgrade(ISoldierUpgrade upgrade, EnumUpgradeType type, ItemStack stack) {
        this.upgrade = upgrade;
        this.nbt = new CompoundTag();
        this.stack = stack;
        this.type = type;
    }

    @Override
    public CompoundTag getNbtData() {
        return this.nbt;
    }

    @Override
    public void setNbtData(CompoundTag compound) {
        Set.copyOf(this.nbt.keySet()).forEach(this.nbt::remove);
        this.nbt.merge(compound);
    }

    @Override
    public ISoldierUpgrade getUpgrade() {
        return this.upgrade;
    }

    @Override
    public EnumUpgradeType getUpgradeType() {
        return this.type;
    }

    @Override
    public ItemStack getSavedStack() {
        return this.stack.copy();
    }
}
