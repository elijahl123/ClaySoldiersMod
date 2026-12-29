/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.ai;

import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;

import net.minecraft.core.BlockPos;

public class EntityAISearchInventory
        extends CsmGoal
{
    final EntityClaySoldier taskOwner;

    BlockPos block;
    int srcCounter;

    public EntityAISearchInventory(EntityClaySoldier soldier) {
        this.taskOwner = soldier;
        this.setTargetingFlags();
    }

    @Override
    public boolean canUse() {
        if( this.srcCounter++ % 10 == 0 ) {
            if( EntityAISearchTarget.hasSoldierFollowTarget(this.taskOwner) ) {
                return false;
            }

            this.block = UpgradesChestHelper.findValidInventory(this.taskOwner);
            return this.block != null;
        }

        return false;
    }

    @Override
    public void stop() {
        this.block = null;
    }

    @Override
    public void tick() {
        if( this.block != null ) {
            this.taskOwner.followingBlock = this.block;
        }
    }
}
