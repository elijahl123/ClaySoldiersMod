/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.ai;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Base for all AI tasks of the dolls. These get updated every tick and keep running for as long as they're able to start. */
public abstract class CsmGoal
        extends Goal
{
    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    protected final void setMovementFlags() {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    protected final void setTargetingFlags() {
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }
}
