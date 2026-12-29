/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.gui.lexicon;

import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconEntry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconGroup;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconRecipe;
import de.sanandrew.mods.claysoldiers.util.Resources;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/** A part of a page. The blocks are placed below each other. */
abstract sealed class LexiconBlock
{
    private static final int WIDTH = GuiLexicon.ENTRY_WIDTH;
    private static final int COLOR_TITLE = 0xFF8A4500;
    private static final int COLOR_TEXT = 0xFF000000;
    private static final int COLOR_LINK = 0xFF0080FF;
    private static final int COLOR_DIVIDER = 0xFF8A4500;
    private static final int LINE_HEIGHT = 9;
    private static final int SLOT_SIZE = 18;

    final int height;
    int y;

    private LexiconBlock(int height) {
        this.height = height;
    }

    abstract void extract(Context context, int x, int y);

    boolean click(GuiLexicon gui, int mouseX, int mouseY, int x, int y) {
        return false;
    }

    record Context(GuiGraphicsExtractor graphics, Font font, int x, int y, int mouseX, int mouseY)
    {
        boolean isHovered(int areaX, int areaY, int width, int height) {
            return this.mouseX >= areaX && this.mouseX < areaX + width && this.mouseY >= areaY && this.mouseY < areaY + height;
        }

        void drawSprite(int x, int y, int u, int v, int width, int height) {
            this.graphics.blit(GuiPipeline.TEXTURED, Resources.GUI_LEXICON.resource, x, y, u, v, width, height, 256, 256);
        }

        void drawItem(List<ItemStack> stacks, int x, int y) {
            ItemStack stack = cycle(stacks);
            if( stack != null && !stack.isEmpty() ) {
                this.graphics.item(stack, x, y);
                this.graphics.itemDecorations(this.font, stack, x, y);
                if( this.isHovered(x, y, 16, 16) ) {
                    this.graphics.setTooltipForNextFrame(this.font, stack, this.mouseX, this.mouseY);
                }
            }
        }

        void drawSlot(List<ItemStack> stacks, int x, int y) {
            this.drawSprite(x, y, 238, 0, SLOT_SIZE, SLOT_SIZE);
            this.drawItem(stacks, x + 1, y + 1);
        }

        /** Draws a slot with double the size. */
        void drawBigSlot(List<ItemStack> stacks, int x, int y) {
            ItemStack stack = cycle(stacks);
            this.graphics.pose().pushMatrix();
            this.graphics.pose().translate(x, y);
            this.graphics.pose().scale(2.0F, 2.0F);
            this.drawSprite(0, 0, 238, 0, SLOT_SIZE, SLOT_SIZE);
            if( stack != null ) {
                this.graphics.item(stack, 1, 1);
            }
            this.graphics.pose().popMatrix();
            if( stack != null && this.isHovered(x + 2, y + 2, 32, 32) ) {
                this.graphics.setTooltipForNextFrame(this.font, stack, this.mouseX, this.mouseY);
            }
        }
    }

    /** @return another element of the list each second or <tt>null</tt>, if the list is empty. */
    @Nullable
    private static <T> T cycle(List<T> list) {
        return list.isEmpty() ? null : list.get((int) (Util.getMillis() / 1_000L % list.size()));
    }

    static void drawCentered(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y) {
        Component styled = LexiconText.withBaseStyle(text);
        graphics.text(font, styled, x + (WIDTH - font.width(styled)) / 2, y, COLOR_TITLE, false);
    }

    static final class Title
            extends LexiconBlock
    {
        private final Component text;

        Title(Component text) {
            super(12);
            this.text = text;
        }

        @Override
        void extract(Context context, int x, int y) {
            drawCentered(context.graphics, context.font, this.text, x, y);
        }
    }

    static final class Text
            extends LexiconBlock
    {
        private final List<FormattedCharSequence> lines;

        Text(Font font, Component text) {
            this(font.split(text, WIDTH - 4));
        }

        private Text(List<FormattedCharSequence> lines) {
            super(lines.size() * LINE_HEIGHT + 4);
            this.lines = lines;
        }

        @Override
        void extract(Context context, int x, int y) {
            for( int i = 0; i < this.lines.size(); i++ ) {
                context.graphics.text(context.font, this.lines.get(i), x + 2, y + i * LINE_HEIGHT, COLOR_TEXT, false);
            }

            if( context.isHovered(x, y, WIDTH, this.height) && this.getClickEvent(context.font, context.mouseX, context.mouseY, x, y) != null ) {
                context.graphics.requestCursor(CursorTypes.POINTING_HAND);
            }
        }

        @Nullable
        private ClickEvent getClickEvent(Font font, int mouseX, int mouseY, int x, int y) {
            ActiveTextCollector.ClickableStyleFinder finder = new ActiveTextCollector.ClickableStyleFinder(font, mouseX, mouseY);
            for( int i = 0; i < this.lines.size(); i++ ) {
                finder.accept(x + 2, y + i * LINE_HEIGHT, this.lines.get(i));
            }

            return finder.result() != null ? finder.result().getClickEvent() : null;
        }

        @Override
        boolean click(GuiLexicon gui, int mouseX, int mouseY, int x, int y) {
            ClickEvent event = this.getClickEvent(gui.getFont(), mouseX, mouseY, x, y);
            if( event != null ) {
                gui.playClickSound();
                return gui.handleClick(event);
            }

            return false;
        }
    }

    static final class Picture
            extends LexiconBlock
    {
        private final Identifier texture;

        Picture(Identifier texture) {
            super(WIDTH / 2 + 4);
            this.texture = texture;
        }

        @Override
        void extract(Context context, int x, int y) {
            context.graphics.blit(GuiPipeline.TEXTURED, this.texture, x, y, 0.0F, 0.0F, WIDTH, WIDTH / 2, 256, 128, 256, 128);
        }
    }

    static final class BigIcon
            extends LexiconBlock
    {
        private final List<ItemStack> stacks;

        BigIcon(List<ItemStack> stacks) {
            super(SLOT_SIZE * 2 + 4);
            this.stacks = stacks;
        }

        @Override
        void extract(Context context, int x, int y) {
            context.drawBigSlot(this.stacks, x + (WIDTH - SLOT_SIZE * 2) / 2, y);
        }
    }

    static final class Divider
            extends LexiconBlock
    {
        Divider() {
            super(5);
        }

        @Override
        void extract(Context context, int x, int y) {
            context.graphics.fill(x + 2, y + 1, x + WIDTH - 2, y + 2, COLOR_DIVIDER);
        }
    }

    static final class EntryLink
            extends LexiconBlock
    {
        private final LexiconGroup group;
        private final LexiconEntry entry;
        private final Component title;

        EntryLink(LexiconGroup group, LexiconEntry entry) {
            super(14);
            this.group = group;
            this.entry = entry;
            this.title = LexiconText.withBaseStyle(entry.getTitle());
        }

        @Override
        void extract(Context context, int x, int y) {
            boolean isHovered = context.isHovered(x, y, WIDTH, this.height);
            ItemStack icon = cycle(this.entry.getIcons());
            if( icon != null ) {
                context.graphics.pose().pushMatrix();
                context.graphics.pose().translate(x + 2, y);
                context.graphics.pose().scale(0.75F, 0.75F);
                context.graphics.item(icon, 0, 0);
                context.graphics.pose().popMatrix();
            }

            context.graphics.text(context.font, this.title, x + 18, y + 2, isHovered ? COLOR_LINK : COLOR_TEXT, false);
            if( isHovered ) {
                context.graphics.requestCursor(CursorTypes.POINTING_HAND);
            }
        }

        @Override
        boolean click(GuiLexicon gui, int mouseX, int mouseY, int x, int y) {
            gui.playClickSound();
            gui.openPage(new LexiconPage.Entry(this.group, this.entry));
            return true;
        }
    }

    static final class Recipes
            extends LexiconBlock
    {
        private static final int ARROW_WIDTH = 18;
        private static final int ARROW_HEIGHT = 12;
        private static final int GAP = 4;

        private final List<LexiconRecipe> recipes;

        Recipes(List<LexiconRecipe> recipes) {
            super(recipes.stream().mapToInt(Recipes::getHeight).max().orElse(0) + 6);
            this.recipes = recipes;
        }

        private static int getHeight(LexiconRecipe recipe) {
            return recipe.type() == LexiconRecipe.Type.SMELTING ? SLOT_SIZE * 3 : recipe.height() * SLOT_SIZE;
        }

        @Override
        void extract(Context context, int x, int y) {
            LexiconRecipe recipe = cycle(this.recipes);
            if( recipe == null ) {
                return;
            }

            if( recipe.type() == LexiconRecipe.Type.SMELTING ) {
                drawSmelting(context, recipe, x, y);
            } else {
                drawCrafting(context, recipe, x, y);
            }
        }

        private static void drawSmelting(Context context, LexiconRecipe recipe, int x, int y) {
            int gridX = x + (WIDTH - SLOT_SIZE * 3 - ARROW_WIDTH - GAP * 2) / 2;
            context.drawSlot(recipe.ingredients().get(0), gridX, y);
            context.drawSprite(gridX + 2, y + SLOT_SIZE + 2, 224, 28, 14, 14);
            context.drawSlot(recipe.ingredients().get(1), gridX, y + SLOT_SIZE * 2);
            context.drawSprite(gridX + SLOT_SIZE + GAP, y + (SLOT_SIZE * 3 - ARROW_HEIGHT) / 2, 238, 18, ARROW_WIDTH, ARROW_HEIGHT);
            context.drawBigSlot(recipe.results(), gridX + SLOT_SIZE + ARROW_WIDTH + GAP * 2, y + SLOT_SIZE / 2);
        }

        private static void drawCrafting(Context context, LexiconRecipe recipe, int x, int y) {
            int columns = recipe.width();
            int gridHeight = recipe.height() * SLOT_SIZE;
            int gridX = x + (WIDTH - (columns + 1) * SLOT_SIZE - ARROW_WIDTH - GAP * 2) / 2;
            for( int i = 0; i < columns * recipe.height(); i++ ) {
                List<ItemStack> stacks = i < recipe.ingredients().size() ? recipe.ingredients().get(i) : List.of();
                context.drawSlot(stacks, gridX + i % columns * SLOT_SIZE, y + i / columns * SLOT_SIZE);
            }

            int arrowX = gridX + columns * SLOT_SIZE + GAP;
            boolean isShapeless = recipe.type() == LexiconRecipe.Type.SHAPELESS;
            context.drawSprite(arrowX, y + (gridHeight - ARROW_HEIGHT) / 2, 238, isShapeless ? 30 : 18, ARROW_WIDTH, ARROW_HEIGHT);
            context.drawSlot(recipe.results(), arrowX + ARROW_WIDTH + GAP, y + (gridHeight - SLOT_SIZE) / 2);
        }
    }

    record GroupIcon(Component title, Identifier texture, Supplier<LexiconPage> page) { }

    /** Shows the icons of all groups with two in each row. */
    static final class Groups
            extends LexiconBlock
    {
        private static final int COLUMNS = 2;
        private static final int CELL_WIDTH = WIDTH / COLUMNS;
        private static final int CELL_HEIGHT = 50;
        private static final int ICON_SIZE = 32;

        private final List<GroupIcon> groups;

        Groups(List<GroupIcon> groups) {
            super((groups.size() + COLUMNS - 1) / COLUMNS * CELL_HEIGHT);
            this.groups = groups;
        }

        @Override
        void extract(Context context, int x, int y) {
            for( int i = 0; i < this.groups.size(); i++ ) {
                GroupIcon group = this.groups.get(i);
                int cellX = x + i % COLUMNS * CELL_WIDTH;
                int cellY = y + i / COLUMNS * CELL_HEIGHT;
                boolean isHovered = context.isHovered(cellX, cellY, CELL_WIDTH, CELL_HEIGHT);
                Component title = LexiconText.withBaseStyle(group.title);
                context.graphics.blit(GuiPipeline.TEXTURED, group.texture, cellX + (CELL_WIDTH - ICON_SIZE) / 2, cellY + 2, 0.0F, 0.0F,
                                      ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
                context.graphics.text(context.font, title, cellX + (CELL_WIDTH - context.font.width(title)) / 2, cellY + ICON_SIZE + 5,
                                      isHovered ? COLOR_LINK : COLOR_TEXT, false);
                if( isHovered ) {
                    context.graphics.requestCursor(CursorTypes.POINTING_HAND);
                }
            }
        }

        @Override
        boolean click(GuiLexicon gui, int mouseX, int mouseY, int x, int y) {
            int index = (mouseX - x) / CELL_WIDTH + (mouseY - y) / CELL_HEIGHT * COLUMNS;
            if( mouseX - x < CELL_WIDTH * COLUMNS && index < this.groups.size() ) {
                gui.playClickSound();
                gui.openPage(this.groups.get(index).page.get());
                return true;
            }

            return false;
        }
    }
}
