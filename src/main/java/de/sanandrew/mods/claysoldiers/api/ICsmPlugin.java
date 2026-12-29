/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ITeamRegistry;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.IEffectRegistry;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IUpgradeRegistry;

/**
 * Entry point for mods that extend Clay Soldiers. Declare the implementing class in the <tt>claysoldiers</tt> entrypoint of the fabric.mod.json.
 * Client-only additions (render layers, lexicon pages, ...) go into the <tt>claysoldiers_client</tt> entrypoint.
 */
public interface ICsmPlugin
{
    default void registerTeams(ITeamRegistry registry) { }

    default void registerUpgrades(IUpgradeRegistry registry) { }

    default void registerEffects(IEffectRegistry registry) { }

    default void registerCsmEvents() { }
}
