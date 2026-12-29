/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.mount;

import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumClayHorseType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EntityPegasus
        extends EntityClayHorse
{
    public float wingSwing = 0.0F;
    public float prevWingSwing = 0.0F;

    public EntityPegasus(EntityType<? extends EntityPegasus> entityType, Level level) {
        super(entityType, level);
    }

    public EntityPegasus(Level level, EnumClayHorseType type, ItemStack doll) {
        super(EntityRegistry.MOUNT_PEGASUS, level, type, doll);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource damageSource) {
        return false;
    }

    @Override
    protected float getFlyingSpeed() {
        return this.getSpeed() * 0.216F;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        this.resetFallDistance();

        if( this.level().isClientSide() ) {
            this.calcWingSwing();
        }

        Vec3 motion = this.getDeltaMovement();
        if( !this.onGround() && motion.y < 0.0D ) {
            this.setDeltaMovement(motion.x, motion.y * 0.6D, motion.z);
        }

        if( this.random.nextInt(100) >= 5 && this.tickCount % 10 == 0 && this.isVehicle() && Math.abs(this.zza) > 0.001F ) {
            if( !this.level().isEmptyBlock(BlockPos.containing(this.getX(), this.getY() - 1.0D, this.getZ())) ) {
                this.setDeltaMovement(this.getDeltaMovement().with(Direction.Axis.Y, 0.3D));
            }
        }
    }

    private void calcWingSwing() {
        this.prevWingSwing = this.wingSwing;
        if( this.onGround() ) {
            this.wingSwing += (float) (Math.PI / 16.0D);
        } else {
            this.wingSwing += (float) (Math.PI / 4.0D);
        }
        if( this.wingSwing > Math.PI * 2.0F ) {
            this.wingSwing = 0;
            this.prevWingSwing = 0;
        }
    }

    @Override
    public ItemStack getTypeStack() {
        return ItemRegistry.DOLL_PEGASUS.getTypeStack(this.getMountType());
    }
}
