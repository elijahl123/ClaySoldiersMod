/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.model.item;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ITeam;
import de.sanandrew.mods.claysoldiers.registry.CsmDataComponents;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Registers the custom types used in the item model definitions of this mod.
 */
public final class ItemModelRegistry
{
    private ItemModelRegistry() { }

    public static void initialize() {
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, CsmConstants.id("doll_color"), DollColorTint.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, CsmConstants.id("team_model"), TeamModelProperty.TYPE);
    }

    /**
     * Gets the team of a soldier doll. Dolls without a team cycle through all teams, which is used for the icon of the creative tab.
     */
    static ITeam getDisplayedTeam(ItemStack stack) {
        ITeam team = TeamRegistry.INSTANCE.getTeam(stack);
        if( !team.isValid() && stack.get(CsmDataComponents.TEAM) == null ) {
            List<ITeam> teams = TeamRegistry.INSTANCE.getTeams().stream().filter(ITeam::isVisible).toList();
            if( !teams.isEmpty() ) {
                return teams.get((int) (Util.getMillis() / 4_250L % teams.size()));
            }
        }

        return team;
    }
}
