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
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

@UpgradeFunctions({EnumUpgFunctions.ON_DAMAGED_SUCCESS, EnumUpgFunctions.ON_DEATH})
public class UpgradeQuartz
        implements ISoldierUpgrade
{
    private static final Item[] UPG_ITEMS = { Items.QUARTZ };
    private static final short MAX_USES = 4;

    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public String getShortName() {
        return "quartz";
    }

    @Override
    public Item[] getItems() {
        return UPG_ITEMS;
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
            upgradeInst.getNbtData().putShort("uses", MAX_USES);
            upgradeInst.getNbtData().putLong("cooldownTime", System.currentTimeMillis());
            upgradeInst.getNbtData().putInt("hitsTaken", 0);
            soldier.getEntity().playSound(SoundEvents.ITEM_PICKUP, 0.2F, MiscUtils.randomPitch());
            stack.shrink(1);
        }
    }

    @Override
    public void onDamagedSuccess(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity attacker, DamageSource dmgSource, float damage) {
        int hitsTaken = upgradeInst.getNbtData().getIntOr("hitsTaken", 0) + 1;
        long lastCooldown = upgradeInst.getNbtData().getLongOr("cooldownTime", 0L);

        upgradeInst.getNbtData().putLong("cooldownTime", System.currentTimeMillis());
        if( System.currentTimeMillis() - lastCooldown < 2_000 ) {
            if( hitsTaken >= 5 ) {
                PathfinderMob john = soldier.getEntity();
                hitsTaken = 0;
                short uses = (short) (upgradeInst.getNbtData().getShortOr("uses", (short) 0) - 1);
                if( uses < 1 ) {
                    soldier.destroyUpgrade(upgradeInst.getUpgrade(), upgradeInst.getUpgradeType(), false);
                    john.playSound(SoundEvents.ITEM_BREAK, 0.8F, 0.8F + MiscUtils.RNG.randomFloat() * 0.4F);
                } else {
                    upgradeInst.getNbtData().putShort("uses", uses);
                }

                AABB surroundingBB = john.getBoundingBox().inflate(1.0D);
                soldier.getEntity().level().getEntitiesOfClass(PathfinderMob.class, surroundingBB, entity -> entity instanceof ISoldier && entity != john)
                                         .forEach(entity -> entity.knockback(0.5D, john.getX() - entity.getX(), john.getZ() - entity.getZ(), john.damageSources().mobAttack(john), 0.0F));

                ClaySoldiersMod.proxy.spawnParticle(EnumParticle.SHOCKWAVE, john.level(), john.getX(), john.getY(), john.getZ());
            }

            upgradeInst.getNbtData().putInt("hitsTaken", hitsTaken);
        }
    }

    @Override
    public void onDeath(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, DamageSource dmgSource, NonNullList<ItemStack> drops) {
        if( upgradeInst.getNbtData().getShortOr("uses", (short) 0) >= MAX_USES ) {
            drops.add(upgradeInst.getSavedStack());
        }
    }
}
