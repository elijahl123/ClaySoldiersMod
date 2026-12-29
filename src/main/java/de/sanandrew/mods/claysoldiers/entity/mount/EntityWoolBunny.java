/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.mount;

import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumWoolBunnyType;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EntityWoolBunny
        extends EntityClayMount<EntityWoolBunny, EnumWoolBunnyType>
{
    public EntityWoolBunny(EntityType<? extends EntityWoolBunny> entityType, Level level) {
        super(entityType, level);
    }

    public EntityWoolBunny(Level level, EnumWoolBunnyType type, ItemStack doll) {
        super(EntityRegistry.MOUNT_BUNNY, level, type, doll);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if( !this.level().isClientSide() && this.onGround() && Math.abs(this.zza) > 0.001F ) {
            this.jumpFromGround();
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return CsmSounds.WOOL_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CsmSounds.WOOL_STEP;
    }

    @Override
    protected float getJumpPower() {
        return this.getMountType().jumpMovementSpeed;
    }

    @Override
    public EntityWoolBunny getEntity() {
        return this;
    }

    @Override
    protected EnumWoolBunnyType[] getMountTypes() {
        return EnumWoolBunnyType.VALUES;
    }

    @Override
    protected EnumWoolBunnyType getUnknownType() {
        return EnumWoolBunnyType.UNKNOWN;
    }

    @Override
    protected Identifier[] getTextures(EnumWoolBunnyType type) {
        return type.textures;
    }

    @Override
    protected float getTypeMaxHealth(EnumWoolBunnyType type) {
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
