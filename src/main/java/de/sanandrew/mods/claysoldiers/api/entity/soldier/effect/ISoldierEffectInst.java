/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.entity.soldier.effect;

import net.minecraft.nbt.CompoundTag;

public interface ISoldierEffectInst
{
    CompoundTag getNbtData();

    void setNbtData(CompoundTag compound);

    ISoldierEffect getEffect();

    int getDurationLeft();

    void decreaseDuration(int amount);

    boolean stillActive();
}
