/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public interface ISoldierUpgradeThrowable
        extends ISoldierUpgrade
{
    Entity createProjectile(Level world, Entity shooter, Entity target);
}
