/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.projectile;

import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class EntityProjectileGravel
        extends EntityClayProjectile
{
    public EntityProjectileGravel(EntityType<? extends EntityProjectileGravel> entityType, Level level) {
        super(entityType, level);
    }

    public EntityProjectileGravel(Level level, Entity shooter, Entity target) {
        super(EntityRegistry.PROJECTILE_GRAVEL, level, shooter, target);
    }

    @Override
    public float getInitialSpeedMultiplier() {
        return 0.5F;
    }

    @Override
    public float getDamage(Entity e) {
        return 2.0F + MiscUtils.RNG.randomFloat();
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
        return CsmSounds.GRAVEL_BREAK;
    }

    @Override
    public float getArc() {
        return 0.1F;
    }
}
