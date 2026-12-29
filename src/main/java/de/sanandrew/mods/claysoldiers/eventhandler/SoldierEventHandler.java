/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.eventhandler;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.event.SoldierDeathEvent;
import de.sanandrew.mods.claysoldiers.api.event.SoldierInventoryEvent;
import de.sanandrew.mods.claysoldiers.api.event.SoldierTargetEnemyEvent;
import de.sanandrew.mods.claysoldiers.entity.ai.ResurrectionHelper;
import de.sanandrew.mods.claysoldiers.registry.effect.Effects;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;

import net.minecraft.util.TriState;
import net.minecraft.world.entity.monster.Enemy;

public final class SoldierEventHandler
{
    private SoldierEventHandler() { }

    public static void initialize() {
        SoldierDeathEvent.EVENT.register(SoldierEventHandler::onDeath);
        SoldierInventoryEvent.ItemValid.EVENT.register(SoldierEventHandler::onItemValidity);
        SoldierInventoryEvent.Grab.EVENT.register(SoldierEventHandler::onItemGrab);
        SoldierTargetEnemyEvent.EVENT.register(SoldierEventHandler::onTargetingEnemy);
    }

    private static void onDeath(SoldierDeathEvent event) {
        if( event.dmgSource.getEntity() instanceof ISoldier<?> attacker && attacker.hasUpgrade(Upgrades.MC_ENDERPEARL, EnumUpgradeType.MISC)
            && !event.soldier.hasUpgrade(Upgrades.MC_WHEATSEEDS, EnumUpgradeType.MISC) )
        {
            event.drops.clear();
        }
    }

    private static void onItemValidity(SoldierInventoryEvent.ItemValid event) {
        if( event.soldier.hasUpgrade(Upgrades.CR_BRICK, EnumUpgradeType.CORE) || event.soldier.hasEffect(Effects.STICKING_SLIMEBALL) ) {
            event.setResult(TriState.FALSE);
            event.setCanceled(true);
        } else if( event.soldier.canPickupUpgrade(UpgradeRegistry.INSTANCE.getUpgrade(event.stack), event.stack) ) {
            event.setResult(TriState.TRUE);
        } else if( ResurrectionHelper.canBeResurrected(event.soldier, event.stack) ) {
            event.setResult(TriState.TRUE);
        }
    }

    private static void onItemGrab(SoldierInventoryEvent.Grab event) {
        ISoldierUpgrade upgrade = UpgradeRegistry.INSTANCE.getUpgrade(event.stack);
        if( event.soldier.canPickupUpgrade(upgrade, event.stack) ) {
            event.soldier.addUpgrade(upgrade, event.stack);
        } else if( ResurrectionHelper.canBeResurrected(event.soldier, event.stack) ) {
            ResurrectionHelper.resurrectDoll(event.soldier, event.stack, event.tilePos.getX() + 0.5D, event.tilePos.getY() + 1.0D, event.tilePos.getZ() + 0.5D);
        }
    }

    private static void onTargetingEnemy(SoldierTargetEnemyEvent event) {
        ISoldier<?> attacker = event.attacker;

        if( attacker.hasEffect(Effects.BLINDING_REDSTONE) || attacker.hasUpgrade(Upgrades.BH_WHEAT, EnumUpgradeType.BEHAVIOR) ) {
            event.setResult(TriState.FALSE);
            return;
        }

        boolean rotten = attacker.hasUpgrade(Upgrades.BH_ROTTENFLESH, EnumUpgradeType.BEHAVIOR);
        if( rotten && (event.target instanceof Enemy || attacker.hasUpgrade(Upgrades.MC_ENDERPEARL, EnumUpgradeType.MISC)) ) {
            event.setResult(TriState.TRUE);
        }

        if( event.target instanceof ISoldier<?> target ) {
            if( attacker.hasUpgrade(Upgrades.MH_SPECKLEDMELON, EnumUpgradeType.MAIN_HAND) ) {
                boolean isTeam = attacker.getSoldierTeam() == target.getSoldierTeam() || attacker.hasUpgrade(Upgrades.BH_SPONGE, EnumUpgradeType.BEHAVIOR);
                event.setResult(isTeam && event.target.getHealth() < event.target.getMaxHealth() * 0.25F ? TriState.TRUE : TriState.FALSE);
            } else {
                if( !attacker.hasUpgrade(Upgrades.MC_GLASS, EnumUpgradeType.MISC) && target.hasUpgrade(Upgrades.MC_EGG, EnumUpgradeType.MISC) ) {
                    event.setResult(TriState.FALSE);
                }

                if( event.autoTargeted && (attacker.hasUpgrade(Upgrades.BH_FERMSPIDEREYE, EnumUpgradeType.BEHAVIOR)
                                           || target.hasUpgrade(Upgrades.BH_SPONGE, EnumUpgradeType.BEHAVIOR)
                                           || attacker.hasUpgrade(Upgrades.BH_SPONGE, EnumUpgradeType.BEHAVIOR)) )
                {
                    event.setResult(TriState.FALSE);
                }

                if( attacker.hasUpgrade(Upgrades.MC_ENDERPEARL, EnumUpgradeType.MISC) ) {
                    event.setResult(target.hasUpgrade(Upgrades.MC_ENDERPEARL, EnumUpgradeType.MISC) ? TriState.FALSE : TriState.TRUE);
                }

                if( attacker.hasUpgrade(Upgrades.BH_NETHERWART, EnumUpgradeType.BEHAVIOR) ) {
                    event.setResult(TriState.TRUE);
                }
            }
        }
    }
}
