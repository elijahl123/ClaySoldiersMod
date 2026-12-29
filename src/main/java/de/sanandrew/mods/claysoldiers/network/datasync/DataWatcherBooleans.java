/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.network.datasync;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Stores up to 32 synchronized booleans within a single integer. */
public final class DataWatcherBooleans
{
    private static final String NBT_KEY = "dataWatcherBools";

    private final Entity entity;
    private final EntityDataAccessor<Integer> param;

    public DataWatcherBooleans(Entity entity, EntityDataAccessor<Integer> param) {
        this.entity = entity;
        this.param = param;
    }

    public void setBit(int bit, boolean value) {
        int dwVal = this.entity.getEntityData().get(this.param);
        this.entity.getEntityData().set(this.param, value ? dwVal | (1 << bit) : dwVal & ~(1 << bit));
    }

    public boolean getBit(int bit) {
        return (this.entity.getEntityData().get(this.param) & (1 << bit)) != 0;
    }

    public void writeToNbt(ValueOutput output) {
        output.putInt(NBT_KEY, this.entity.getEntityData().get(this.param));
    }

    public void readFromNbt(ValueInput input) {
        this.entity.getEntityData().set(this.param, input.getIntOr(NBT_KEY, 0));
    }

    public enum Soldier
    {
        CAN_MOVE(0),
        BREATHE_WATER(1),
        HAS_MAINHAND_UPG(2),
        HAS_OFFHAND_UPG(3),
        HAS_BEHAVIOR_UPG(4);

        public final int bit;

        Soldier(int bit) {
            this.bit = bit;
        }
    }
}
