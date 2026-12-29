/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client.lexicon;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A group of lexicon entries. Its title is translated with the key <tt>lexicon.[modId].[id].name</tt>.
 */
public final class LexiconGroup
{
    public final String modId;
    public final String id;
    /** The location of a 32x32 pixels texture */
    public final Identifier icon;

    private final Map<String, LexiconEntry> entries = new LinkedHashMap<>();

    public LexiconGroup(String modId, String id, Identifier icon) {
        this.modId = modId;
        this.id = id;
        this.icon = icon;
    }

    public String getTranslationKey() {
        return String.format("lexicon.%s.%s", this.modId, this.id);
    }

    public Component getTitle() {
        return Component.translatable(this.getTranslationKey() + ".name");
    }

    /**
     * Adds an entry to this group. An entry with the same ID will be replaced.
     *
     * @param entry the entry
     * @return this group
     */
    public LexiconGroup addEntry(LexiconEntry entry) {
        this.entries.put(entry.id, entry);
        return this;
    }

    @Nullable
    public LexiconEntry getEntry(String id) {
        return this.entries.get(id);
    }

    public Collection<LexiconEntry> getEntries() {
        return Collections.unmodifiableCollection(this.entries.values());
    }
}
