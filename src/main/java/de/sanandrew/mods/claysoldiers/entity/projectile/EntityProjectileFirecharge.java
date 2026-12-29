/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.projectile;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class EntityProjectileFirecharge
        extends EntityClayProjectile
{
    public EntityProjectileFirecharge(EntityType<? extends EntityProjectileFirecharge> entityType, Level level) {
        super(entityType, level);
    }

    public EntityProjectileFirecharge(Level level, Entity shooter, Entity target) {
        super(EntityRegistry.PROJECTILE_FIRECHARGE, level, shooter, target);
    }

    @Override
    public float getInitialSpeedMultiplier() {
        return 0.5F;
    }

    @Override
    public float getDamage(Entity e) {
        return 1.0F + MiscUtils.RNG.randomFloat();
    }

    @Override
    public float getKnockbackStrengthH() {
        return 0.01F;
    }

    @Override
    public float getKnockbackStrengthV() {
        return 0.2F;
    }

    @Override
    public SoundEvent getRicochetSound() {
        return SoundEvents.GHAST_SHOOT;
    }

    @Override
    public float getArc() {
        return 0.1F;
    }

    @Override
    public void onPostHit(Entity e, DamageSource dmgSource) {
        boolean hasCoal = this.getShooter() instanceof ISoldier<?> soldier && soldier.hasUpgrade(Upgrades.EM_COAL, EnumUpgradeType.ENHANCEMENT);
        e.igniteForSeconds(hasCoal ? 10.0F : 5.0F);
    }
}
