/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.gui.lexicon;

import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconElement;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconEntry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconGroup;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconRecipe;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.util.Resources;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** A page which can be opened in the lexicon. */
abstract sealed class LexiconPage
{
    static final LexiconPage HOME = new Home();

    int scroll;

    abstract Component getTitle();

    abstract List<LexiconBlock> createBlocks(Context context);

    record Context(GuiLexicon gui, Font font, Predicate<String> isVisited) { }

    /** Shows all groups. */
    private static final class Home
            extends LexiconPage
    {
        @Override
        Component getTitle() {
            return Component.translatable(ItemRegistry.LEXICON.getDescriptionId());
        }

        @Override
        List<LexiconBlock> createBlocks(Context context) {
            List<LexiconBlock.GroupIcon> icons = new ArrayList<>();
            LexiconRegistry.INSTANCE.getGroups().forEach(group -> icons.add(new LexiconBlock.GroupIcon(group.getTitle(), group.icon, () -> {
                // there's no need for a list if it only has one element
                if( group.getEntries().size() == 1 ) {
                    return new LexiconPage.Entry(group, group.getEntries().iterator().next());
                }
                return new Group(group);
            })));
            icons.add(new LexiconBlock.GroupIcon(Component.translatable("lexicon.claysoldiers.search.name"), Resources.GUI_GROUPICON_SEARCH.resource, Search::new));

            return List.of(new LexiconBlock.Title(this.getTitle()), new LexiconBlock.Groups(icons));
        }
    }

    /** Shows all entries of a group. */
    static final class Group
            extends LexiconPage
    {
        private final LexiconGroup group;

        Group(LexiconGroup group) {
            this.group = group;
        }

        @Override
        Component getTitle() {
            return this.group.getTitle();
        }

        @Override
        List<LexiconBlock> createBlocks(Context context) {
            List<LexiconBlock> blocks = new ArrayList<>();
            blocks.add(new LexiconBlock.Title(this.getTitle()));
            for( LexiconEntry entry : this.group.getEntries() ) {
                blocks.add(new LexiconBlock.EntryLink(this.group, entry));
                if( entry.hasDivider ) {
                    blocks.add(new LexiconBlock.Divider());
                }
            }

            return blocks;
        }
    }

    static final class Entry
            extends LexiconPage
    {
        private final LexiconGroup group;
        private final LexiconEntry entry;

        Entry(LexiconGroup group, LexiconEntry entry) {
            this.group = group;
            this.entry = entry;
        }

        String getTarget() {
            return this.group.id + ':' + this.entry.id;
        }

        @Override
        Component getTitle() {
            return this.entry.getTitle();
        }

        @Override
        List<LexiconBlock> createBlocks(Context context) {
            List<LexiconBlock> blocks = new ArrayList<>();
            blocks.add(new LexiconBlock.Title(this.getTitle()));

            boolean hasHeader = false;
            for( LexiconElement element : this.entry.elements ) {
                switch( element ) {
                    case LexiconElement.Picture(Identifier texture) -> {
                        if( Minecraft.getInstance().getResourceManager().getResource(texture).isPresent() ) {
                            blocks.add(new LexiconBlock.Picture(texture));
                            hasHeader = true;
                        }
                    }
                    case LexiconElement.Text(Component text) -> {
                        if( !hasHeader && !this.entry.getIcons().isEmpty() ) {
                            blocks.add(new LexiconBlock.BigIcon(this.entry.getIcons()));
                        }
                        blocks.add(new LexiconBlock.Text(context.font, LexiconText.parse(text, context.isVisited)));
                        hasHeader = true;
                    }
                    case LexiconElement.Recipes(Supplier<List<LexiconRecipe>> supplier) -> {
                        List<LexiconRecipe> recipes = supplier.get();
                        if( !recipes.isEmpty() ) {
                            blocks.add(new LexiconBlock.Recipes(recipes));
                            hasHeader = true;
                        }
                    }
                    case LexiconElement.Entries(Supplier<List<LexiconEntry>> supplier) ->
                            supplier.get().forEach(subEntry -> blocks.add(new LexiconBlock.EntryLink(this.group, subEntry)));
                }
            }

            return blocks;
        }
    }

    static final class Search
            extends LexiconPage
    {
        String query = "";

        @Override
        Component getTitle() {
            return Component.translatable("lexicon.claysoldiers.search.name");
        }

        @Override
        List<LexiconBlock> createBlocks(Context context) {
            String search = this.query.strip().toLowerCase(Locale.ROOT);
            if( search.isEmpty() ) {
                return List.of();
            }

            List<LexiconBlock> titleMatches = new ArrayList<>();
            List<LexiconBlock> textMatches = new ArrayList<>();
            for( LexiconGroup group : LexiconRegistry.INSTANCE.getGroups() ) {
                for( LexiconEntry entry : group.getEntries() ) {
                    if( entry.getTitle().getString().toLowerCase(Locale.ROOT).contains(search) ) {
                        titleMatches.add(new LexiconBlock.EntryLink(group, entry));
                    } else if( entry.elements.stream().anyMatch(element -> element instanceof LexiconElement.Text(Component text)
                                                                                   && LexiconText.getPlainText(text).toLowerCase(Locale.ROOT).contains(search)) )
                    {
                        textMatches.add(new LexiconBlock.EntryLink(group, entry));
                    }
                }
            }

            List<LexiconBlock> blocks = new ArrayList<>();
            addResults(blocks, context, "title", titleMatches);
            addResults(blocks, context, "text", textMatches);
            return blocks;
        }

        private static void addResults(List<LexiconBlock> blocks, Context context, String type, List<LexiconBlock> matches) {
            if( !matches.isEmpty() ) {
                blocks.add(new LexiconBlock.Text(context.font, Component.empty().setStyle(LexiconText.getBaseStyle())
                                                                        .append(Component.translatable("lexicon.claysoldiers.search." + type).withStyle(ChatFormatting.DARK_GRAY))));
                blocks.addAll(matches);
            }
        }
    }
}
