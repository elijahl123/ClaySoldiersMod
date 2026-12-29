/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity;

import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class EntityHelper
{
    private EntityHelper() { }

    /** Drops the items at the entity without any motion, so they stay where the entity was. */
    public static void dropItems(ServerLevel level, Entity e, NonNullList<ItemStack> drops) {
        for( ItemStack drop : drops ) {
            if( ItemStackUtils.isValid(drop) ) {
                ItemEntity item = e.spawnAtLocation(level, drop, 0.5F);
                if( item != null ) {
                    item.setDeltaMovement(Vec3.ZERO);
                    item.needsSync = true;
                }
            }
        }
    }
}
