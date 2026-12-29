/* ******************************************************************************************************************
 * Authors:   SanAndreasP
 * Copyright: SanAndreasP
 * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
 *                http://creativecommons.org/licenses/by-nc-sa/4.0/
 *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.ai;

import de.sanandrew.mods.claysoldiers.api.doll.IDollType;
import de.sanandrew.mods.claysoldiers.api.doll.ItemDoll;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.registry.upgrade.misc.UpgradeClay;
import de.sanandrew.mods.claysoldiers.registry.upgrade.misc.UpgradeGhastTear;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class ResurrectionHelper
{
    public static boolean canBeResurrected(ISoldier<?> solder, ItemStack stack) {
        if( ItemStackUtils.isItem(stack, ItemRegistry.DOLL_BRICK_SOLDIER) ) {
            return solder.hasUpgrade(Upgrades.MC_GHASTTEAR, EnumUpgradeType.MISC);
        } else if( stack.getItem() instanceof ItemDoll<?, ?> doll && doll.canBeResurrected(stack, solder) ) {
            return solder.hasUpgrade(Upgrades.MC_CLAY, EnumUpgradeType.MISC);
        }
        
        return false;
    }
    
    public static void resurrectDoll(ISoldier<?> solder, ItemStack stack, double posX, double posY, double posZ) {
        if( stack.getItem() instanceof ItemDoll<?, ?> doll ) {
            spawnDoll(doll, solder.getEntity().level(), posX, posY + 0.25D, posZ, stack);
            UpgradeClay.decrUses(solder, solder.getUpgradeInstance(Upgrades.MC_CLAY, EnumUpgradeType.MISC));
            stack.shrink(1);
        } else if( ItemStackUtils.isItem(stack, ItemRegistry.DOLL_BRICK_SOLDIER) ) {
            ItemStack teamStack = TeamRegistry.INSTANCE.getNewTeamStack(1, solder.getSoldierTeam());
            teamStack.applyComponents(stack.getComponentsPatch());

            ItemRegistry.DOLL_SOLDIER.spawnEntities(solder.getEntity().level(), solder.getSoldierTeam(), 1, posX, posY + 0.25D, posZ, teamStack);
            UpgradeGhastTear.decrUses(solder, solder.getUpgradeInstance(Upgrades.MC_GHASTTEAR, EnumUpgradeType.MISC));
            stack.shrink(1);
        }
    }

    private static <T extends IDollType> void spawnDoll(ItemDoll<?, T> doll, Level level, double x, double y, double z, ItemStack stack) {
        doll.spawnEntities(level, doll.getType(stack), 1, x, y, z, stack);
    }
}
