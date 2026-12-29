/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.mount;

import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumTurtleType;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class EntityTurtle
        extends EntityClayMount<EntityTurtle, EnumTurtleType>
{
    public EntityTurtle(EntityType<? extends EntityTurtle> entityType, Level level) {
        super(entityType, level);
    }

    public EntityTurtle(Level level, EnumTurtleType type, ItemStack doll) {
        super(EntityRegistry.MOUNT_TURTLE, level, type, doll);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(9, new FloatGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if( this.isInWater() || this.isInLava() ) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.05D, 1.0D));
        }
    }

    /** Turtles can walk through shallow liquids as if they weren't there. */
    @Override
    public boolean isInWater() {
        return super.isInWater() && this.isEyeInFluid(FluidTags.WATER);
    }

    @Override
    public boolean isInLava() {
        return super.isInLava() && this.isEyeInFluid(FluidTags.LAVA);
    }

    @Override
    public boolean isInLiquid() {
        return this.isInWater() || this.isInLava();
    }

    @Override
    public void die(DamageSource damageSource) {
        if( !this.level().isClientSide() && !this.isSpecial() && !IDisruptable.isDisruptDamage(damageSource) && this.hasEffect(MobEffects.POISON)
            && MiscUtils.RNG.randomInt(100) == 0 )
        {
            this.resurrectAsSpecial();
        } else {
            super.die(damageSource);
        }
    }

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        return !(this.isSpecial() && effect.is(MobEffects.POISON)) && super.addEffect(effect, source);
    }

    @Override
    public boolean dismountsUnderwater() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected void doWaterSplashEffect() { }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return CsmSounds.GRAVEL_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CsmSounds.GRAVEL_STEP;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void setSpecial() {
        this.setMountType(EnumTurtleType.KAWAKO);
        this.removeEffect(MobEffects.POISON);
        this.ejectPassengers();
    }

    @Override
    public boolean isSpecial() {
        return this.getMountType() == EnumTurtleType.KAWAKO;
    }

    @Override
    public EntityTurtle getEntity() {
        return this;
    }

    @Override
    protected EnumTurtleType[] getMountTypes() {
        return EnumTurtleType.VALUES;
    }

    @Override
    protected EnumTurtleType getUnknownType() {
        return EnumTurtleType.UNKNOWN;
    }

    @Override
    protected Identifier[] getTextures(EnumTurtleType type) {
        return type.textures;
    }

    @Override
    protected float getTypeMaxHealth(EnumTurtleType type) {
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
