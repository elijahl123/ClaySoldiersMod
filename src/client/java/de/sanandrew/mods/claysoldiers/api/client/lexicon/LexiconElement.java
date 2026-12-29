/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client.lexicon;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.function.Supplier;

/**
 * A part of a {@link LexiconEntry}.
 */
public sealed interface LexiconElement
{
    /** A picture with a size ratio of 2 to 1. */
    record Picture(Identifier texture)
            implements LexiconElement
    { }

    /**
     * A text, which can contain formatting codes and links. A link looks like <tt>{link:Shown Text|groupId:entryId}</tt> or <tt>{link:Shown Text|https://example.com}</tt>.
     */
    record Text(Component text)
            implements LexiconElement
    { }

    /** A recipe layout, which switches between all recipes supplied. The supplier is called each time the entry is opened. It isn't shown without any recipe. */
    record Recipes(Supplier<List<LexiconRecipe>> recipes)
            implements LexiconElement
    { }

    /** A list of links to other entries. The supplier is called each time the entry is opened. */
    record Entries(Supplier<List<LexiconEntry>> entries)
            implements LexiconElement
    { }
}
