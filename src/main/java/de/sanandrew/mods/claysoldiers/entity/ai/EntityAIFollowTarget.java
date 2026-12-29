/* ******************************************************************************************************************
 * Authors:   SanAndreasP
 * Copyright: SanAndreasP
 * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
 *                http://creativecommons.org/licenses/by-nc-sa/4.0/
 *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.ai;

import de.sanandrew.mods.claysoldiers.api.entity.mount.IMount;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public abstract class EntityAIFollowTarget<E extends PathfinderMob>
        extends CsmGoal
{
    final E taskOwner;

    final double speed;
    Path path;

    private Vec3 moveTowards = null;

    EntityAIFollowTarget(E soldier, double speedIn) {
        this.taskOwner = soldier;
        this.speed = speedIn;
        this.setMovementFlags();
    }

    @Override
    public boolean canUse() {
        Entity target = this.getTarget();
        return target != null && target.isAlive() && isTargetValid() && (this.taskOwner.hasLineOfSight(target) || this.taskOwner.getNavigation().isInProgress());
    }

    @Override
    public void stop() {
        this.taskOwner.getNavigation().stop();
        this.clearTarget();
    }

    @Override
    public void tick() {
        Entity target = this.getTarget();

        if( target != null ) {
            double tgtDist = this.taskOwner.distanceToSqr(target.getX(), target.getBoundingBox().minY, target.getZ());

            if( tgtDist > 2.0D ) {
                this.moveTowards = null;
                this.path = this.taskOwner.getNavigation().createPath(target, 0);
                if( this.path == null ) {
                    Vec3 vec = new Vec3(target.getX() - this.taskOwner.getX(), target.getY() - this.taskOwner.getY(), target.getZ() - this.taskOwner.getZ()).normalize().scale(2.0D);
                    this.path = this.taskOwner.getNavigation().createPath(this.taskOwner.getX() + vec.x, this.taskOwner.getY() + vec.y, this.taskOwner.getZ() + vec.z, 0);
                }
            } else if( this.taskOwner.tickCount % 20 == 0 || this.moveTowards == null ) {
                this.moveTowards = new Vec3(target.getX() - this.taskOwner.getX(), 0, target.getZ() - this.taskOwner.getZ())
                                       .normalize().scale(this.taskOwner.getSpeed() * 0.1D);
            }
            if( this.moveTowards != null ) {
                this.taskOwner.setDeltaMovement(this.taskOwner.getDeltaMovement().add(this.moveTowards));
            }

            this.taskOwner.getLookControl().setLookAt(target, 30.0F, 30.0F);

            this.checkAndPerformAction(target, tgtDist);
        } else {
            this.moveTowards = null;
            this.path = null;
            return;
        }

        if( this.taskOwner.getNavigation().isDone() && this.path != null ) {
            this.taskOwner.getNavigation().moveTo(this.path, this.speed);
        }
    }

    abstract Entity getTarget();

    abstract void clearTarget();

    abstract boolean isTargetValid();

    abstract void checkAndPerformAction(Entity entity, double dist);

    public static class Fallen
            extends EntityAIFollowTarget<EntityClaySoldier>
    {
        public Fallen(EntityClaySoldier soldier, double speedIn) {
            super(soldier, speedIn);
        }

        @Override
        boolean isTargetValid() {
            if( this.taskOwner.followingEntity instanceof ItemEntity && this.taskOwner.followingEntity.onGround() ) {
                ItemStack stack = ((ItemEntity) this.taskOwner.followingEntity).getItem();
                return ResurrectionHelper.canBeResurrected(this.taskOwner, stack);
            }
            return false;
        }

        @Override
        void checkAndPerformAction(Entity entity, double dist) {
            if( dist < 1.0F && entity instanceof ItemEntity ) {
                ItemStack stack = ((ItemEntity) entity).getItem();
                ResurrectionHelper.resurrectDoll(this.taskOwner, stack, entity.getX(), entity.getY(), entity.getZ());

                this.clearTarget();
                if( stack.getCount() < 1 ) {
                    entity.discard();
                }
            }
        }

        @Override
        Entity getTarget() {
            return this.taskOwner.followingEntity;
        }

        @Override
        void clearTarget() {
            this.taskOwner.followingEntity = null;
        }
    }

    public static class King
            extends EntityAIFollowTarget<EntityClaySoldier>
    {
        public King(EntityClaySoldier soldier, double speedIn) {
            super(soldier, speedIn);
        }

        @Override
        boolean isTargetValid() {
            if( this.taskOwner.followingEntity instanceof ISoldier ) {
                ISoldier soldier = (ISoldier) this.taskOwner.followingEntity;
                return soldier.getSoldierTeam() == this.taskOwner.getSoldierTeam() && soldier.hasUpgrade(Upgrades.MC_GOLDNUGGET, EnumUpgradeType.MISC);
            }

            return false;
        }

        @Override
        void checkAndPerformAction(Entity entity, double dist) {
            if( dist < 1.0F ) {
                this.clearTarget();
            }
        }

        @Override
        Entity getTarget() {
            return this.taskOwner.followingEntity;
        }

        @Override
        void clearTarget() {
            this.taskOwner.followingEntity = null;
        }
    }

    public static class Mount
            extends EntityAIFollowTarget<EntityClaySoldier>
    {
        public Mount(EntityClaySoldier soldier, double speedIn) {
            super(soldier, speedIn);
        }

        @Override
        boolean isTargetValid() {
            return this.taskOwner.followingEntity instanceof IMount && this.taskOwner.getVehicle() == null
                           && ((IMount) this.taskOwner.followingEntity).getMaxPassengers() > this.taskOwner.followingEntity.getPassengers().size();
        }

        @Override
        void checkAndPerformAction(Entity entity, double dist) {
            if( dist < 1.0F ) {
                this.taskOwner.startRiding(this.taskOwner.followingEntity);
                this.clearTarget();
            }
        }

        @Override
        Entity getTarget() {
            return this.taskOwner.followingEntity;
        }

        @Override
        void clearTarget() {
            this.taskOwner.followingEntity = null;
        }
    }

    public static class Upgrade
            extends EntityAIFollowTarget<EntityClaySoldier>
    {
        public Upgrade(EntityClaySoldier soldier, double speedIn) {
            super(soldier, speedIn);
        }

        @Override
        boolean isTargetValid() {
            if( this.taskOwner.followingEntity instanceof ItemEntity ) {
                ItemStack stack = ((ItemEntity) this.taskOwner.followingEntity).getItem();
                ISoldierUpgrade upg = UpgradeRegistry.INSTANCE.getUpgrade(stack);
                return upg != null && !this.taskOwner.hasUpgrade(upg, upg.getType(this.taskOwner));
            }

            return false;
        }

        @Override
        void checkAndPerformAction(Entity entity, double dist) {
            if( dist < 1.0F && this.taskOwner.followingEntity instanceof ItemEntity ) {
                ItemEntity item = (ItemEntity) this.taskOwner.followingEntity;
                this.taskOwner.pickupUpgrade(item);
                this.clearTarget();
                if( item.getItem().getCount() < 1 ) {
                    item.discard();
                }
            }
        }

        @Override
        Entity getTarget() {
            return this.taskOwner.followingEntity;
        }

        @Override
        void clearTarget() {
            this.taskOwner.followingEntity = null;
        }
    }
}
