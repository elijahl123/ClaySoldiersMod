/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.upgrade.hand;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeThrowable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityClayProjectile;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityProjectileEmerald;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityProjectileFirecharge;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityProjectileGravel;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityProjectileSnow;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.mutable.MutableFloat;

@UpgradeFunctions({EnumUpgFunctions.ON_ATTACK, EnumUpgFunctions.ON_ATTACK_SUCCESS, EnumUpgFunctions.ON_DEATH})
public abstract class UpgradeThrowable
        implements ISoldierUpgradeThrowable
{
    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public EnumUpgradeType getType(IHandedUpgradeable checker) {
        return EnumUpgradeType.OFF_HAND;
    }

    @Override
    public boolean syncData() {
        return true;
    }

    @Override
    public void onAdded(ISoldier<?> soldier, ItemStack stack, ISoldierUpgradeInst upgradeInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            upgradeInst.getNbtData().putShort("uses", this.getMaxUses(stack));
            soldier.getEntity().playSound(SoundEvents.ITEM_PICKUP, 0.2F, MiscUtils.randomPitch());
            stack.shrink(1);
        }
    }

    @Override
    public void onAttack(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity target, DamageSource dmgSource, MutableFloat damage) {
        if( !soldier.getEntity().level().isClientSide() ) {
            short uses = (short) (upgradeInst.getNbtData().getShortOr("uses", (short) 0) - 1);

            if( uses < 1 ) {
                soldier.destroyUpgrade(upgradeInst.getUpgrade(), upgradeInst.getUpgradeType(), false);
                soldier.getEntity().playSound(SoundEvents.ITEM_BREAK, 0.8F, 0.8F + MiscUtils.RNG.randomFloat() * 0.4F);
            } else {
                upgradeInst.getNbtData().putShort("uses", uses);
            }
        }
    }

    @Override
    public void onDeath(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, DamageSource dmgSource, NonNullList<ItemStack> drops) {
        if( upgradeInst.getNbtData().getShortOr("uses", (short) 0) >= this.getMaxUses(upgradeInst.getSavedStack()) ) {
            drops.add(upgradeInst.getSavedStack());
        }
    }

    protected static Entity setHoming(Entity shooter, Entity in) {
        if( shooter instanceof ISoldier && ((ISoldier) shooter).hasUpgrade(Upgrades.EM_SUGARCANE, EnumUpgradeType.ENHANCEMENT) && in instanceof EntityClayProjectile ) {
            ((EntityClayProjectile) in).setHoming();
        }

        return in;
    }

    @Override
    public abstract Item[] getItems();

    protected abstract short getMaxUses(ItemStack savedStack);

    public static class Gravel
            extends UpgradeThrowable
    {
        private static final Item[] ITEMS = { Items.GRAVEL };

        @Override
        public String getShortName() {
            return "gravel";
        }

        @Override
        public Item[] getItems() {
            return ITEMS;
        }

        @Override
        protected short getMaxUses(ItemStack savedStack) {
            return 15;
        }

        @Override
        public Entity createProjectile(Level world, Entity shooter, Entity target) {
            return setHoming(shooter, new EntityProjectileGravel(world, shooter, target));
        }
    }

    public static class Snow
            extends UpgradeThrowable
    {
        private static final Item[] ITEMS = { Items.SNOW_BLOCK, Items.SNOW, Items.SNOWBALL };

        @Override
        public String getShortName() {
            return "snow";
        }

        @Override
        public Item[] getItems() {
            return ITEMS;
        }

        @Override
        protected short getMaxUses(ItemStack savedStack) {
            return (short) (ItemStackUtils.isItem(savedStack, Items.SNOWBALL) ? 5
                            : ItemStackUtils.isItem(savedStack, Items.SNOW) ? 10
                            : ItemStackUtils.isItem(savedStack, Items.SNOW_BLOCK) ? 20
                            : 0);
        }

        @Override
        public Entity createProjectile(Level world, Entity shooter, Entity target) {
            return setHoming(shooter, new EntityProjectileSnow(world, shooter, target));
        }
    }

    public static class Firecharge
            extends UpgradeThrowable
    {
        private static final Item[] ITEMS = { Items.FIRE_CHARGE };

        @Override
        public String getShortName() {
            return "firecharge";
        }

        @Override
        public Item[] getItems() {
            return ITEMS;
        }

        @Override
        protected short getMaxUses(ItemStack savedStack) {
            return 15;
        }

        @Override
        public Entity createProjectile(Level world, Entity shooter, Entity target) {
            return setHoming(shooter, new EntityProjectileFirecharge(world, shooter, target));
        }
    }

    public static class Emerald
            extends UpgradeThrowable
    {
        private static final Item[] ITEMS = { Items.EMERALD, Items.EMERALD_BLOCK };

        @Override
        public String getShortName() {
            return "emerald";
        }

        @Override
        public Item[] getItems() {
            return ITEMS;
        }

        @Override
        protected short getMaxUses(ItemStack savedStack) {
            return (short) (ItemStackUtils.isItem(savedStack, Items.EMERALD_BLOCK) ? 45 : 5);
        }

        @Override
        public Entity createProjectile(Level world, Entity shooter, Entity target) {
            return setHoming(shooter, new EntityProjectileEmerald(world, shooter, target));
        }
    }
}
