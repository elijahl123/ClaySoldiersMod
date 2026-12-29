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
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.apache.commons.lang3.mutable.MutableFloat;

@UpgradeFunctions({EnumUpgFunctions.ON_ATTACK, EnumUpgFunctions.ON_DAMAGED_SUCCESS, EnumUpgFunctions.ON_DEATH})
public class UpgradeSpeckledMelon
        implements ISoldierUpgrade
{
    private static final Item[] UPG_ITEMS = { Items.GLISTERING_MELON_SLICE };
    private static final short MAX_USES = 20;

    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public String getShortName() {
        return "speckledmelon";
    }

    @Override
    public Item[] getItems() {
        return UPG_ITEMS;
    }

    @Override
    public EnumUpgradeType getType(IHandedUpgradeable checker) {
        return EnumUpgradeType.MAIN_HAND;
    }

    @Override
    public boolean syncData() {
        return true;
    }

    @Override
    public void onAdded(ISoldier<?> soldier, ItemStack stack, ISoldierUpgradeInst upgradeInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            upgradeInst.getNbtData().putShort("uses", MAX_USES);
            soldier.getEntity().playSound(SoundEvents.ITEM_PICKUP, 0.2F, MiscUtils.randomPitch());
            stack.shrink(1);
        }
    }

    @Override
    public void onAttack(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity target, DamageSource dmgSource, MutableFloat damage) {
        if( target instanceof LivingEntity && !soldier.getEntity().level().isClientSide() ) {
            LivingEntity quinn = (LivingEntity) target;
            if( quinn.getHealth() < quinn.getMaxHealth() * 0.25F ) {
                short uses = (short) (upgradeInst.getNbtData().getShortOr("uses", (short) 0) - 1);
                if( uses < 1 ) {
                    soldier.destroyUpgrade(upgradeInst.getUpgrade(), upgradeInst.getUpgradeType(), false);
                    soldier.getEntity().playSound(SoundEvents.ITEM_BREAK, 0.8F, 0.8F + MiscUtils.RNG.randomFloat() * 0.4F);
                } else {
                    upgradeInst.getNbtData().putShort("uses", uses);
                }

                quinn.heal(15.0F);
                ClaySoldiersMod.proxy.spawnParticle(EnumParticle.HEARTS, target.level(), target.getX(), target.getY(), target.getZ());
            }
        }

        soldier.getEntity().setTarget(null);
    }

    @Override
    public void onDamagedSuccess(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity attacker, DamageSource dmgSource, float damage) {
        if( soldier.hasUpgrade(Upgrades.MH_SPECKLEDMELON, EnumUpgradeType.MAIN_HAND) && soldier.getEntity().getTarget() instanceof ISoldier ) {
            ISoldier tgt = (ISoldier) soldier.getEntity().getTarget();
            if( tgt.getSoldierTeam() != soldier.getSoldierTeam() ){
                soldier.getEntity().setTarget(null);
            }
        }
    }

    @Override
    public void onDeath(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, DamageSource dmgSource, NonNullList<ItemStack> drops) {
        if( upgradeInst.getNbtData().getShortOr("uses", (short) 0) >= MAX_USES ) {
            drops.add(upgradeInst.getSavedStack());
        }
    }
}
