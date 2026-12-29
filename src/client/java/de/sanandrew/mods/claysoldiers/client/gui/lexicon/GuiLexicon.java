/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.gui.lexicon;

import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconEntry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconGroup;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.util.Resources;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/** The screen of the Clay Lexicon. It remembers the last page shown until the game is closed. */
public class GuiLexicon
        extends Screen
{
    private static final int SIZE_X = 200;
    private static final int SIZE_Y = 213;
    private static final int ENTRY_X = 12;
    private static final int ENTRY_Y = 19;
    static final int ENTRY_WIDTH = 165;
    private static final int ENTRY_HEIGHT = 165;
    private static final int NAV_Y = 189;
    private static final int SCROLL_STEP = 16;
    private static final int COLOR_SCROLLBAR = 0xFF505050;

    private static final Deque<LexiconPage> HISTORY = new ArrayDeque<>();
    private static final Set<String> VISITED = new HashSet<>();

    private final List<NavButton> navButtons = List.of(new NavButton(ENTRY_X, NAV_Y, 238, 52, 220, 52, 18, 10, "back", GuiLexicon::goBack),
                                                       new NavButton(ENTRY_X + (ENTRY_WIDTH - 10) / 2, NAV_Y, 246, 62, 236, 62, 10, 10, "home", GuiLexicon::goHome));

    private int left;
    private int top;
    private int scroll;
    private boolean isScrolling;
    private int contentHeight;
    private List<LexiconBlock> blocks = List.of();
    @Nullable
    private EditBox searchBox;

    public GuiLexicon() {
        super(Component.translatable(ItemRegistry.LEXICON.getDescriptionId()));
    }

    private static LexiconPage getPage() {
        return HISTORY.isEmpty() ? LexiconPage.HOME : HISTORY.getLast();
    }

    @Override
    protected void init() {
        this.left = (this.width - SIZE_X) / 2;
        this.top = (this.height - SIZE_Y) / 2;
        this.showPage(getPage().scroll);
    }

    private void showPage(int newScroll) {
        this.clearWidgets();
        this.searchBox = null;

        if( getPage() instanceof LexiconPage.Search search ) {
            this.searchBox = new EditBox(this.font, this.left + ENTRY_X + 2, this.top + ENTRY_Y + 12, ENTRY_WIDTH - 4, 14, search.getTitle());
            this.searchBox.setMaxLength(64);
            this.searchBox.setValue(search.query);
            this.searchBox.setResponder(query -> {
                if( !search.query.equals(query) ) {
                    search.query = query;
                    this.layoutPage(0);
                }
            });
            this.addRenderableWidget(this.searchBox);
            this.setInitialFocus(this.searchBox);
        }

        this.layoutPage(newScroll);
    }

    private void layoutPage(int newScroll) {
        this.blocks = getPage().createBlocks(new LexiconPage.Context(this, this.font, VISITED::contains));
        this.contentHeight = 0;
        for( LexiconBlock block : this.blocks ) {
            block.y = this.contentHeight;
            this.contentHeight += block.height;
        }

        this.setScroll(newScroll);
    }

    private void setScroll(int newScroll) {
        this.scroll = Math.clamp(newScroll, 0, this.getMaxScroll());
        getPage().scroll = this.scroll;
    }

    private int getMaxScroll() {
        return Math.max(0, this.contentHeight - this.getContentAreaHeight());
    }

    /** The search box covers the upper part of the page. */
    private int getContentAreaY() {
        return this.top + ENTRY_Y + (this.searchBox != null ? 30 : 0);
    }

    private int getContentAreaHeight() {
        return ENTRY_HEIGHT - (this.searchBox != null ? 30 : 0);
    }

    void openPage(LexiconPage page) {
        HISTORY.addLast(page);
        if( page instanceof LexiconPage.Entry entryPage ) {
            VISITED.add(entryPage.getTarget());
        }
        this.showPage(0);
    }

    private void goBack() {
        if( !HISTORY.isEmpty() ) {
            HISTORY.removeLast();
            this.showPage(getPage().scroll);
        }
    }

    private void goHome() {
        if( !HISTORY.isEmpty() ) {
            HISTORY.clear();
            this.showPage(0);
        }
    }

    /** Opens the search with the text already filled in. */
    public void openSearch(String query) {
        LexiconPage.Search page = new LexiconPage.Search();
        page.query = query;
        this.openPage(page);
    }

    /** Opens the page of a group or an entry with the name <tt>groupId</tt> or <tt>groupId:entryId</tt>. */
    public void openEntry(String target) {
        String[] ids = target.split(":", 2);
        LexiconGroup group = LexiconRegistry.INSTANCE.getGroup(ids[0]);
        LexiconEntry entry = group != null && ids.length == 2 ? group.getEntry(ids[1]) : null;
        if( entry == null && ids.length == 2 ) { // some texts name the wrong group
            for( LexiconGroup other : LexiconRegistry.INSTANCE.getGroups() ) {
                entry = other.getEntry(ids[1]);
                if( entry != null ) {
                    group = other;
                    break;
                }
            }
        }

        if( entry != null ) {
            this.openPage(new LexiconPage.Entry(group, entry));
        } else if( group != null ) {
            this.openPage(new LexiconPage.Group(group));
        }
    }

    boolean handleClick(ClickEvent event) {
        if( event instanceof ClickEvent.Custom(Identifier id, Optional<Tag> payload) && id.equals(LexiconText.CLICK_ENTRY) ) {
            payload.flatMap(Tag::asString).ifPresent(this::openEntry);
        } else {
            defaultHandleClickEvent(event, this.minecraft, this);
        }

        return true;
    }

    void playClickSound() {
        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, Resources.GUI_LEXICON.resource, this.left, this.top, 0.0F, 0.0F, SIZE_X, SIZE_Y, 256, 256);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        if( this.searchBox != null ) {
            LexiconBlock.drawCentered(graphics, this.font, getPage().getTitle(), this.left + ENTRY_X, this.top + ENTRY_Y);
        }

        int areaX = this.left + ENTRY_X;
        int areaY = this.getContentAreaY();
        int areaHeight = this.getContentAreaHeight();
        boolean isInArea = this.isInContentArea(mouseX, mouseY);
        LexiconBlock.Context context = new LexiconBlock.Context(graphics, this.font, areaX, areaY - this.scroll, isInArea ? mouseX : -1, isInArea ? mouseY : -1);

        graphics.enableScissor(areaX, areaY, areaX + ENTRY_WIDTH, areaY + areaHeight);
        for( LexiconBlock block : this.blocks ) {
            if( block.y + block.height > this.scroll && block.y < this.scroll + areaHeight ) {
                block.extract(context, areaX, areaY - this.scroll + block.y);
            }
        }
        graphics.disableScissor();

        if( this.getMaxScroll() > 0 ) {
            int barHeight = Math.max(12, areaHeight * areaHeight / this.contentHeight);
            int barY = areaY + (areaHeight - barHeight) * this.scroll / this.getMaxScroll();
            graphics.fill(areaX + ENTRY_WIDTH + 3, barY, areaX + ENTRY_WIDTH + 6, barY + barHeight, COLOR_SCROLLBAR);
        }

        if( !HISTORY.isEmpty() ) {
            for( NavButton button : this.navButtons ) {
                boolean isHovered = button.isHovered(this, mouseX, mouseY);
                graphics.blit(GuiPipeline.TEXTURED, Resources.GUI_LEXICON.resource, this.left + button.x, this.top + button.y,
                              isHovered ? button.hoverU : button.u, isHovered ? button.hoverV : button.v, button.width, button.height, 256, 256);
                if( isHovered ) {
                    graphics.requestCursor(CursorTypes.POINTING_HAND);
                    graphics.setTooltipForNextFrame(this.font, Component.translatable("lexicon.claysoldiers.button." + button.name), mouseX, mouseY);
                }
            }
        }
    }

    private boolean isInContentArea(double x, double y) {
        int areaX = this.left + ENTRY_X;
        int areaY = this.getContentAreaY();
        return x >= areaX && x < areaX + ENTRY_WIDTH && y >= areaY && y < areaY + this.getContentAreaHeight();
    }

    private boolean isOnScrollbar(double x, double y) {
        int barX = this.left + ENTRY_X + ENTRY_WIDTH;
        int areaY = this.getContentAreaY();
        return this.getMaxScroll() > 0 && x >= barX && x < barX + 9 && y >= areaY && y < areaY + this.getContentAreaHeight();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if( event.isMouse4() || event.isRightMouse() ) {
            this.goBack();
            return true;
        }

        if( event.isLeftMouse() ) {
            for( NavButton button : this.navButtons ) {
                if( !HISTORY.isEmpty() && button.isHovered(this, event.x(), event.y()) ) {
                    this.playClickSound();
                    button.action.accept(this);
                    return true;
                }
            }

            if( this.isOnScrollbar(event.x(), event.y()) ) {
                this.isScrolling = true;
                this.scrollTo(event.y());
                return true;
            }

            if( this.isInContentArea(event.x(), event.y()) ) {
                int x = this.left + ENTRY_X;
                int y = this.getContentAreaY() - this.scroll;
                for( LexiconBlock block : this.blocks ) {
                    if( event.y() >= y + block.y && event.y() < y + block.y + block.height ) {
                        return block.click(this, (int) event.x(), (int) event.y(), x, y + block.y);
                    }
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if( this.isScrolling ) {
            this.scrollTo(event.y());
            return true;
        }

        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.isScrolling = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        this.setScroll(this.scroll - (int) Math.round(scrollY * SCROLL_STEP));
        return true;
    }

    private void scrollTo(double mouseY) {
        this.setScroll((int) Math.round((mouseY - this.getContentAreaY()) / this.getContentAreaHeight() * this.getMaxScroll()));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if( this.searchBox == null || !this.searchBox.isFocused() ) {
            if( event.key() == InputConstants.KEY_BACKSPACE ) {
                this.goBack();
                return true;
            }
            if( this.minecraft.options.keyInventory.matches(event) ) {
                this.onClose();
                return true;
            }
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    private record NavButton(int x, int y, int u, int v, int hoverU, int hoverV, int width, int height, String name, Consumer<GuiLexicon> action)
    {
        private boolean isHovered(GuiLexicon gui, double mouseX, double mouseY) {
            return mouseX >= gui.left + this.x && mouseX < gui.left + this.x + this.width && mouseY >= gui.top + this.y && mouseY < gui.top + this.y + this.height;
        }
    }
}
