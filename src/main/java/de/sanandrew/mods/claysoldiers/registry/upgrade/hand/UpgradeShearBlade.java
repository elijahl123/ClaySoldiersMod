/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.upgrade.hand;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.attribute.AttributeHelper;
import de.sanandrew.mods.claysoldiers.api.attribute.AttributeModifierRnd;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@UpgradeFunctions({EnumUpgFunctions.ON_ATTACK_SUCCESS, EnumUpgFunctions.ON_TICK, EnumUpgFunctions.ON_DEATH})
public class UpgradeShearBlade
        implements ISoldierUpgrade
{
    private static final Item[] UPG_ITEMS = { ItemRegistry.SHEAR_BLADE };
    private static final byte MAX_USAGES = 25;

    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public String getShortName() {
        return "shearblade";
    }

    @Override
    public Item[] getItems() {
        return UPG_ITEMS;
    }

    @Override
    public EnumUpgradeType getType(IHandedUpgradeable checker) {
        return checker.hasMainHandUpgrade() ? EnumUpgradeType.OFF_HAND : EnumUpgradeType.MAIN_HAND;
    }

    @Override
    public boolean syncData() {
        return true;
    }

    @Override
    public void onAdded(ISoldier<?> soldier, ItemStack stack, ISoldierUpgradeInst upgradeInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            upgradeInst.getNbtData().putByte("uses", MAX_USAGES);
            AttributeHelper.tryApplyAttackDmgModifier(soldier.getEntity(), upgradeInst.getUpgradeType() == EnumUpgradeType.MAIN_HAND ? BLADE_DMG_1 : BLADE_DMG_2);
            soldier.getEntity().playSound(SoundEvents.ITEM_PICKUP, 0.2F, MiscUtils.randomPitch());
            stack.shrink(1);
        }
    }

    @Override
    public void onTick(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst) {
        LivingEntity attackTgt = soldier.getEntity().getTarget();
        if( !upgradeInst.getNbtData().getBooleanOr("firstHit", false) ) {
            if( attackTgt == null && soldier.hasUpgrade(Upgrades.MC_EGG, EnumUpgradeType.MISC) ) {
                upgradeInst.getNbtData().putBoolean("firstHit", true);
                AttributeHelper.tryApplyAttackDmgModifier(soldier.getEntity(), upgradeInst.getUpgradeType() == EnumUpgradeType.MAIN_HAND ? BLADE_FH_DMG_1 : BLADE_FH_DMG_2);
            }
        } else {
            if( attackTgt instanceof Mob && ((Mob) attackTgt).getTarget() == soldier ) {
                this.resetFirstHit(soldier, upgradeInst);
            }
        }
    }

    @Override
    public void onAttackSuccess(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity target) {
        CompoundTag nbt = upgradeInst.getNbtData();
        if( nbt.getBooleanOr("firstHit", false) ) {
            this.resetFirstHit(soldier, upgradeInst);
            ClaySoldiersMod.proxy.spawnParticle(EnumParticle.CRITICAL, target.level(), target.getX(), target.getY() + target.getEyeHeight(), target.getZ());
        }

        byte uses = (byte) (nbt.getByteOr("uses", (byte) 0) - 1);
        if( uses < 1 ) {
            AttributeHelper.tryRemoveAttackDmgModifier(soldier.getEntity(), upgradeInst.getUpgradeType() == EnumUpgradeType.MAIN_HAND ? BLADE_DMG_1 : BLADE_DMG_2);
            soldier.destroyUpgrade(upgradeInst.getUpgrade(), upgradeInst.getUpgradeType(), false);
            soldier.getEntity().playSound(SoundEvents.ITEM_BREAK, 0.8F, 0.8F + MiscUtils.RNG.randomFloat() * 0.4F);
        } else {
            nbt.putByte("uses", uses);
        }
    }

    @Override
    public void onDeath(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, DamageSource dmgSource, NonNullList<ItemStack> drops) {
        if( upgradeInst.getNbtData().getByteOr("uses", (byte) 0) >= MAX_USAGES ) {
            drops.add(upgradeInst.getSavedStack());
        }
    }

    private void resetFirstHit(ISoldier<?> soldier, ISoldierUpgradeInst upgInstance) {
        upgInstance.getNbtData().putBoolean("firstHit", false);
        AttributeHelper.tryRemoveAttackDmgModifier(soldier.getEntity(), upgInstance.getUpgradeType() == EnumUpgradeType.MAIN_HAND ? BLADE_FH_DMG_1 : BLADE_FH_DMG_2);
    }

    public static final AttributeModifierRnd BLADE_DMG_1 = new AttributeModifierRnd(CsmConstants.id("blade_upg1"), 1.0D, 1.0D, AttributeModifier.Operation.ADD_VALUE);
    public static final AttributeModifierRnd BLADE_DMG_2 = new AttributeModifierRnd(CsmConstants.id("blade_upg2"), 1.0D, 1.0D, AttributeModifier.Operation.ADD_VALUE);
    public static final AttributeModifier BLADE_FH_DMG_1 = new AttributeModifier(CsmConstants.id("blade_fh_upg1"), 2.0D, AttributeModifier.Operation.ADD_VALUE);
    public static final AttributeModifier BLADE_FH_DMG_2 = new AttributeModifier(CsmConstants.id("blade_fh_upg2"), 2.0D, AttributeModifier.Operation.ADD_VALUE);
}
