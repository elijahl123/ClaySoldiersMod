/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.team;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ITeam;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ITeamRegistry;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.CsmDataComponents;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;
import de.sanandrew.mods.claysoldiers.util.Resources;
import de.sanandrew.mods.claysoldiers.util.UuidUtils;

import com.google.common.collect.ImmutableList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TeamRegistry
        implements ITeamRegistry
{
    public static final TeamRegistry INSTANCE = new TeamRegistry();

    private final Map<UUID, ITeam> teamFromUUID;
    private final ArrayList<ITeam> teams;

    private TeamRegistry() {
        this.teamFromUUID = new HashMap<>();
        this.teams = new ArrayList<>();
    }

    @Override
    public ITeam registerTeam(UUID id, String name, Identifier itemModel, int itemColor, Identifier[] normalTextures, Identifier[] rareTextures, Identifier[] uniqueTextures) {
        if( id == null || name == null || itemModel == null || normalTextures == null || normalTextures.length < 1 ) {
            CsmConstants.LOG.warn("Team ID, name, item model and normal texture cannot be null nor empty for ID {} with name {}!", id, name);
            return null;
        }

        if( this.teamFromUUID.containsKey(id) ) {
            CsmConstants.LOG.warn("Team UUID {} with name {} is already registered!", id, name);
            return null;
        }

        if( this.teamFromUUID.values().stream().anyMatch(team -> team.getName().equals(name)) ) {
            CsmConstants.LOG.warn("Team name {} with ID {} is already registered!", name, id);
            return null;
        }

        ITeam newTeam = new TeamStandard(id, name, itemModel, itemColor, normalTextures, rareTextures, uniqueTextures);
        this.teamFromUUID.put(id, newTeam);
        this.teams.add(newTeam);

        return newTeam;
    }

    @Override
    public boolean registerTeam(ITeam team) {
        if( team == null ) {
            CsmConstants.LOG.warn("Team instance cannot be null!");
            return false;
        }

        UUID id = team.getId();
        String name = team.getName();

        if( id == null || name == null || team.getItemModel() == null || team.getNormalTextureIds() == null || team.getNormalTextureIds().length < 1 ) {
            CsmConstants.LOG.warn("Team ID, name, item model and normal texture cannot be null nor empty for ID {} with name {}!", id, name);
            return false;
        }

        if( this.teamFromUUID.containsKey(id) ) {
            CsmConstants.LOG.warn("Team UUID {} with name {} is already registered!", id, name);
            return false;
        }

        if( this.teamFromUUID.values().stream().anyMatch(iTeam -> iTeam.getName().equals(name)) ) {
            CsmConstants.LOG.warn("Team name {} with ID {} is already registered!", name, id);
            return false;
        }

        this.teamFromUUID.put(id, team);
        this.teams.add(team);

        return true;
    }

    @Override
    public ITeam getTeam(UUID id) {
        return MiscUtils.defIfNull(this.teamFromUUID.get(id), NULL_TEAM);
    }

    @Override
    public List<ITeam> getTeams() {
        return ImmutableList.copyOf(this.teams);
    }

    @Override
    @SuppressWarnings("ConstantConditions")
    public ITeam getTeam(ItemStack stack) {
        if( ItemStackUtils.isItem(stack, ItemRegistry.DOLL_SOLDIER) ) {
            UUID teamId = stack.get(CsmDataComponents.TEAM);
            if( teamId != null ) {
                return this.getTeam(teamId);
            }
        }

        return NULL_TEAM;
    }

    @Override
    public ItemStack setTeam(ItemStack stack, ITeam team) {
        if( team != null && ItemStackUtils.isItem(stack, ItemRegistry.DOLL_SOLDIER) ) {
            stack.set(CsmDataComponents.TEAM, team.getId());
        }

        return stack;
    }

    @Override
    public ItemStack getNewTeamStack(int count, ITeam team) {
        return setTeam(new ItemStack(ItemRegistry.DOLL_SOLDIER, count), team);
    }

    @Override
    public ItemStack getNewTeamStack(int count, UUID team) {
        return setTeam(new ItemStack(ItemRegistry.DOLL_SOLDIER, count), team);
    }

    public static final ITeam NULL_TEAM = new ITeam()
    {
        @Override public UUID getId() { return UuidUtils.EMPTY_UUID; }
        @Override public String getName() { return "null"; }
        @Override public Identifier getItemModel() { return Resources.ITEM_SOLDIER_CLAY.resource; }
        @Override public int getItemColor() { return 0x000000; }
        @Override public Identifier getNormalTexture(int id) { return Resources.ENTITY_SOLDIER_N_CLAY.resource; }
        @Override public int[] getNormalTextureIds() { return new int[] { 0 }; }
        @Override public Identifier getRareTexture(int id) { return Resources.ENTITY_SOLDIER_N_CLAY.resource; }
        @Override public int[] getRareTextureIds() { return new int[0]; }
        @Override public Identifier getUniqueTexture(int id) { return Resources.ENTITY_SOLDIER_N_CLAY.resource; }
        @Override public int[] getUniqueTextureIds() { return new int[0]; }
        @Override public boolean addNormalTexture(byte id, Identifier texture) { return false; }
        @Override public boolean addRareTexture(byte id, Identifier texture) { return false; }
        @Override public boolean addUniqueTexture(byte id, Identifier texture) { return false; }
        @Override public boolean isVisible() { return false; }
        @Override public boolean isValid() { return false; }
        @Override public ItemStack getTypeStack() { return ItemStack.EMPTY; }
    };
}
