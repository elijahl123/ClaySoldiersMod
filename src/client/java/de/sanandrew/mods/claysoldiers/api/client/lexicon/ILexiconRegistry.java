/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client.lexicon;

import org.jspecify.annotations.Nullable;

import java.util.Collection;

/**
 * The registry for the content of the Clay Lexicon.
 */
public interface ILexiconRegistry
{
    /**
     * Registers a new group. The groups are shown on the first page of the lexicon in the order they're registered.
     *
     * @param group the group to be registered
     * @return the group
     * @throws IllegalArgumentException if a group with the same ID is already registered
     */
    LexiconGroup registerGroup(LexiconGroup group);

    /** @return the group with the ID or <tt>null</tt>, if there's none. */
    @Nullable
    LexiconGroup getGroup(String id);

    Collection<LexiconGroup> getGroups();
}
