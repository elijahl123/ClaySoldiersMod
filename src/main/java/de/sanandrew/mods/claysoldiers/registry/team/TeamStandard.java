/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.team;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ITeam;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class TeamStandard
        implements ITeam
{
    private final UUID id;
    private final String name;
    private final Identifier itmModel;
    private final int itmColor;
    private final Map<Integer, Identifier> nrmlTextures;
    private int[] nrmlTextureIds;
    private final Map<Integer, Identifier> rareTextures;
    private int[] rareTextureIds;
    private final Map<Integer, Identifier> uniqTextures;
    private int[] uniqTextureIds;

    public TeamStandard(UUID id, String name, Identifier itmModel, int itmColor, Identifier[] nrmlTextures, Identifier[] rareTextures, Identifier[] uniqTextures) {
        this.id = id;
        this.name = name;
        this.itmModel = itmModel;
        this.itmColor = itmColor;
        this.nrmlTextures = new Int2ObjectArrayMap<>();
        this.rareTextures = new Int2ObjectArrayMap<>();
        this.uniqTextures = new Int2ObjectArrayMap<>();

        {
            List<Identifier> lst = Arrays.asList(nrmlTextures);
            this.nrmlTextures.putAll(lst.stream().collect(Collectors.toMap(lst::indexOf, val -> val)));
            this.nrmlTextureIds = this.nrmlTextures.keySet().stream().mapToInt(val -> val).toArray();
        }

        if( rareTextures != null ) {
            List<Identifier> lst = Arrays.asList(rareTextures);
            this.rareTextures.putAll(lst.stream().collect(Collectors.toMap(lst::indexOf, val -> val)));
            this.rareTextureIds = this.rareTextures.keySet().stream().mapToInt(val -> val).toArray();
        } else {
            this.rareTextureIds = new int[0];
        }

        if( uniqTextures != null ) {
            List<Identifier> lst = Arrays.asList(uniqTextures);
            this.uniqTextures.putAll(lst.stream().collect(Collectors.toMap(lst::indexOf, val -> val)));
            this.uniqTextureIds = this.uniqTextures.keySet().stream().mapToInt(val -> val).toArray();
        } else {
            this.uniqTextureIds = new int[0];
        }
    }

    @Override
    public UUID getId() {
        return this.id;
    }

    @Override
    public boolean isVisible() {
        return true;
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Identifier getItemModel() {
        return this.itmModel;
    }

    @Override
    public int getItemColor() {
        return this.itmColor;
    }

    @Override
    public Identifier getNormalTexture(int id) {
        return this.nrmlTextures.get(id);
    }

    @Override
    public int[] getNormalTextureIds() {
        return this.nrmlTextureIds;
    }

    @Override
    public Identifier getRareTexture(int id) {
        return this.rareTextures.get(id);
    }

    @Override
    public int[] getRareTextureIds() {
        return this.rareTextureIds;
    }

    @Override
    public Identifier getUniqueTexture(int id) {
        return this.uniqTextures.get(id);
    }

    @Override
    public int[] getUniqueTextureIds() {
        return this.uniqTextureIds;
    }

    @Override
    public boolean addNormalTexture(byte id, Identifier texture) {
        if( !this.nrmlTextures.containsKey((int) id) ) {
            this.nrmlTextures.put((int) id, texture);
            this.nrmlTextureIds = this.nrmlTextures.keySet().stream().mapToInt(val -> val).toArray();

            return true;
        }

        CsmConstants.LOG.debug("Already registered normal texture with ID {} for team {}!", id, this.name);
        return false;
    }

    @Override
    public boolean addRareTexture(byte id, Identifier texture) {
        if( !this.rareTextures.containsKey((int) id) ) {
            this.rareTextures.put((int) id, texture);
            this.rareTextureIds = this.rareTextures.keySet().stream().mapToInt(val -> val).toArray();

            return true;
        }

        CsmConstants.LOG.debug("Already registered rare texture with ID {} for team {}!", id, this.name);
        return false;
    }

    @Override
    public boolean addUniqueTexture(byte id, Identifier texture) {
        if( !this.uniqTextures.containsKey((int) id) ) {
            this.uniqTextures.put((int) id, texture);
            this.uniqTextureIds = this.uniqTextures.keySet().stream().mapToInt(val -> val).toArray();

            return true;
        }

        CsmConstants.LOG.debug("Already registered unique texture with ID {} for team {}!", id, this.name);
        return false;
    }

    @Override
    public ItemStack getTypeStack() {
        return TeamRegistry.INSTANCE.getNewTeamStack(1, this);
    }
}
