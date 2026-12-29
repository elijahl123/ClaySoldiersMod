/* ******************************************************************************************************************
 * Authors:   SanAndreasP
 * Copyright: SanAndreasP
 * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
 *                http://creativecommons.org/licenses/by-nc-sa/4.0/
 *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;

public class EntityAIMoveAwayFromCorners
        extends CsmGoal
{
    final PathfinderMob taskOwner;

    final double speed;
    Path path;
    int lastCheckedTickTime;

    public EntityAIMoveAwayFromCorners(PathfinderMob soldier, double speedIn) {
        this.taskOwner = soldier;
        this.speed = speedIn;
        this.setMovementFlags();
    }

    @Override
    public boolean canUse() {
        return (this.taskOwner.horizontalCollision && this.taskOwner.onGround()) || this.path != null;
    }

    @Override
    public void stop() {
        this.taskOwner.getNavigation().stop();
        this.path = null;
    }

    @Override
    public void tick() {
        if( this.path != null && this.taskOwner.getNavigation().isDone() ) {
            this.stop();
            return;
        }

        if( !this.taskOwner.getNavigation().isInProgress() ) {
            this.lastCheckedTickTime = this.taskOwner.tickCount;
            BlockPos.MutableBlockPos tgtPos = this.taskOwner.blockPosition().mutable();
            for( Direction facing : Direction.Plane.HORIZONTAL ) {
                BlockPos blockPos = this.taskOwner.blockPosition().relative(facing);
                BlockState blockState = this.taskOwner.level().getBlockState(blockPos);
                if( blockState.isCollisionShapeFullBlock(this.taskOwner.level(), blockPos) ) {
                    tgtPos.move(facing.getOpposite());
                }
            }

            this.path = this.taskOwner.getNavigation().createPath(tgtPos, 0);
            this.taskOwner.setTarget(null);
            this.taskOwner.getNavigation().moveTo(this.path, this.speed);
        } else if( this.taskOwner.tickCount - this.lastCheckedTickTime >= 10 ) {
            this.stop();
        }
    }
}
