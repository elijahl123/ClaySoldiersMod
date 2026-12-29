/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.projectile;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public abstract class EntityClayProjectile
        extends Entity
        implements TraceableEntity
{
    private static final double MAX_DISTANCE = 32.0D;

    @Nullable
    private UUID shooterUUID;
    @Nullable
    private Entity shooterCache;
    @Nullable
    private UUID targetUUID;
    @Nullable
    private Entity targetCache;
    private boolean homing;

    protected EntityClayProjectile(EntityType<? extends EntityClayProjectile> entityType, Level level) {
        super(entityType, level);
    }

    protected EntityClayProjectile(EntityType<? extends EntityClayProjectile> entityType, Level level, Entity shooter, Entity target) {
        this(entityType, level);

        double y = shooter.getEyeY() - 0.1D;
        this.setPos(shooter.getX(), y, shooter.getZ());
        this.setOldPosAndRot();

        this.shooterUUID = shooter.getUUID();
        this.shooterCache = shooter;
        this.targetUUID = target.getUUID();
        this.targetCache = target;

        Vec3 targetVec = getVectorTo(this.position(), target);
        this.setHeadingFromVec(targetVec.normalize());
        this.addDeltaMovement(new Vec3(0.0D, this.getArc() * targetVec.horizontalDistance() * 0.05D, 0.0D));
    }

    /** Makes the projectile follow its target. */
    public void setHoming() {
        this.homing = true;
    }

    private static Vec3 getVectorTo(Vec3 position, Entity target) {
        return new Vec3(target.getX() - position.x, target.getY() + target.getBbHeight() / 1.4D - position.y, target.getZ() - position.z);
    }

    private void setHeadingFromVec(Vec3 vector) {
        double scatterVal = this.homing ? 0.0D : this.getScatterValue();
        float initSpeed = this.getInitialSpeedMultiplier();
        this.setDeltaMovement(vector.x * initSpeed + (MiscUtils.RNG.randomDouble() * 2.0D - 1.0D) * scatterVal,
                              vector.y * initSpeed + (MiscUtils.RNG.randomDouble() * 2.0D - 1.0D) * scatterVal,
                              vector.z * initSpeed + (MiscUtils.RNG.randomDouble() * 2.0D - 1.0D) * scatterVal);

        this.setYRot(getYaw(vector));
        this.setXRot(getPitch(vector));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    private static float getYaw(Vec3 vector) {
        return (float) (Mth.atan2(vector.x, vector.z) * Mth.RAD_TO_DEG);
    }

    private static float getPitch(Vec3 vector) {
        return (float) (Mth.atan2(vector.y, vector.horizontalDistance()) * Mth.RAD_TO_DEG);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) { }

    @Nullable
    public Entity getShooter() {
        this.shooterCache = this.resolveEntity(this.shooterCache, this.shooterUUID);
        return this.shooterCache;
    }

    @Nullable
    public Entity getTarget() {
        this.targetCache = this.resolveEntity(this.targetCache, this.targetUUID);
        return this.targetCache;
    }

    @Nullable
    private Entity resolveEntity(@Nullable Entity cache, @Nullable UUID uuid) {
        return cache == null && uuid != null && this.level() instanceof ServerLevel serverLevel ? serverLevel.getEntity(uuid) : cache;
    }

    @Nullable
    @Override
    public Entity getOwner() {
        return this.getShooter();
    }

    @Override
    public void tick() {
        super.tick();

        if( this.level() instanceof ServerLevel serverLevel ) {
            Entity shooter = this.getShooter();
            if( shooter != null && this.distanceTo(shooter) > MAX_DISTANCE ) {
                this.discard();
                return;
            }

            Entity target = this.getTarget();
            if( this.homing && target != null && target.isAlive() ) {
                this.setHeadingFromVec(getVectorTo(this.position(), target).normalize());
                this.needsSync = true;
            }

            if( this.doCollisionCheck(serverLevel) ) {
                return;
            }
        }

        Vec3 motion = this.getDeltaMovement();
        this.setPos(this.position().add(motion));
        this.setXRot(Mth.rotLerp(0.2F, this.xRotO, getPitch(motion)));
        this.setYRot(Mth.rotLerp(0.2F, this.yRotO, getYaw(motion)));

        float speed = this.getSpeedMultiplierAir();
        if( this.isInWater() ) {
            for( int i = 0; i < 4; i++ ) {
                this.level().addParticle(ParticleTypes.BUBBLE, this.getX() - motion.x * 0.25D, this.getY() - motion.y * 0.25D, this.getZ() - motion.z * 0.25D,
                                         motion.x, motion.y, motion.z);
            }

            speed = this.getSpeedMultiplierLiquid();
        }

        this.setDeltaMovement(motion.x * speed, motion.y * speed - this.getArc() * 0.1D, motion.z * speed);
        this.applyEffectsFromBlocks();
    }

    /** @return <tt>true</tt>, if this projectile hit something */
    private boolean doCollisionCheck(ServerLevel level) {
        Vec3 posVec = this.position();
        Vec3 futurePosVec = posVec.add(this.getDeltaMovement());
        BlockHitResult hitBlock = level.clip(new ClipContext(posVec, futurePosVec, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if( hitBlock.getType() != HitResult.Type.MISS ) {
            futurePosVec = hitBlock.getLocation();
        }

        Entity target = this.getTarget();
        if( target != null && target.isAlive() && target.isPickable() && !(target instanceof Player player && player.getAbilities().invulnerable) ) {
            AABB collisionBox = target.getBoundingBox().inflate(0.1D);
            Vec3 hitVec = collisionBox.contains(posVec) ? posVec : collisionBox.clip(posVec, futurePosVec).orElse(null);
            if( hitVec != null ) {
                this.onEntityHit(level, target);
                this.processHit(hitVec);
                return true;
            }
        }

        if( hitBlock.getType() != HitResult.Type.MISS ) {
            this.onBlockHit(hitBlock.getBlockPos());
            this.processHit(hitBlock.getLocation());
            return true;
        }

        return false;
    }

    private void onEntityHit(ServerLevel level, Entity target) {
        Entity shooter = this.getShooter();
        MutableFloat dmg = new MutableFloat(this.getDamage(target));
        DamageSource damagesource = this.getProjDamageSource(target);

        if( this.isOnFire() && !(target instanceof Enderman) ) {
            target.igniteForSeconds(5.0F);
        }

        if( shooter instanceof EntityClaySoldier soldier ) {
            soldier.callUpgradeFunc(EnumUpgFunctions.ON_ATTACK, upg -> upg.getUpgrade().onAttack(soldier, upg, target, damagesource, dmg));
        }

        boolean preHitNeedsSync = target.needsSync;
        Vec3 preHitMotion = target.getDeltaMovement();

        if( this.onPreHit(target, damagesource, dmg) && target.hurtServer(level, damagesource, dmg.floatValue()) ) {
            if( shooter instanceof EntityClaySoldier soldier ) {
                soldier.callUpgradeFunc(EnumUpgFunctions.ON_ATTACK_SUCCESS, upg -> upg.getUpgrade().onAttackSuccess(soldier, upg, target));
            }

            // replaces the knockback caused by the attack with the one of this projectile
            target.needsSync = preHitNeedsSync;
            target.setDeltaMovement(preHitMotion);

            this.onPostHit(target, damagesource);

            if( target instanceof LivingEntity living ) {
                living.setArrowCount(living.getArrowCount() + 1);

                double deltaX = this.getX() - living.getX();
                double deltaZ = this.getZ() - living.getZ();
                while( deltaX * deltaX + deltaZ * deltaZ < 0.0001D ) {
                    deltaZ = (MiscUtils.RNG.randomDouble() - MiscUtils.RNG.randomDouble()) * 0.01D;
                    deltaX = (MiscUtils.RNG.randomDouble() - MiscUtils.RNG.randomDouble()) * 0.01D;
                }

                this.knockBackEntity(living, deltaX, deltaZ);

                EnchantmentHelper.doPostAttackEffects(level, living, damagesource);
            }
        }
    }

    public DamageSource getProjDamageSource(Entity hitEntity) {
        return this.damageSources().thrown(this, MiscUtils.defIfNull(this.getShooter(), this));
    }

    private void knockBackEntity(LivingEntity living, double deltaX, double deltaZ) {
        if( this.random.nextDouble() >= living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) ) {
            double normXZ = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
            double kbStrengthXZ = this.getKnockbackStrengthH();
            Vec3 motion = living.getDeltaMovement();

            living.setDeltaMovement(motion.x / 2.0D - deltaX / normXZ * kbStrengthXZ,
                                    Math.min(motion.y / 2.0D + this.getKnockbackStrengthV(), 0.4D),
                                    motion.z / 2.0D - deltaZ / normXZ * kbStrengthXZ);
            living.needsSync = true;
        }
    }

    private void processHit(Vec3 hitVec) {
        this.setPos(hitVec);
        this.playSound(this.getRicochetSound(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
        this.discard();
    }

    protected void onBlockHit(BlockPos pos) { }

    public abstract float getInitialSpeedMultiplier();

    public abstract float getDamage(Entity e);

    public abstract float getKnockbackStrengthH();

    public abstract float getKnockbackStrengthV();

    public abstract SoundEvent getRicochetSound();

    public abstract float getArc();

    public double getScatterValue() {
        return 0.0D;
    }

    public float getSpeedMultiplierAir() {
        return 1.0F;
    }

    public float getSpeedMultiplierLiquid() {
        return 0.8F;
    }

    public boolean onPreHit(Entity e, DamageSource dmgSource, MutableFloat dmg) {
        return !(e instanceof WitherBoss wither && wither.isPowered() && dmgSource.is(DamageTypeTags.IS_PROJECTILE));
    }

    public void onPostHit(Entity e, DamageSource dmgSource) { }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.shooterUUID = input.read("shooter", UUIDUtil.STRING_CODEC).orElse(null);
        this.targetUUID = input.read("target", UUIDUtil.STRING_CODEC).orElse(null);
        this.homing = input.getBooleanOr("homing", false);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.storeNullable("shooter", UUIDUtil.STRING_CODEC, this.shooterUUID);
        output.storeNullable("target", UUIDUtil.STRING_CODEC, this.targetUUID);
        output.putBoolean("homing", this.homing);
    }
}
