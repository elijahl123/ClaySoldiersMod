/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.upgrade.misc;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.attribute.AttributeHelper;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@UpgradeFunctions({EnumUpgFunctions.ON_DEATH, EnumUpgFunctions.ON_ATTACK_SUCCESS, EnumUpgFunctions.ON_TICK})
public class UpgradeEnderPearl
        implements ISoldierUpgrade
{
    private static final Item[] UPG_ITEMS = { Items.ENDER_PEARL };

    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public String getShortName() {
        return "enderpearl";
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
    public boolean isApplicable(ISoldier<?> soldier, ItemStack stack) {
        return !soldier.hasUpgrade(Upgrades.MC_WHEATSEEDS, EnumUpgradeType.MISC);
    }

    @Override
    public boolean syncData() {
        return true;
    }

    @Override
    public void onAdded(ISoldier<?> soldier, ItemStack stack, ISoldierUpgradeInst upgradeInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            upgradeInst.getNbtData().putInt("tickAdded", soldier.getEntity().tickCount);
            AttributeHelper.tryApplyMaxHealthModifier(soldier.getEntity(), HEALTH_BOOST);
            soldier.getEntity().heal(5.0F);
            soldier.getEntity().playSound(SoundEvents.GHAST_AMBIENT, 0.2F, MiscUtils.randomPitch());
            stack.shrink(1);
        }
    }

    @Override
    public void onAttackSuccess(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, Entity target) {
        upgradeInst.getNbtData().putInt("tickAdded", soldier.getEntity().tickCount);

        if( target instanceof ISoldier ) {
            ISoldier tgtSoldier = (ISoldier) target;
            if( !tgtSoldier.getEntity().isAlive() && !tgtSoldier.hasUpgrade(Upgrades.MC_WHEATSEEDS, EnumUpgradeType.MISC) ) {
                soldier.getEntity().heal(Float.MAX_VALUE);
                tgtSoldier.getEntity().setHealth(Float.MAX_VALUE);
                tgtSoldier.addUpgrade(this, this.getType(tgtSoldier), ItemStack.EMPTY);
                soldier.getEntity().setTarget(null);
                tgtSoldier.getEntity().setTarget(null);
            }
        }
    }

    @Override
    public void onTick(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst) {
        PathfinderMob soldierL = soldier.getEntity();
        if( !soldierL.level().isClientSide() ) {
            if( soldierL.tickCount - upgradeInst.getNbtData().getIntOr("tickAdded", 0) > 12_000 ) {
                soldierL.kill((ServerLevel) soldierL.level());
            }

            if( soldierL.getTarget() instanceof ISoldier && ((ISoldier) soldierL.getTarget()).hasUpgrade(Upgrades.MC_ENDERPEARL, EnumUpgradeType.MISC) ) {
                soldierL.setTarget(null);
            }
        } else if( MiscUtils.RNG.randomInt(10) == 0 ) {
            double speedX = (MiscUtils.RNG.randomDouble() - 0.5D) * 0.5D;
            double speedY = (MiscUtils.RNG.randomDouble() - 0.5D) * 0.5D;
            double speedZ = (MiscUtils.RNG.randomDouble() - 0.5D) * 0.5D;

            soldierL.level().addParticle(ParticleTypes.PORTAL, soldierL.getX(), soldierL.getY() + soldierL.getEyeHeight(), soldierL.getZ(), speedX, speedY, speedZ);
        }
    }

    @Override
    public void onDeath(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, DamageSource dmgSource, NonNullList<ItemStack> drops) {
        if( ItemStackUtils.isValid(upgradeInst.getSavedStack()) ) {
            drops.add(upgradeInst.getSavedStack());
        }
    }

    private static final AttributeModifier HEALTH_BOOST = new AttributeModifier(CsmConstants.id("enderpearl_health"), 5.0D, AttributeModifier.Operation.ADD_VALUE);
}
