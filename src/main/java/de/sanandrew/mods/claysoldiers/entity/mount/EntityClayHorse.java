/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.mount;

import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumClayHorseType;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EntityClayHorse
        extends EntityClayMount<EntityClayHorse, EnumClayHorseType>
{
    public EntityClayHorse(EntityType<? extends EntityClayHorse> entityType, Level level) {
        super(entityType, level);
    }

    public EntityClayHorse(Level level, EnumClayHorseType type, ItemStack doll) {
        this(EntityRegistry.MOUNT_HORSE, level, type, doll);
    }

    protected EntityClayHorse(EntityType<? extends EntityClayHorse> entityType, Level level, EnumClayHorseType type, ItemStack doll) {
        super(entityType, level, type, doll);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return this.getMountType().amphibious;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return CsmSounds.GRAVEL_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CsmSounds.GRAVEL_STEP;
    }

    @Override
    public void die(DamageSource damageSource) {
        if( !this.level().isClientSide() && !this.isSpecial() && damageSource.is(DamageTypeTags.IS_FIRE) && MiscUtils.RNG.randomInt(100) == 0 ) {
            this.resurrectAsSpecial();
        } else {
            super.die(damageSource);
        }
    }

    @Override
    public void setSpecial() {
        this.setMountType(EnumClayHorseType.NIGHTMARE);
        this.clearFire();
        this.ejectPassengers();
    }

    @Override
    public boolean isSpecial() {
        return this.getMountType() == EnumClayHorseType.NIGHTMARE;
    }

    @Override
    public EntityClayHorse getEntity() {
        return this;
    }

    @Override
    protected EnumClayHorseType[] getMountTypes() {
        return EnumClayHorseType.VALUES;
    }

    @Override
    protected EnumClayHorseType getUnknownType() {
        return EnumClayHorseType.UNKNOWN;
    }

    @Override
    protected Identifier[] getTextures(EnumClayHorseType type) {
        return type.textures;
    }

    @Override
    protected float getTypeMaxHealth(EnumClayHorseType type) {
        return type.maxHealth;
    }

    @Override
    protected float getMovementMultiplier() {
        return this.getMountType().movementSpeed;
    }

    @Override
    protected boolean isFireproof() {
        return this.getMountType().fireproof;
    }
}
