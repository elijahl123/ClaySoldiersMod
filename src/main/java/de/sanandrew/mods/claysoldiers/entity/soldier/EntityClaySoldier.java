/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.soldier;

import de.sanandrew.mods.claysoldiers.api.NBTConstants;
import de.sanandrew.mods.claysoldiers.api.attribute.CsmMobAttributes;
import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.api.entity.ITargetingEntity;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ITeam;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffect;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffectInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.event.SoldierDeathEvent;
import de.sanandrew.mods.claysoldiers.api.event.SoldierTargetEnemyEvent;
import de.sanandrew.mods.claysoldiers.config.CsmConfig;
import de.sanandrew.mods.claysoldiers.entity.EntityHelper;
import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.entity.ai.EntityAIFollowEnemy;
import de.sanandrew.mods.claysoldiers.entity.ai.EntityAIFollowInventory;
import de.sanandrew.mods.claysoldiers.entity.ai.EntityAIFollowTarget;
import de.sanandrew.mods.claysoldiers.entity.ai.EntityAIMoveAwayFromCorners;
import de.sanandrew.mods.claysoldiers.entity.ai.EntityAISearchInventory;
import de.sanandrew.mods.claysoldiers.entity.ai.EntityAISearchTarget;
import de.sanandrew.mods.claysoldiers.entity.ai.PathHelper;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.network.PacketManager;
import de.sanandrew.mods.claysoldiers.network.datasync.DataSerializerUUID;
import de.sanandrew.mods.claysoldiers.network.datasync.DataWatcherBooleans;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncEffects;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncUpgrades;
import de.sanandrew.mods.claysoldiers.registry.effect.EffectRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeEntry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;
import de.sanandrew.mods.claysoldiers.util.UuidUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.TriState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jspecify.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Consumer;

public class EntityClaySoldier
        extends PathfinderMob
        implements ISoldier<EntityClaySoldier>, ITargetingEntity<EntityClaySoldier>
{
    private static final EntityDataAccessor<UUID> TEAM_PARAM = SynchedEntityData.defineId(EntityClaySoldier.class, DataSerializerUUID.INSTANCE);
    private static final EntityDataAccessor<Byte> TEXTURE_TYPE_PARAM = SynchedEntityData.defineId(EntityClaySoldier.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> TEXTURE_ID_PARAM = SynchedEntityData.defineId(EntityClaySoldier.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> BOOLEANS_PARAM = SynchedEntityData.defineId(EntityClaySoldier.class, EntityDataSerializers.INT);

    private static final EntityDimensions BIG_DIMENSIONS = EntityDimensions.scalable(0.34F, 0.8F);

    private final DataWatcherBooleans dwBooleans;

    private final Map<EnumUpgFunctions, ConcurrentNavigableMap<Integer, Queue<ISoldierUpgradeInst>>> upgradeFuncMap;
    private final Queue<ISoldierUpgradeInst> upgradeSyncList;
    private final Map<UpgradeEntry, ISoldierUpgradeInst> upgradeMap;

    private final Queue<Goal> removedTasks;

    private final Map<ISoldierEffect, ISoldierEffectInst> effectMap;
    private final Queue<ISoldierEffectInst> effectSyncList;

    private ItemStack doll = ItemStack.EMPTY;

    @Nullable
    public Boolean i58O55;
    @Nullable
    public Entity followingEntity;
    @Nullable
    public BlockPos followingBlock;

    private double prevChasingPosX;
    private double prevChasingPosY;
    private double prevChasingPosZ;
    private double chasingPosX;
    private double chasingPosY;
    private double chasingPosZ;

    private final PathHelper pathHelper;

    public EntityClaySoldier(EntityType<? extends EntityClaySoldier> entityType, Level level) {
        super(entityType, level);

        this.dwBooleans = new DataWatcherBooleans(this, BOOLEANS_PARAM);

        this.upgradeFuncMap = initUpgFuncMap();
        this.upgradeSyncList = new ConcurrentLinkedQueue<>();
        this.upgradeMap = new ConcurrentHashMap<>();

        this.removedTasks = new ConcurrentLinkedQueue<>();

        this.effectSyncList = new ConcurrentLinkedQueue<>();
        this.effectMap = new ConcurrentHashMap<>();

        this.getNavigation().setCanFloat(true);
        this.pathHelper = new PathHelper(this, this.goalSelector);
    }

    public EntityClaySoldier(Level level, ITeam team, ItemStack doll) {
        this(level, team);

        this.doll = doll;
        this.setLeftHanded(MiscUtils.RNG.randomInt(100) < 10);
    }

    public EntityClaySoldier(Level level, ITeam team) {
        this(EntityRegistry.CLAY_SOLDIER, level);
        this.entityData.set(TEAM_PARAM, team.getId());

        if( MiscUtils.RNG.randomInt(1_000_000) == 0 ) {
            int[] texIds = team.getUniqueTextureIds();
            if( texIds.length > 0 ) {
                this.setUniqueTextureId((byte) texIds[MiscUtils.RNG.randomInt(texIds.length)]);
            }
        } else if( MiscUtils.RNG.randomInt(250) == 0 ) {
            int[] texIds = team.getRareTextureIds();
            if( texIds.length > 0 ) {
                this.setRareTextureId((byte) texIds[MiscUtils.RNG.randomInt(texIds.length)]);
            }
        } else {
            int[] texIds = team.getNormalTextureIds();
            this.setNormalTextureId((byte) texIds[MiscUtils.RNG.randomInt(10) < 2 ? MiscUtils.RNG.randomInt(texIds.length) : 0]);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.ATTACK_DAMAGE, CsmConfig.Entities.Soldiers.attackDamage)
                                    .add(Attributes.MOVEMENT_SPEED, CsmConfig.Entities.Soldiers.movementSpeed)
                                    .add(Attributes.MAX_HEALTH, CsmConfig.Entities.Soldiers.maxHealth)
                                    .add(Attributes.FOLLOW_RANGE, CsmConfig.Entities.Soldiers.followRange)
                                    .add(Attributes.STEP_HEIGHT, 0.1D)
                                    .add(CsmMobAttributes.KB_RESISTANCE)
                                    .add(CsmMobAttributes.MV_FWDIRECTION);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);

        builder.define(TEAM_PARAM, TeamRegistry.NULL_TEAM.getId());
        builder.define(TEXTURE_TYPE_PARAM, (byte) 0x00);
        builder.define(TEXTURE_ID_PARAM, (byte) 0x00);
        builder.define(BOOLEANS_PARAM, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new EntityAIMoveAwayFromCorners(this, 0.75D));
        this.goalSelector.addGoal(1, new EntityAIFollowTarget.Fallen(this, 1.0D));
        this.goalSelector.addGoal(2, new EntityAIFollowTarget.Upgrade(this, 1.0D));
        this.goalSelector.addGoal(2, new EntityAIFollowTarget.Mount(this, 1.0D));
        this.goalSelector.addGoal(2, new EntityAIFollowInventory(this, 1.0D));
        this.goalSelector.addGoal(3, new EntityAIFollowTarget.King(this, 1.0D));
        this.goalSelector.addGoal(4, new EntityAIFollowEnemy.RangedSoldier(this, 1.0D));
        this.goalSelector.addGoal(5, new EntityAIFollowEnemy.Meelee(this, 1.0D));
        this.goalSelector.addGoal(6, new MoveTowardsRestrictionGoal(this, 0.5D));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.5D));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new EntityAISearchTarget.Fallen(this));
        this.targetSelector.addGoal(2, new EntityAISearchTarget.Upgrade(this));
        this.targetSelector.addGoal(2, new EntityAISearchInventory(this));
        this.targetSelector.addGoal(2, new EntityAISearchTarget.Mount(this));
        this.targetSelector.addGoal(3, new EntityAISearchTarget.King(this));
        this.targetSelector.addGoal(4, new EntityAISearchTarget.Enemy(this));
    }

    //region upgrades
    @Override
    public boolean hasMainHandUpgrade() {
        return this.dwBooleans.getBit(DataWatcherBooleans.Soldier.HAS_MAINHAND_UPG.bit);
    }

    @Override
    public boolean hasOffHandUpgrade() {
        return this.dwBooleans.getBit(DataWatcherBooleans.Soldier.HAS_OFFHAND_UPG.bit);
    }

    @Override
    public boolean hasBehaviorUpgrade() {
        return this.dwBooleans.getBit(DataWatcherBooleans.Soldier.HAS_BEHAVIOR_UPG.bit);
    }

    @Override
    public void destroyUpgrade(ISoldierUpgrade upgrade, EnumUpgradeType type, boolean silent) {
        ISoldierUpgradeInst inst = this.upgradeMap.remove(new UpgradeEntry(upgrade, type));
        if( inst != null ) {
            this.upgradeSyncList.remove(inst);
            this.upgradeFuncMap.forEach((key, val) -> val.values().forEach(queue -> queue.remove(inst)));

            this.setHandUpgrade(type, false);

            upgrade.onDestroyed(this, inst);
            this.callUpgradeFunc(EnumUpgFunctions.ON_OTHR_DESTROYED, othrInst -> othrInst.getUpgrade().onUpgradeDestroyed(this, othrInst, inst));

            if( !this.level().isClientSide() ) {
                if( upgrade.syncData() ) {
                    PacketManager.sendToAllTracking(PacketSyncUpgrades.create(this, false, List.of(inst)), this);
                }

                if( !silent ) {
                    ClaySoldiersMod.proxy.spawnParticle(EnumParticle.ITEM_BREAK, this.level(), this.getX(), this.getEyeY(), this.getZ(), inst.getSavedStack());
                }
            }
        }
    }

    @Override
    @Nullable
    public ISoldierUpgradeInst addUpgrade(@Nullable ISoldierUpgrade upgrade, ItemStack stack) {
        return upgrade == null ? null : this.addUpgrade(upgrade, upgrade.getType(this), stack);
    }

    @Override
    @Nullable
    public ISoldierUpgradeInst addUpgrade(@Nullable ISoldierUpgrade upgrade, EnumUpgradeType type, ItemStack stack) {
        if( upgrade == null ) {
            return null;
        }

        ISoldierUpgradeInst upgInst = new SoldierUpgrade(upgrade, type, stack.copyWithCount(1));
        this.addUpgradeInternal(upgInst);
        upgrade.onAdded(this, stack, upgInst);
        this.callUpgradeFunc(EnumUpgFunctions.ON_UPGRADE_ADDED, upgInstCl -> upgInstCl.getUpgrade().onUpgradeAdded(this, upgInstCl, upgInst));

        if( upgrade.syncData() && !this.level().isClientSide() ) {
            PacketManager.sendToAllTracking(PacketSyncUpgrades.create(this, true, List.of(upgInst)), this);
        }

        return upgInst;
    }

    private void addUpgradeInternal(ISoldierUpgradeInst instance) {
        ISoldierUpgrade upgrade = instance.getUpgrade();
        this.upgradeMap.put(new UpgradeEntry(upgrade, instance.getUpgradeType()), instance);
        if( upgrade.syncData() ) {
            this.upgradeSyncList.add(instance);
        }

        for( EnumUpgFunctions func : UpgradeRegistry.getFuncCalls(upgrade) ) {
            this.upgradeFuncMap.get(func).computeIfAbsent(upgrade.getPriority(), k -> new ConcurrentLinkedQueue<>()).add(instance);
        }

        this.setHandUpgrade(instance.getUpgradeType(), true);
    }

    private void setHandUpgrade(EnumUpgradeType type, boolean hasUpgrade) {
        switch( type ) {
            case MAIN_HAND -> this.setMainhandUpg(hasUpgrade);
            case OFF_HAND -> this.setOffhandUpg(hasUpgrade);
            case BEHAVIOR -> this.setBehaviorUpg(hasUpgrade);
            default -> { }
        }
    }

    @Override
    public boolean hasUpgrade(UUID id, EnumUpgradeType type) {
        return this.hasUpgrade(UpgradeRegistry.INSTANCE.getUpgrade(id), type);
    }

    @Override
    public boolean hasUpgrade(@Nullable ISoldierUpgrade upgrade, EnumUpgradeType type) {
        return upgrade != null && this.upgradeMap.containsKey(new UpgradeEntry(upgrade, type));
    }

    @Override
    public boolean canPickupUpgrade(@Nullable ISoldierUpgrade upgrade, ItemStack stack) {
        if( upgrade != null ) {
            EnumUpgradeType type = upgrade.getType(this);

            return upgrade.isApplicable(this, stack) && !this.upgradeMap.containsKey(new UpgradeEntry(upgrade, type))
                           && (type != EnumUpgradeType.MAIN_HAND || !this.hasMainHandUpgrade())
                           && (type != EnumUpgradeType.OFF_HAND || !this.hasOffHandUpgrade())
                           && (type != EnumUpgradeType.BEHAVIOR || !this.hasBehaviorUpgrade());
        }

        return false;
    }

    @Override
    public long countUpgradesOfType(EnumUpgradeType type) {
        return this.upgradeMap.keySet().stream().filter(entry -> entry.type == type).count();
    }

    public void pickupUpgrade(ItemEntity item) {
        ItemStack stack = item.getItem();
        if( stack.isEmpty() ) {
            return;
        }

        ISoldierUpgrade upg = UpgradeRegistry.INSTANCE.getUpgrade(stack);
        if( upg == null || this.hasUpgrade(upg, upg.getType(this)) ) {
            return;
        }

        ISoldierUpgradeInst upgInst = this.addUpgrade(upg, upg.getType(this), stack);
        if( upgInst != null ) {
            if( Arrays.asList(UpgradeRegistry.getFuncCalls(upg)).contains(EnumUpgFunctions.ON_PICKUP) ) {
                upg.onPickup(this, item, upgInst);
            }

            if( stack.isEmpty() ) {
                item.discard();
            }
        }
    }

    public void callUpgradeFunc(EnumUpgFunctions funcCall, final Consumer<ISoldierUpgradeInst> forEach) {
        this.upgradeFuncMap.get(funcCall).forEach((key, val) -> val.forEach(forEach));
    }

    @Override
    @Nullable
    public ISoldierUpgradeInst getUpgradeInstance(ISoldierUpgrade upgrade, EnumUpgradeType type) {
        return this.upgradeMap.get(new UpgradeEntry(upgrade, type));
    }

    @Override
    @Nullable
    public ISoldierUpgradeInst getUpgradeInstance(UUID upgradeId, EnumUpgradeType type) {
        return this.getUpgradeInstance(UpgradeRegistry.INSTANCE.getUpgrade(upgradeId), type);
    }

    public void setMainhandUpg(boolean hasUpgrade) {
        this.dwBooleans.setBit(DataWatcherBooleans.Soldier.HAS_MAINHAND_UPG.bit, hasUpgrade);
    }

    public void setOffhandUpg(boolean hasUpgrade) {
        this.dwBooleans.setBit(DataWatcherBooleans.Soldier.HAS_OFFHAND_UPG.bit, hasUpgrade);
    }

    public void setBehaviorUpg(boolean hasUpgrade) {
        this.dwBooleans.setBit(DataWatcherBooleans.Soldier.HAS_BEHAVIOR_UPG.bit, hasUpgrade);
    }

    private static EnumMap<EnumUpgFunctions, ConcurrentNavigableMap<Integer, Queue<ISoldierUpgradeInst>>> initUpgFuncMap() {
        EnumMap<EnumUpgFunctions, ConcurrentNavigableMap<Integer, Queue<ISoldierUpgradeInst>>> enumMap = new EnumMap<>(EnumUpgFunctions.class);
        Arrays.asList(EnumUpgFunctions.VALUES).forEach(val -> enumMap.put(val, new ConcurrentSkipListMap<>()));

        return enumMap;
    }
    //endregion

    //region effects
    @Override
    public void expireEffect(ISoldierEffect effect) {
        ISoldierEffectInst inst = this.effectMap.remove(effect);
        if( inst == null ) {
            return;
        }

        this.effectSyncList.remove(inst);
        effect.onExpired(this, inst);
        if( effect.syncData() && !this.level().isClientSide() ) {
            PacketManager.sendToAllTracking(PacketSyncEffects.create(this, false, List.of(inst)), this);
        }
    }

    @Override
    @Nullable
    public ISoldierEffectInst addEffect(@Nullable ISoldierEffect effect, int duration) {
        if( effect == null ) {
            return null;
        }

        ISoldierEffectInst effInst = new SoldierEffect(effect, duration);
        this.addEffectInternal(effInst);
        effect.onAdded(this, effInst);

        if( effect.syncData() && !this.level().isClientSide() ) {
            PacketManager.sendToAllTracking(PacketSyncEffects.create(this, true, List.of(effInst)), this);
        }

        return effInst;
    }

    private void addEffectInternal(ISoldierEffectInst instance) {
        ISoldierEffect effect = instance.getEffect();
        ISoldierEffectInst prevInstance = this.effectMap.put(effect, instance);
        if( prevInstance != null ) {
            this.effectSyncList.remove(prevInstance);
        }
        if( effect.syncData() ) {
            this.effectSyncList.add(instance);
        }
    }

    @Override
    public boolean hasEffect(UUID effectId) {
        return this.hasEffect(EffectRegistry.INSTANCE.getEffect(effectId));
    }

    @Override
    public boolean hasEffect(@Nullable ISoldierEffect effect) {
        return effect != null && this.effectMap.containsKey(effect);
    }

    @Override
    public int getEffectDurationLeft(@Nullable ISoldierEffect effect) {
        ISoldierEffectInst inst = this.getEffectInstance(effect);
        return inst != null ? inst.getDurationLeft() : -1;
    }

    @Override
    public int getEffectDurationLeft(UUID effectId) {
        return this.getEffectDurationLeft(EffectRegistry.INSTANCE.getEffect(effectId));
    }

    @Override
    @Nullable
    public ISoldierEffectInst getEffectInstance(UUID effectId) {
        return this.getEffectInstance(EffectRegistry.INSTANCE.getEffect(effectId));
    }

    @Override
    @Nullable
    public ISoldierEffectInst getEffectInstance(@Nullable ISoldierEffect entry) {
        return entry == null ? null : this.effectMap.get(entry);
    }
    //endregion

    //region ai and movement
    private float getMovementDirection() {
        return (float) this.getAttributeValue(CsmMobAttributes.MV_FWDIRECTION);
    }

    @Override
    public void setSpeed(float speed) {
        super.setSpeed(speed * this.getMovementDirection());
    }

    @Override
    public void setZza(float zza) {
        super.setZza(zza * this.getMovementDirection());
    }

    @Override
    public void setXxa(float xxa) {
        super.setXxa(xxa * this.getMovementDirection());
    }

    @Override
    protected float getFlyingSpeed() {
        return 0.2F;
    }

    @Override
    public void jumpFromGround() {
        super.jumpFromGround();

        if( this.hasUpgrade(Upgrades.MC_RABBITFOOT, EnumUpgradeType.MISC) ) {
            this.addDeltaMovement(new Vec3(0.0D, 0.25D, 0.0D));
        }
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource damageSource) {
        if( this.hasUpgrade(Upgrades.MC_FEATHER, EnumUpgradeType.MISC) && !this.hasUpgrade(Upgrades.CR_IRONINGOT, EnumUpgradeType.CORE) && !this.isPassenger() ) {
            return false;
        }

        return super.causeFallDamage(fallDistance, damageModifier, damageSource);
    }

    @Override
    public void removeTask(Goal task) {
        this.removedTasks.offer(task);
    }

    @Override
    public void setBreathableUnderwater(boolean breathable) {
        this.dwBooleans.setBit(DataWatcherBooleans.Soldier.BREATHE_WATER.bit, breathable);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if( !(target instanceof LivingEntity trevor) ) {
            return false;
        }

        MutableFloat attackDmg = new MutableFloat(this.getAttributeValue(Attributes.ATTACK_DAMAGE));
        DamageSource dmgSrc = this.damageSources().mobAttack(this);

        this.callUpgradeFunc(EnumUpgFunctions.ON_ATTACK, upg -> upg.getUpgrade().onAttack(this, upg, trevor, dmgSrc, attackDmg));
        boolean attackSuccess = trevor.hurtServer(level, dmgSrc, attackDmg.floatValue());

        if( attackSuccess ) {
            if( Boolean.TRUE.equals(this.i58O55) ) {
                level.getEntitiesOfClass(EntityClaySoldier.class, this.getBoundingBox().inflate(1.0D), entity -> entity != trevor && entity.getSoldierTeam() != this.getSoldierTeam())
                     .forEach(entity -> entity.hurtServer(level, dmgSrc, attackDmg.floatValue()));
            }

            float additDifficulty = level.getCurrentDifficultyAt(this.blockPosition()).getEffectiveDifficulty();
            if( this.isOnFire() && this.random.nextFloat() < additDifficulty * 0.3F ) {
                trevor.igniteForSeconds(2 * (int) additDifficulty);
            }

            this.setLastHurtMob(trevor);
            this.callUpgradeFunc(EnumUpgFunctions.ON_ATTACK_SUCCESS, upg -> upg.getUpgrade().onAttackSuccess(this, upg, trevor));
        }

        return attackSuccess;
    }

    @Override
    public void igniteForTicks(int numberOfTicks) {
        super.igniteForTicks(numberOfTicks);
        MutableInt modFire = new MutableInt(this.getRemainingFireTicks());
        this.callUpgradeFunc(EnumUpgFunctions.ON_SET_FIRE, upg -> upg.getUpgrade().onSetFire(this, upg, modFire));
        this.setRemainingFireTicks(modFire.intValue());
    }

    @Override
    protected float getWaterSlowDown() {
        return 0.9F;
    }

    @Override
    public void tick() {
        if( !this.level().isClientSide() ) {
            this.removedTasks.forEach(this.goalSelector::removeGoal);
            this.removedTasks.forEach(this.targetSelector::removeGoal);
            this.removedTasks.clear();

            if( this.followingEntity != null && !this.followingEntity.isAlive() ) {
                this.followingEntity = null;
            }
            if( this.followingBlock != null && (!this.level().isLoaded(this.followingBlock) || this.level().isEmptyBlock(this.followingBlock)) ) {
                this.followingBlock = null;
            }

            this.pathHelper.update();
        }

        super.tick();

        if( this.i58O55 == null ) {
            this.i58O55 = this.i58055();
            if( this.i58O55 ) {
                this.refreshDimensions();
            }
        }

        this.updateCape();

        this.callUpgradeFunc(EnumUpgFunctions.ON_TICK, upg -> upg.getUpgrade().onTick(this, upg));

        this.effectMap.forEach((effect, inst) -> {
            if( inst.getDurationLeft() > 0 ) {
                inst.decreaseDuration(1);
            }

            effect.onTick(this, inst);

            if( !this.level().isClientSide() && inst.getDurationLeft() == 0 ) {
                this.expireEffect(effect);
            }
        });
    }

    @Override
    public boolean canBreatheUnderwater() {
        return this.dwBooleans.getBit(DataWatcherBooleans.Soldier.BREATHE_WATER.bit);
    }
    //endregion

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return Boolean.TRUE.equals(this.i58O55) ? BIG_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override
    public ITeam getSoldierTeam() {
        return TeamRegistry.INSTANCE.getTeam(this.entityData.get(TEAM_PARAM));
    }

    @Override
    public double getReach() {
        return 0.5D + (this.hasUpgrade(Upgrades.MH_BONE, EnumUpgradeType.MAIN_HAND) ? 0.2D : 0.0D);
    }

    @Override
    public EntityClaySoldier getEntity() {
        return this;
    }

    @Override
    public int getTextureType() {
        return this.entityData.get(TEXTURE_TYPE_PARAM);
    }

    @Override
    public int getTextureId() {
        return this.entityData.get(TEXTURE_ID_PARAM);
    }

    @Override
    public void setNormalTextureId(byte id) {
        this.setTextureId((byte) 0x00, id, this.getSoldierTeam().getNormalTextureIds());
    }

    @Override
    public void setRareTextureId(byte id) {
        this.setTextureId((byte) 0x01, id, this.getSoldierTeam().getRareTextureIds());
    }

    @Override
    public void setUniqueTextureId(byte id) {
        this.setTextureId((byte) 0x02, id, this.getSoldierTeam().getUniqueTextureIds());
    }

    private void setTextureId(byte type, byte id, int[] textureIds) {
        if( id < 0 || id >= textureIds.length ) {
            return;
        }

        this.entityData.set(TEXTURE_TYPE_PARAM, type);
        this.entityData.set(TEXTURE_ID_PARAM, id);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.store(NBTConstants.E_SOLDIER_TEAM, UUIDUtil.STRING_CODEC, this.entityData.get(TEAM_PARAM));
        output.putByte(NBTConstants.E_SOLDIER_TEXTYPE, this.entityData.get(TEXTURE_TYPE_PARAM));
        output.putByte(NBTConstants.E_SOLDIER_TEXID, this.entityData.get(TEXTURE_ID_PARAM));
        output.store(NBTConstants.E_SOLDIER_DOLL, ItemStack.OPTIONAL_CODEC, this.doll);

        ValueOutput.ValueOutputList upgrades = output.childrenList(NBTConstants.E_SOLDIER_UPGRADES);
        this.upgradeMap.forEach((upgEntry, upgInst) -> {
            UUID id = UpgradeRegistry.INSTANCE.getId(upgEntry.upgrade);
            if( id != null ) {
                CompoundTag customNbt = new CompoundTag();
                upgEntry.upgrade.onSave(this, upgInst, customNbt);

                ValueOutput upgOutput = upgrades.addChild();
                upgOutput.store(NBTConstants.N_UPGRADE_ID, UUIDUtil.STRING_CODEC, id);
                upgOutput.putByte(NBTConstants.N_UPGRADE_TYPE, (byte) upgEntry.type.ordinal());
                upgOutput.store(NBTConstants.N_UPGRADE_NBT, CompoundTag.CODEC, upgInst.getNbtData());
                upgOutput.store(NBTConstants.N_UPGRADE_ITEM, ItemStack.OPTIONAL_CODEC, upgInst.getSavedStack());
                upgOutput.store(NBTConstants.N_CUSTOM_NBT, CompoundTag.CODEC, customNbt);
            }
        });

        ValueOutput.ValueOutputList effects = output.childrenList(NBTConstants.E_SOLDIER_EFFECTS);
        this.effectMap.forEach((effect, effInst) -> {
            UUID id = EffectRegistry.INSTANCE.getId(effect);
            if( id != null ) {
                CompoundTag customNbt = new CompoundTag();
                effect.onSave(this, effInst, customNbt);

                ValueOutput effOutput = effects.addChild();
                effOutput.store(NBTConstants.N_EFFECT_ID, UUIDUtil.STRING_CODEC, id);
                effOutput.putInt(NBTConstants.N_EFFECT_DURATION, effInst.getDurationLeft());
                effOutput.store(NBTConstants.N_EFFECT_NBT, CompoundTag.CODEC, effInst.getNbtData());
                effOutput.store(NBTConstants.N_CUSTOM_NBT, CompoundTag.CODEC, customNbt);
            }
        });

        this.dwBooleans.writeToNbt(output);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);

        this.entityData.set(TEAM_PARAM, input.read(NBTConstants.E_SOLDIER_TEAM, UUIDUtil.STRING_CODEC).orElse(UuidUtils.EMPTY_UUID));
        this.entityData.set(TEXTURE_TYPE_PARAM, input.getByteOr(NBTConstants.E_SOLDIER_TEXTYPE, (byte) 0));
        this.entityData.set(TEXTURE_ID_PARAM, input.getByteOr(NBTConstants.E_SOLDIER_TEXID, (byte) 0));
        this.doll = input.read(NBTConstants.E_SOLDIER_DOLL, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);

        this.upgradeMap.clear();
        this.upgradeSyncList.clear();
        this.upgradeFuncMap.values().forEach(Map::clear);
        this.effectMap.clear();
        this.effectSyncList.clear();

        for( ValueInput upgInput : input.childrenListOrEmpty(NBTConstants.E_SOLDIER_UPGRADES) ) {
            ISoldierUpgrade upgrade = upgInput.read(NBTConstants.N_UPGRADE_ID, UUIDUtil.STRING_CODEC).map(UpgradeRegistry.INSTANCE::getUpgrade).orElse(null);
            int type = upgInput.getByteOr(NBTConstants.N_UPGRADE_TYPE, (byte) -1);
            if( upgrade != null && type >= 0 && type < EnumUpgradeType.VALUES.length ) {
                ItemStack upgStack = upgInput.read(NBTConstants.N_UPGRADE_ITEM, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
                ISoldierUpgradeInst upgInst = new SoldierUpgrade(upgrade, EnumUpgradeType.VALUES[type], upgStack);
                upgInst.setNbtData(upgInput.read(NBTConstants.N_UPGRADE_NBT, CompoundTag.CODEC).orElseGet(CompoundTag::new));
                upgrade.onLoad(this, upgInst, upgInput.read(NBTConstants.N_CUSTOM_NBT, CompoundTag.CODEC).orElseGet(CompoundTag::new));
                this.addUpgradeInternal(upgInst);
            }
        }

        for( ValueInput effInput : input.childrenListOrEmpty(NBTConstants.E_SOLDIER_EFFECTS) ) {
            ISoldierEffect effect = effInput.read(NBTConstants.N_EFFECT_ID, UUIDUtil.STRING_CODEC).map(EffectRegistry.INSTANCE::getEffect).orElse(null);
            if( effect != null ) {
                ISoldierEffectInst effInst = new SoldierEffect(effect, effInput.getIntOr(NBTConstants.N_EFFECT_DURATION, 0));
                effInst.setNbtData(effInput.read(NBTConstants.N_EFFECT_NBT, CompoundTag.CODEC).orElseGet(CompoundTag::new));
                effect.onLoad(this, effInst, effInput.read(NBTConstants.N_CUSTOM_NBT, CompoundTag.CODEC).orElseGet(CompoundTag::new));
                this.addEffectInternal(effInst);
            }
        }

        this.dwBooleans.readFromNbt(input);
    }

    /** Sends all upgrades and effects of this soldier to the player who starts seeing it. */
    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);

        if( !this.upgradeSyncList.isEmpty() ) {
            PacketManager.sendToPlayer(PacketSyncUpgrades.create(this, true, this.upgradeSyncList), player);
        }
        if( !this.effectSyncList.isEmpty() ) {
            PacketManager.sendToPlayer(PacketSyncEffects.create(this, true, this.effectSyncList), player);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        Entity srcEntity = source.getEntity();
        MutableFloat dmgMutable = new MutableFloat(damage);
        this.callUpgradeFunc(EnumUpgFunctions.ON_DAMAGED, inst -> inst.getUpgrade().onDamaged(this, inst, srcEntity, source, dmgMutable));
        damage = dmgMutable.floatValue();

        if( !(srcEntity instanceof Player) && !IDisruptable.isDisruptDamage(source) ) {
            Entity mount = this.getVehicle();
            if( mount != null && MiscUtils.RNG.randomInt(4) == 0 ) {
                mount.hurtServer(level, source, damage);
                return false;
            }

            if( Boolean.TRUE.equals(this.i58O55) ) {
                damage /= 3.0F;
            }

            if( source.is(DamageTypes.FALL) ) {
                damage *= 4.0F;
            }
        } else {
            damage = Float.MAX_VALUE;
        }

        if( super.hurtServer(level, source, damage) ) {
            if( Objects.equals(srcEntity, this.getTarget()) ) {
                this.getNavigation().stop();
            }

            if( srcEntity instanceof LivingEntity livingSrc ) {
                SoldierTargetEnemyEvent evt = new SoldierTargetEnemyEvent(this, livingSrc, false);
                SoldierTargetEnemyEvent.EVENT.invoker().onTargetingEnemy(evt);
                if( evt.getResult() != TriState.FALSE ) {
                    this.setTarget(livingSrc);
                }
            }

            final float fnlDamage = damage;
            this.callUpgradeFunc(EnumUpgFunctions.ON_DAMAGED_SUCCESS, inst -> inst.getUpgrade().onDamagedSuccess(this, inst, srcEntity, source, fnlDamage));
            return true;
        }

        return false;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(target);
        this.followingEntity = null;
        this.followingBlock = null;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);

        if( this.level() instanceof ServerLevel serverLevel ) {
            NonNullList<ItemStack> drops = NonNullList.create();

            if( ItemStackUtils.isValid(this.doll) ) {
                if( damageSource.is(DamageTypeTags.IS_FIRE) ) {
                    drops.add(new ItemStack(ItemRegistry.DOLL_BRICK_SOLDIER));
                } else {
                    drops.add(this.doll);
                }
            }

            this.callUpgradeFunc(EnumUpgFunctions.ON_DEATH, inst -> inst.getUpgrade().onDeath(this, inst, damageSource, drops));

            SoldierDeathEvent.EVENT.invoker().onSoldierDeath(new SoldierDeathEvent(this, damageSource, drops));

            EntityHelper.dropItems(serverLevel, this, drops);
        } else {
            ClaySoldiersMod.proxy.spawnParticle(EnumParticle.ITEM_BREAK, this.level(), this.getX(), this.getEyeY(), this.getZ(), this.getTeamStack());
        }
    }

    private ItemStack getTeamStack() {
        return TeamRegistry.INSTANCE.getNewTeamStack(1, this.getSoldierTeam());
    }

    @Override
    public ItemStack getPickResult() {
        return this.getTeamStack();
    }

    @Override
    public void knockback(double power, double xd, double zd, DamageSource source, float damage, boolean comesFromEffect) {
        super.knockback(power * (1.0D - this.getAttributeValue(CsmMobAttributes.KB_RESISTANCE)), xd, zd, source, damage, comesFromEffect);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return CsmSounds.GRAVEL_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CsmSounds.GRAVEL_STEP;
    }

    @Override
    protected void tickDeath() {
        if( !this.level().isClientSide() && !this.isRemoved() ) {
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distSqr) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double bbEdgeLength = this.getBoundingBox().getSize() * 320.0D;
        return distance < bbEdgeLength * bbEdgeLength;
    }

    /** Soldiers can walk through shallow water as if it wasn't there. */
    @Override
    public boolean isInWater() {
        return super.isInWater() && this.isEyeInFluid(FluidTags.WATER);
    }

    @Override
    public boolean isInLiquid() {
        return this.isInWater() || this.isInLava();
    }

    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        return new Vec3(0.0D, -0.01D, 0.0D);
    }

    @Override
    public void disrupt() {
        if( this.level() instanceof ServerLevel serverLevel ) {
            this.hurtServer(serverLevel, IDisruptable.disruptDamage(serverLevel), Float.MAX_VALUE);
        }
    }

    @Override
    public DisruptState getDisruptableState() {
        return DisruptState.SOLDIERS;
    }

    @Override
    public boolean isEnemyValid(@Nullable LivingEntity entity) {
        if( entity != null && entity != this && entity.isAlive() && this.hasLineOfSight(entity) ) {
            SoldierTargetEnemyEvent evt = new SoldierTargetEnemyEvent(this, entity, true);
            SoldierTargetEnemyEvent.EVENT.invoker().onTargetingEnemy(evt);

            return evt.getResult() == TriState.TRUE
                   || (evt.getResult() != TriState.FALSE && entity instanceof EntityClaySoldier soldier && soldier.getSoldierTeam() != this.getSoldierTeam());
        }

        return false;
    }

    @Override
    public double getChasingPosX(float partTicks) {
        return this.prevChasingPosX + (this.chasingPosX - this.prevChasingPosX) * partTicks;
    }

    @Override
    public double getChasingPosY(float partTicks) {
        return this.prevChasingPosY + (this.chasingPosY - this.prevChasingPosY) * partTicks;
    }

    @Override
    public double getChasingPosZ(float partTicks) {
        return this.prevChasingPosZ + (this.chasingPosZ - this.prevChasingPosZ) * partTicks;
    }

    @Override
    public List<ISoldierUpgradeInst> getUpgradeInstanceList() {
        return new ArrayList<>(this.upgradeMap.values());
    }

    private void updateCape() {
        this.prevChasingPosX = this.chasingPosX;
        this.prevChasingPosY = this.chasingPosY;
        this.prevChasingPosZ = this.chasingPosZ;
        double dX = this.getX() - this.chasingPosX;
        double dY = this.getY() - this.chasingPosY;
        double dZ = this.getZ() - this.chasingPosZ;

        if( Math.abs(dX) > 10.0D ) {
            this.prevChasingPosX = this.chasingPosX = this.getX();
        }

        if( Math.abs(dY) > 10.0D ) {
            this.prevChasingPosY = this.chasingPosY = this.getY();
        }

        if( Math.abs(dZ) > 10.0D ) {
            this.prevChasingPosZ = this.chasingPosZ = this.getZ();
        }

        this.chasingPosX += dX * 0.25D;
        this.chasingPosY += dY * 0.25D;
        this.chasingPosZ += dZ * 0.25D;
    }

    public boolean i58055() {
        Component name = this.getCustomName();
        return name != null && name.getString().contains(new String(new byte[] {0x5B, 0x49, 0x35, 0x38, 0x4F, 0x35, 0x35, 0x5D}, StandardCharsets.US_ASCII));
    }
}
