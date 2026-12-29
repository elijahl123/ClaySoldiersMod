/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.mount;

import de.sanandrew.mods.claysoldiers.api.NBTConstants;
import de.sanandrew.mods.claysoldiers.api.doll.IDollType;
import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.api.entity.mount.IMount;
import de.sanandrew.mods.claysoldiers.entity.EntityHelper;
import de.sanandrew.mods.claysoldiers.entity.ai.PathHelper;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.NonNullList;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

public abstract class EntityClayMount<E extends LivingEntity, T extends Enum<T> & IDollType & StringRepresentable>
        extends PathfinderMob
        implements IMount<E>
{
    private static final EntityDataAccessor<Integer> TYPE_PARAM = SynchedEntityData.defineId(EntityClayMount.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TEXTURE_ID_PARAM = SynchedEntityData.defineId(EntityClayMount.class, EntityDataSerializers.INT);

    private final PathHelper pathHelper;

    private ItemStack doll = ItemStack.EMPTY;

    protected EntityClayMount(EntityType<? extends EntityClayMount<E, T>> entityType, Level level) {
        super(entityType, level);

        this.pathHelper = new PathHelper(this, this.goalSelector);
    }

    protected EntityClayMount(EntityType<? extends EntityClayMount<E, T>> entityType, Level level, T type, ItemStack doll) {
        this(entityType, level);

        this.doll = doll;
        this.setMountType(type);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D)
                                    .add(Attributes.MAX_HEALTH, 20.0D)
                                    .add(Attributes.FOLLOW_RANGE, 16.0D)
                                    .add(Attributes.STEP_HEIGHT, 0.1D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);

        builder.define(TYPE_PARAM, this.getUnknownType().ordinal());
        builder.define(TEXTURE_ID_PARAM, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.5D));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public void setSpeed(float speed) {
        if( this.getControllingPassenger() instanceof Mob controller && controller.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) ) {
            // the rider steers, so its movement speed is the one that counts
            speed *= (float) (controller.getAttributeValue(Attributes.MOVEMENT_SPEED) / Math.max(this.getAttributeValue(Attributes.MOVEMENT_SPEED), 0.001D));
        }

        super.setSpeed(speed * this.getMovementMultiplier());
    }

    @Override
    protected float getFlyingSpeed() {
        return 0.2F;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putString(NBTConstants.E_MOUNT_TYPE, this.getMountType().getSerializedName());
        output.putInt(NBTConstants.E_TEXTURE_ID, this.getTextureId());
        output.store(NBTConstants.E_DOLL_ITEM, ItemStack.OPTIONAL_CODEC, this.doll);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        // the type needs to be known beforehand, since it changes the maximum health
        String typeName = input.getStringOr(NBTConstants.E_MOUNT_TYPE, "");
        this.setMountType(Arrays.stream(this.getMountTypes()).filter(type -> type.getSerializedName().equals(typeName)).findFirst().orElse(this.getUnknownType()));

        super.readAdditionalSaveData(input);

        this.entityData.set(TEXTURE_ID_PARAM, input.getIntOr(NBTConstants.E_TEXTURE_ID, 0));
        this.doll = input.read(NBTConstants.E_DOLL_ITEM, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean removeWhenFarAway(double distSqr) {
        return false;
    }

    @Override
    protected void tickDeath() {
        this.deathTime = 20;
        if( !this.level().isClientSide() && !this.isRemoved() ) {
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void tick() {
        if( !this.level().isClientSide() ) {
            this.pathHelper.update();
        }

        super.tick();
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);

        if( this.level() instanceof ServerLevel serverLevel ) {
            NonNullList<ItemStack> drops = NonNullList.create();
            if( ItemStackUtils.isValid(this.doll) ) {
                drops.add(this.doll);
            }

            EntityHelper.dropItems(serverLevel, this, drops);
        } else {
            ClaySoldiersMod.proxy.spawnParticle(EnumParticle.ITEM_BREAK, this.level(), this.getX(), this.getEyeY(), this.getZ(), this.getTypeStack());
        }
    }

    /** Brings back the mount on the brink of death as its special variant. */
    protected void resurrectAsSpecial() {
        this.dead = false;
        this.deathTime = 0;
        this.setSpecial();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if( source.getEntity() instanceof Player ) {
            amount = Float.MAX_VALUE;
        }

        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean fireImmune() {
        return this.isFireproof() || super.fireImmune();
    }

    @Override
    public boolean dismountsUnderwater() {
        return true;
    }

    @Override
    public ItemStack getPickResult() {
        return this.getTypeStack();
    }

    @Override
    public IMount<E> setSpawnedFromNexus() {
        return this;
    }

    @Override
    public void setSpecial() { }

    @Override
    public boolean isSpecial() {
        return false;
    }

    @Override
    public int getMaxPassengers() {
        return 1;
    }

    @Override
    public void disrupt() {
        if( this.level() instanceof ServerLevel serverLevel ) {
            this.hurtServer(serverLevel, IDisruptable.disruptDamage(serverLevel), Float.MAX_VALUE);
        }
    }

    @Override
    public DisruptState getDisruptableState() {
        return DisruptState.MOUNTS;
    }

    public T getMountType() {
        T[] types = this.getMountTypes();
        int id = this.entityData.get(TYPE_PARAM);
        return id >= 0 && id < types.length ? types[id] : this.getUnknownType();
    }

    protected void setMountType(T type) {
        Identifier[] textures = this.getTextures(type);

        this.entityData.set(TYPE_PARAM, type.ordinal());
        this.entityData.set(TEXTURE_ID_PARAM, textures.length > 0 ? MiscUtils.RNG.randomInt(textures.length) : 0);

        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if( maxHealth != null ) {
            maxHealth.setBaseValue(this.getTypeMaxHealth(type));
        }
        this.setHealth(this.getMaxHealth());
    }

    public int getTextureId() {
        return this.entityData.get(TEXTURE_ID_PARAM);
    }

    /** @return the texture of this mount or <tt>null</tt>, if there is none. */
    @Nullable
    public Identifier getTexture() {
        Identifier[] textures = this.getTextures(this.getMountType());
        int id = this.getTextureId();
        return id >= 0 && id < textures.length ? textures[id] : null;
    }

    public ItemStack getTypeStack() {
        return this.getMountType().getTypeStack();
    }

    protected abstract T[] getMountTypes();

    protected abstract T getUnknownType();

    protected abstract Identifier[] getTextures(T type);

    protected abstract float getTypeMaxHealth(T type);

    protected abstract float getMovementMultiplier();

    protected abstract boolean isFireproof();
}
