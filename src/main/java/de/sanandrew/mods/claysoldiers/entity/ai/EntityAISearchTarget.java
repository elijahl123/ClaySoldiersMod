/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.ai;

import de.sanandrew.mods.claysoldiers.api.doll.ItemDoll;
import de.sanandrew.mods.claysoldiers.api.entity.ITargetingEntity;
import de.sanandrew.mods.claysoldiers.api.entity.mount.IMount;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;

public abstract class EntityAISearchTarget<T extends Entity, E extends PathfinderMob>
        extends CsmGoal
{
    final E taskOwner;
    final Class<T> toScanEntityType;

    T target;

    EntityAISearchTarget(E creature, Class<T> toScanEntityType) {
        this.taskOwner = creature;
        this.toScanEntityType = toScanEntityType;
        this.setTargetingFlags();
    }

    @Override
    public boolean canUse() {
        if( this.hasTarget() ) {
            return false;
        }

        List<T> list = this.taskOwner.level().getEntitiesOfClass(this.toScanEntityType, getTargetableArea(this.taskOwner), this::canFollow);

        if( list.isEmpty() ) {
            return false;
        } else {
            this.target = list.get(MiscUtils.RNG.randomInt(list.size()));
            return true;
        }
    }

    abstract boolean hasTarget();

    abstract void setTarget(T target);

    abstract boolean canFollow(T entity);

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public void tick() {
        if( this.target != null ) {
            this.setTarget(this.target);
        }
    }

    static boolean hasSoldierFollowTarget(EntityClaySoldier soldier) {
        return (soldier.followingEntity != null && soldier.followingEntity.isAlive())
                       || (soldier.followingBlock != null && soldier.level().isLoaded(soldier.followingBlock));
    }

    static AABB getTargetableArea(PathfinderMob soldier) {
        return soldier.getBoundingBox().inflate(soldier.getAttributeValue(Attributes.FOLLOW_RANGE));
    }

    public static class Mount
            extends EntityAISearchTarget<LivingEntity, EntityClaySoldier>
    {
        public Mount(EntityClaySoldier soldier) {
            super(soldier, LivingEntity.class);
        }

        @Override
        boolean canFollow(LivingEntity entity) {
            return !this.taskOwner.isPassenger() && entity instanceof IMount && entity.isAlive() && this.taskOwner.hasLineOfSight(entity)
                           && !this.taskOwner.hasUpgrade(Upgrades.MH_BONE, EnumUpgradeType.MAIN_HAND)
                           && ((IMount) entity).getMaxPassengers() > entity.getPassengers().size();
        }

        @Override
        boolean hasTarget() {
            return hasSoldierFollowTarget(this.taskOwner);
        }

        @Override
        void setTarget(LivingEntity target) {
            this.taskOwner.followingEntity = target;
        }
    }

    public static class King
            extends EntityAISearchTarget<LivingEntity, EntityClaySoldier>
    {
        public King(EntityClaySoldier soldier) {
            super(soldier, LivingEntity.class);
        }

        @Override
        boolean canFollow(LivingEntity entity) {
            return this.isKingOfGroup(entity) && entity.isAlive() && this.taskOwner.hasLineOfSight(entity) && entity.distanceToSqr(this.taskOwner) > 1.0D;
        }

        private boolean isKingOfGroup(Entity e) {
            if( e instanceof ISoldier && e != this.taskOwner ) {
                ISoldier soldier = (ISoldier) e;
                return soldier.getSoldierTeam() == this.taskOwner.getSoldierTeam() && soldier.hasUpgrade(Upgrades.MC_GOLDNUGGET, EnumUpgradeType.MISC);
            }

            return false;
        }

        @Override
        boolean hasTarget() {
            return hasSoldierFollowTarget(this.taskOwner);
        }

        @Override
        void setTarget(LivingEntity target) {
            this.taskOwner.followingEntity = target;
        }
    }

    public static class Fallen
            extends EntityAISearchTarget<ItemEntity, EntityClaySoldier>
    {
        public Fallen(EntityClaySoldier soldier) {
            super(soldier, ItemEntity.class);
        }

        @Override
        boolean canFollow(ItemEntity entity) {
            return entity != null && entity.isAlive() && !entity.hasPickUpDelay()
                           && this.isValidItem(entity.getItem())
                           && this.taskOwner.hasLineOfSight(entity);
        }

        private boolean isValidItem(ItemStack stack) {
            return (this.taskOwner.hasUpgrade(Upgrades.MC_CLAY, EnumUpgradeType.MISC) && stack.getItem() instanceof ItemDoll
                                && ((ItemDoll<?, ?>) stack.getItem()).canBeResurrected(stack, this.taskOwner))
                           || (this.taskOwner.hasUpgrade(Upgrades.MC_GHASTTEAR, EnumUpgradeType.MISC) && ItemStackUtils.isItem(stack, ItemRegistry.DOLL_BRICK_SOLDIER));
        }

        @Override
        boolean hasTarget() {
            return hasSoldierFollowTarget(this.taskOwner);
        }

        @Override
        void setTarget(ItemEntity target) {
            this.taskOwner.followingEntity = target;
        }
    }

    public static class Upgrade
            extends EntityAISearchTarget<ItemEntity, EntityClaySoldier>
    {
        public Upgrade(EntityClaySoldier soldier) {
            super(soldier, ItemEntity.class);
        }

        @Override
        boolean canFollow(ItemEntity entity) {
            if( entity != null && entity.isAlive() && !entity.hasPickUpDelay() ) {
                ISoldierUpgrade upgrade = UpgradeRegistry.INSTANCE.getUpgrade(entity.getItem());
                return upgrade != null && this.taskOwner.hasLineOfSight(entity) && this.taskOwner.canPickupUpgrade(upgrade, entity.getItem());
            }

            return false;
        }

        @Override
        boolean hasTarget() {
            return hasSoldierFollowTarget(this.taskOwner);
        }

        @Override
        void setTarget(ItemEntity target) {
            this.taskOwner.followingEntity = target;
        }
    }

    public static class Enemy
            extends EntityAISearchTarget<LivingEntity, PathfinderMob>
    {
        private final ITargetingEntity<? extends PathfinderMob> taskOwner;

        public Enemy(ITargetingEntity<? extends PathfinderMob> targetingEntity) {
            super(targetingEntity.getEntity(), LivingEntity.class);
            this.taskOwner = targetingEntity;
        }

        @Override
        boolean canFollow(LivingEntity entity) {
            return this.taskOwner.isEnemyValid(entity);
        }

        @Override
        boolean hasTarget() {
            return super.taskOwner.getTarget() != null && super.taskOwner.getTarget().isAlive();
        }

        @Override
        void setTarget(LivingEntity target) {
            super.taskOwner.setTarget(target);
        }
    }
}
