/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.upgrade.misc;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.registry.effect.EffectRedstone;
import de.sanandrew.mods.claysoldiers.registry.effect.Effects;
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

@UpgradeFunctions({EnumUpgFunctions.ON_DEATH, EnumUpgFunctions.ON_ATTACK_SUCCESS})
public class UpgradeRedstone
        implements ISoldierUpgrade
{
    private static final Item[] UPG_ITEMS = { Items.REDSTONE, Items.REDSTONE_BLOCK };
    private static final short MAX_USES = 4;

    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public String getShortName() {
        return "redstone";
    }

    @Override
    public Item[] getItems() {
        return UPG_ITEMS;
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
            upgradeInst.getNbtData().putShort("uses", MAX_USES);
            upgradeInst.getNbtData().putBoolean("isItem", ItemStackUtils.isItem(stack, Items.REDSTONE));
            soldier.getEntity().playSound(SoundEvents.ITEM_PICKUP, 0.2F, MiscUtils.randomPitch());

            if( ItemStackUtils.isItem(stack, Items.REDSTONE) ) {
                stack.shrink(1);
            }
        }
    }

    @Override
    public void onAttackSuccess(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity target) {
        if( !soldier.getEntity().level().isClientSide() && target instanceof ISoldier ) {
            ISoldier targetS = (ISoldier) target;
            if( !targetS.hasEffect(Effects.BLINDING_REDSTONE) ) {
                if( MiscUtils.RNG.randomBool() || !targetS.hasUpgrade(Upgrades.EM_IRONBLOCK, EnumUpgradeType.ENHANCEMENT) ) {
                    targetS.addEffect(EffectRedstone.INSTANCE, 60);
                    targetS.getEntity().setTarget(null);
                }
                soldier.getEntity().playSound(SoundEvents.FIRE_EXTINGUISH, 0.2F, MiscUtils.randomPitch());

                short uses = (short) (upgradeInst.getNbtData().getShortOr("uses", (short) 0) - 1);
                if( uses < 1 ) {
                    soldier.destroyUpgrade(upgradeInst.getUpgrade(), upgradeInst.getUpgradeType(), false);
                } else {
                    upgradeInst.getNbtData().putShort("uses", uses);
                }
            }
        }
    }

    @Override
    public void onDeath(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, DamageSource dmgSource, NonNullList<ItemStack> drops) {
        if( upgradeInst.getNbtData().getBooleanOr("isItem", false) && upgradeInst.getNbtData().getShortOr("uses", (short) 0) >= MAX_USES ) {
            drops.add(upgradeInst.getSavedStack());
        }
    }
}
