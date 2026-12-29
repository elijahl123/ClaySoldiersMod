/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.eventhandler;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public final class LivingEventHandler
{
    private LivingEventHandler() { }

    public static void initialize() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> allowDamage(source));
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> allowDeath(entity, source));
    }

    /** Soldiers holding a glistering melon heal others instead of attacking them. */
    private static boolean allowDamage(DamageSource source) {
        return !(source.getEntity() instanceof ISoldier<?> attacker) || !attacker.hasUpgrade(Upgrades.MH_SPECKLEDMELON, EnumUpgradeType.MAIN_HAND);
    }

    /** Soldiers killed by a zombified soldier become one themselves. */
    private static boolean allowDeath(LivingEntity entity, DamageSource source) {
        if( entity instanceof ISoldier<?> dying && source.getEntity() instanceof ISoldier<?> attacker ) {
            ISoldierUpgradeInst upgInst = attacker.getUpgradeInstance(Upgrades.MC_ENDERPEARL, EnumUpgradeType.MISC);
            if( upgInst != null && !dying.hasUpgrade(Upgrades.MC_ENDERPEARL, EnumUpgradeType.MISC) && !dying.hasUpgrade(Upgrades.MC_WHEATSEEDS, EnumUpgradeType.MISC) ) {
                upgInst.getUpgrade().onAttackSuccess(attacker, upgInst, dying.getEntity());
                return !entity.isAlive();
            }
        }

        return true;
    }
}
