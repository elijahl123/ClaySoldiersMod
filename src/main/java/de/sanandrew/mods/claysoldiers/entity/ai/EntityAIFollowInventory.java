/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.ai;

import de.sanandrew.mods.claysoldiers.api.event.SoldierInventoryEvent;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class EntityAIFollowInventory
        extends CsmGoal
{
    final EntityClaySoldier taskOwner;

    final double speed;
    Path path;

    public EntityAIFollowInventory(EntityClaySoldier soldier, double speedIn) {
        this.taskOwner = soldier;
        this.speed = speedIn;
        this.setMovementFlags();
    }

    @Override
    public boolean canUse() {
        return this.taskOwner.followingBlock != null && this.isTargetValid();
    }

    @Override
    public void tick() {
        BlockPos target = this.taskOwner.followingBlock;

        if( target != null ) {
            this.path = this.taskOwner.getNavigation().createPath(target, 0);
            if( this.path == null ) {
                Vec3 vec = new Vec3(target.getX() - this.taskOwner.getX(), target.getY() - this.taskOwner.getY(), target.getZ() - this.taskOwner.getZ()).normalize().scale(2.0D);
                this.path = this.taskOwner.getNavigation().createPath(this.taskOwner.getX() + vec.x, this.taskOwner.getY() + vec.y, this.taskOwner.getZ() + vec.z, 0);
            }
        } else {
            this.path = null;
            return;
        }

        if( this.taskOwner.getNavigation().isDone() && this.path != null ) {
            this.taskOwner.getNavigation().moveTo(this.path, this.speed);
        }

        this.taskOwner.getLookControl().setLookAt(target.getX(), target.getY(), target.getZ(), 30.0F, 30.0F);
        double tgtDist = this.taskOwner.distanceToSqr(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D);

        if( tgtDist < 9.0 && UpgradesChestHelper.isInventoryValid(this.taskOwner.level(), this.taskOwner.followingBlock) ) {
            ItemStack stack = UpgradesChestHelper.getStackFromInv(this.taskOwner, target);
            if( ItemStackUtils.isValid(stack) ) {
                SoldierInventoryEvent.Grab.EVENT.invoker().onItemGrab(new SoldierInventoryEvent.Grab(this.taskOwner, target, stack));
                UpgradesChestHelper.markChanged(this.taskOwner.level(), target);
            }
        }
    }

    @Override
    public void stop() {
        this.taskOwner.getNavigation().stop();
        this.taskOwner.followingBlock = null;
    }

    public boolean isTargetValid() {
        return UpgradesChestHelper.isInventoryValid(this.taskOwner.level(), this.taskOwner.followingBlock)
                       && ItemStackUtils.isValid(UpgradesChestHelper.getStackFromInv(this.taskOwner, this.taskOwner.followingBlock));
    }
}
