/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.mount;

import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumGeckoType;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EntityGecko
        extends EntityClayMount<EntityGecko, EnumGeckoType>
{
    private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(EntityGecko.class, EntityDataSerializers.BOOLEAN);

    public EntityGecko(EntityType<? extends EntityGecko> entityType, Level level) {
        super(entityType, level);
    }

    public EntityGecko(Level level, EnumGeckoType type, ItemStack doll) {
        super(EntityRegistry.MOUNT_GECKO, level, type, doll);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CLIMBING, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    public void tick() {
        super.tick();

        if( !this.level().isClientSide() ) {
            this.setBesideClimbableBlock(this.horizontalCollision);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return CsmSounds.WOOD_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CsmSounds.WOOD_STEP;
    }

    @Override
    public boolean onClimbable() {
        return this.isBesideClimbableBlock();
    }

    public boolean isBesideClimbableBlock() {
        return this.entityData.get(CLIMBING);
    }

    public void setBesideClimbableBlock(boolean climbing) {
        this.entityData.set(CLIMBING, climbing);
    }

    @Override
    public EntityGecko getEntity() {
        return this;
    }

    @Override
    protected EnumGeckoType[] getMountTypes() {
        return EnumGeckoType.VALUES;
    }

    @Override
    protected EnumGeckoType getUnknownType() {
        return EnumGeckoType.UNKNOWN;
    }

    @Override
    protected Identifier[] getTextures(EnumGeckoType type) {
        return new Identifier[] { type.textureBody };
    }

    @Override
    protected float getTypeMaxHealth(EnumGeckoType type) {
        return type.maxHealth;
    }

    @Override
    protected float getMovementMultiplier() {
        return this.getMountType().movementSpeed;
    }

    @Override
    protected boolean isFireproof() {
        return false;
    }
}
