/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.projectile;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EntityProjectileEmerald
        extends EntityClayProjectile
{
    /** Same as thrown damage, but it bypasses armor. */
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, CsmConstants.id("emerald_lightning"));

    public EntityProjectileEmerald(EntityType<? extends EntityProjectileEmerald> entityType, Level level) {
        super(entityType, level);
    }

    public EntityProjectileEmerald(Level level, Entity shooter, Entity target) {
        super(EntityRegistry.PROJECTILE_EMERALD, level, shooter, target);
    }

    @Override
    public float getInitialSpeedMultiplier() {
        return 1.0F;
    }

    @Override
    public float getDamage(Entity e) {
        return (3.0F + MiscUtils.RNG.randomFloat()) * (e.isInWaterOrRain() ? 2.0F : 1.0F);
    }

    @Override
    public float getKnockbackStrengthH() {
        return 0.01F;
    }

    @Override
    public float getKnockbackStrengthV() {
        return 0.05F;
    }

    @Override
    public SoundEvent getRicochetSound() {
        return SoundEvents.LIGHTNING_BOLT_THUNDER;
    }

    @Override
    public float getArc() {
        return 0.1F;
    }

    @Override
    public void onPostHit(Entity e, DamageSource dmgSource) {
        this.spawnLightning(e.getX(), e.getY(), e.getZ());
    }

    @Override
    protected void onBlockHit(BlockPos pos) {
        this.spawnLightning(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
    }

    private void spawnLightning(double x, double y, double z) {
        ItemStack color = ItemStack.EMPTY;
        if( this.getShooter() instanceof ISoldier<?> soldier ) {
            ISoldierUpgradeInst inst = soldier.getUpgradeInstance(Upgrades.MC_CONCRETEPOWDER, EnumUpgradeType.MISC);
            if( inst != null ) {
                color = inst.getSavedStack();
            }
        }

        ClaySoldiersMod.proxy.spawnParticle(EnumParticle.LIGHTNING, this.level(), x, y, z, color);
    }

    @Override
    public DamageSource getProjDamageSource(Entity hitEntity) {
        return this.damageSources().source(DAMAGE_TYPE, this, MiscUtils.defIfNull(this.getShooter(), this));
    }
}
