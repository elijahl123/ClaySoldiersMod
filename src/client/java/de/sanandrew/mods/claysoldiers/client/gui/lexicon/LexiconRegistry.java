/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.gui.lexicon;

import de.sanandrew.mods.claysoldiers.api.client.lexicon.ILexiconRegistry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconGroup;

import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class LexiconRegistry
        implements ILexiconRegistry
{
    public static final LexiconRegistry INSTANCE = new LexiconRegistry();

    private final Map<String, LexiconGroup> groups = new LinkedHashMap<>();

    private LexiconRegistry() { }

    @Override
    public LexiconGroup registerGroup(LexiconGroup group) {
        if( this.groups.putIfAbsent(group.id, group) != null ) {
            throw new IllegalArgumentException(String.format("Lexicon group %s is already registered!", group.id));
        }

        return group;
    }

    @Override
    @Nullable
    public LexiconGroup getGroup(String id) {
        return this.groups.get(id);
    }

    @Override
    public Collection<LexiconGroup> getGroups() {
        return Collections.unmodifiableCollection(this.groups.values());
    }
}
