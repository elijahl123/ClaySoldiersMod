/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.upgrade.misc;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import org.apache.commons.lang3.mutable.MutableFloat;

@UpgradeFunctions({EnumUpgFunctions.ON_DAMAGED, EnumUpgFunctions.ON_DEATH})
public class UpgradeFood
        implements ISoldierUpgrade
{
    private static final short MAX_USES = 4;

    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public String getShortName() {
        return "food";
    }

    @Override
    public Item[] getItems() {
        return BuiltInRegistries.ITEM.stream().filter(item -> this.isUpgradeItem(new ItemStack(item))).toArray(Item[]::new);
    }

    /** Any item that can be eaten is an upgrade, except for rotten flesh, which is a behavior upgrade. */
    @Override
    public boolean isUpgradeItem(ItemStack stack) {
        return stack.has(DataComponents.FOOD) && !stack.is(Items.ROTTEN_FLESH);
    }

    private static boolean isSoup(ItemStack stack) {
        ItemStackTemplate remainder = stack.has(DataComponents.USE_REMAINDER) ? stack.get(DataComponents.USE_REMAINDER).convertInto() : null;
        return remainder != null && remainder.is(Items.BOWL);
    }

    @Override
    public EnumUpgradeType getType(IHandedUpgradeable checker) {
        return EnumUpgradeType.MISC;
    }

    @Override
    public boolean syncData() {
        return true;
    }

    @Override
    public void onAdded(ISoldier<?> soldier, ItemStack stack, ISoldierUpgradeInst upgradeInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            FoodProperties food = stack.get(DataComponents.FOOD);

            upgradeInst.getNbtData().putShort("uses", MAX_USES);
            upgradeInst.getNbtData().putFloat("restorePts", food == null ? 0.0F : food.nutrition() * 0.5F);
            upgradeInst.getNbtData().putBoolean("hasBowl", isSoup(stack));

            soldier.getEntity().playSound(SoundEvents.ITEM_PICKUP, 0.2F, MiscUtils.randomPitch());
            stack.shrink(1);

        }
    }

    @Override
    public void onDamaged(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity attacker, DamageSource dmgSource, MutableFloat damage) {
        PathfinderMob entity = soldier.getEntity();
        if( entity.getHealth() < soldier.getEntity().getMaxHealth() * 0.25F && !entity.level().isClientSide() && !IDisruptable.isDisruptDamage(dmgSource) ) {
            short uses = (short) (upgradeInst.getNbtData().getShortOr("uses", (short) 0) - 1);
            soldier.getEntity().heal(upgradeInst.getNbtData().getFloatOr("restorePts", 0.0F));
            if( uses < 1 ) {
                soldier.destroyUpgrade(upgradeInst.getUpgrade(), upgradeInst.getUpgradeType(), true);
                if( upgradeInst.getNbtData().getBooleanOr("hasBowl", false) ) {
                    ItemStackUtils.dropItem(entity, new ItemStack(Items.BOWL), 0.0F);
                }
            } else {
                upgradeInst.getNbtData().putShort("uses", uses);
            }

            entity.playSound(SoundEvents.PLAYER_BURP, 0.8F, 0.8F + MiscUtils.RNG.randomFloat() * 0.4F);

            ItemStack stack = upgradeInst.getSavedStack();
            ClaySoldiersMod.proxy.spawnParticle(EnumParticle.ITEM_BREAK, entity.level(), entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ(),
                                                stack);
        }
    }

    @Override
    public void onDeath(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, DamageSource dmgSource, NonNullList<ItemStack> drops) {
        if( upgradeInst.getNbtData().getShortOr("uses", (short) 0) >= MAX_USES ) {
            drops.add(upgradeInst.getSavedStack());

        } else if( upgradeInst.getNbtData().getBooleanOr("hasBowl", false) ) {
            drops.add(new ItemStack(Items.BOWL));
        }
    }
}
