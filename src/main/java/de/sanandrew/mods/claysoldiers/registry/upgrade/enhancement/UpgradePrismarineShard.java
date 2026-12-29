/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.upgrade.enhancement;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.attribute.AttributeHelper;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;
import de.sanandrew.mods.claysoldiers.util.UuidUtils;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@UpgradeFunctions({EnumUpgFunctions.ON_OTHR_DESTROYED, EnumUpgFunctions.ON_UPGRADE_ADDED})
public class UpgradePrismarineShard
        implements ISoldierUpgrade
{
    private static final Item[] UPG_ITEMS = { Items.PRISMARINE_SHARD };

    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public String getShortName() {
        return "prismshard";
    }

    @Override
    public EnumUpgradeType getType(IHandedUpgradeable checker) {
        return EnumUpgradeType.ENHANCEMENT;
    }

    @Override
    public Item[] getItems() {
        return UPG_ITEMS;
    }

    @Override
    public boolean isApplicable(ISoldier<?> soldier, ItemStack stack) {
        return soldier.hasUpgrade(Upgrades.MOH_SHEARBLADE, EnumUpgradeType.MAIN_HAND) || soldier.hasUpgrade(Upgrades.MOH_SHEARBLADE, EnumUpgradeType.OFF_HAND);
    }

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public boolean syncData() {
        return true;
    }

    @Override
    public void onAdded(ISoldier<?> soldier, ItemStack stack, ISoldierUpgradeInst upgradeInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            if( soldier.hasUpgrade(Upgrades.MOH_SHEARBLADE, EnumUpgradeType.MAIN_HAND) ) {
                AttributeHelper.tryApplyAttackDmgModifier(soldier.getEntity(), SHEAR_DMG_M);
            }
            if( soldier.hasUpgrade(Upgrades.MOH_SHEARBLADE, EnumUpgradeType.OFF_HAND) ) {
                AttributeHelper.tryApplyAttackDmgModifier(soldier.getEntity(), SHEAR_DMG_O);
            }
            soldier.getEntity().playSound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 0.2F, MiscUtils.randomPitch());
        }
    }

    @Override
    public void onUpgradeAdded(ISoldier soldier, ISoldierUpgradeInst upgradeInst, ISoldierUpgradeInst addedUpgInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            if( UuidUtils.areUuidsEqual(UpgradeRegistry.INSTANCE.getId(addedUpgInst.getUpgrade()), Upgrades.MOH_SHEARBLADE) ) {
                if( addedUpgInst.getUpgradeType() == EnumUpgradeType.MAIN_HAND ) {
                    AttributeHelper.tryApplyAttackDmgModifier(soldier.getEntity(), SHEAR_DMG_M);
                }
                if( addedUpgInst.getUpgradeType() == EnumUpgradeType.OFF_HAND ) {
                    AttributeHelper.tryApplyAttackDmgModifier(soldier.getEntity(), SHEAR_DMG_O);
                }
            }
        }
    }

    @Override
    public void onUpgradeDestroyed(ISoldier soldier, ISoldierUpgradeInst upgradeInst, ISoldierUpgradeInst destroyedUpgInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            if( UuidUtils.areUuidsEqual(UpgradeRegistry.INSTANCE.getId(destroyedUpgInst.getUpgrade()), Upgrades.MOH_SHEARBLADE) ) {
                if( destroyedUpgInst.getUpgradeType() == EnumUpgradeType.MAIN_HAND ) {
                    AttributeHelper.tryRemoveAttackDmgModifier(soldier.getEntity(), SHEAR_DMG_M);
                }
                if( destroyedUpgInst.getUpgradeType() == EnumUpgradeType.OFF_HAND ) {
                    AttributeHelper.tryRemoveAttackDmgModifier(soldier.getEntity(), SHEAR_DMG_O);
                }
                if( !soldier.hasUpgrade(Upgrades.MOH_SHEARBLADE, EnumUpgradeType.MAIN_HAND) && !soldier.hasUpgrade(Upgrades.MOH_SHEARBLADE, EnumUpgradeType.OFF_HAND) ) {
                    soldier.destroyUpgrade(upgradeInst.getUpgrade(), upgradeInst.getUpgradeType(), true);
                }
            }
        }
    }

    public static final AttributeModifier SHEAR_DMG_M = new AttributeModifier(CsmConstants.id("shear_prism_upg_m"), 1.0D, AttributeModifier.Operation.ADD_VALUE);
    public static final AttributeModifier SHEAR_DMG_O = new AttributeModifier(CsmConstants.id("shear_prism_upg_o"), 1.0D, AttributeModifier.Operation.ADD_VALUE);
}
