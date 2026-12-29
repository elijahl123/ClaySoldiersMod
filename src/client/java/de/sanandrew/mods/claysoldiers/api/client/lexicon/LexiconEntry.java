/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client.lexicon;

import com.google.common.base.Suppliers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * An entry of the lexicon, which consists of elements shown from top to bottom.
 * Its title is translated with the key <tt>lexicon.[modId].[groupId].[id].name</tt> and its text with <tt>lexicon.[modId].[groupId].[id].text</tt>.
 */
public final class LexiconEntry
{
    public final String id;
    public final List<LexiconElement> elements;
    /** <tt>true</tt>, if a divider should be drawn below this entry in the list of its group */
    public final boolean hasDivider;

    private final String translationKey;
    private final Supplier<List<ItemStack>> icons;

    private LexiconEntry(Builder builder) {
        this.id = builder.id;
        this.translationKey = builder.translationKey;
        this.icons = Suppliers.memoize(builder.icons::get);
        this.elements = List.copyOf(builder.elements);
        this.hasDivider = builder.hasDivider;
    }

    public static Builder builder(LexiconGroup group, String id) {
        return new Builder(group, id);
    }

    public Component getTitle() {
        return Component.translatable(this.translationKey + ".name");
    }

    /** @return All items which represent this entry. The lexicon switches between them. */
    public List<ItemStack> getIcons() {
        return this.icons.get();
    }

    public static final class Builder
    {
        private final String id;
        private final String translationKey;
        private final List<LexiconElement> elements = new ArrayList<>();
        private Supplier<List<ItemStack>> icons = List::of;
        private boolean hasDivider;

        private Builder(LexiconGroup group, String id) {
            this.id = id;
            this.translationKey = group.getTranslationKey() + '.' + id;
        }

        /** @param icons The items which represent this entry. The supplier isn't called before the entry is shown. */
        public Builder icons(Supplier<List<ItemStack>> icons) {
            this.icons = icons;
            return this;
        }

        public Builder icon(Supplier<ItemStack> icon) {
            return this.icons(() -> List.of(icon.get()));
        }

        /** Adds a picture with a size ratio of 2 to 1. */
        public Builder picture(Identifier texture) {
            return this.element(new LexiconElement.Picture(texture));
        }

        /** Adds the default text of this entry. */
        public Builder text() {
            return this.text("text");
        }

        /** Adds a text with the translation key <tt>lexicon.[modId].[groupId].[id].[key]</tt>. */
        public Builder text(String key) {
            return this.element(new LexiconElement.Text(Component.translatable(this.translationKey + '.' + key)));
        }

        /** Adds a recipe layout, which switches between all recipes. */
        public Builder recipes(Supplier<List<LexiconRecipe>> recipes) {
            return this.element(new LexiconElement.Recipes(recipes));
        }

        public Builder element(LexiconElement element) {
            this.elements.add(element);
            return this;
        }

        public Builder divider() {
            this.hasDivider = true;
            return this;
        }

        public LexiconEntry build() {
            return new LexiconEntry(this);
        }
    }
}
