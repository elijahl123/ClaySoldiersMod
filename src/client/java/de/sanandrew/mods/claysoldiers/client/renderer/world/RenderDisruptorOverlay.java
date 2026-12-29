/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.world;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.item.ItemDisruptor;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;

/**
 * Shows the state of the held disruptor after it has been changed.
 */
public final class RenderDisruptorOverlay
        implements HudElement
{
    public static final RenderDisruptorOverlay INSTANCE = new RenderDisruptorOverlay();

    private static final long MAX_SHOWTIME_NANOSEC = 3_000_000_000L;
    private static final long FADEOUT_AT_NANOSEC = 2_500_000_000L;
    private static final int ICON_SIZE = 32;

    private long lastShownTime = 0L;
    private IDisruptable.DisruptState lastState = null;
    private int lastSlot = -1;

    private RenderDisruptorOverlay() { }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if( minecraft.player == null ) {
            return;
        }

        int slot = minecraft.player.getInventory().getSelectedSlot();
        ItemStack stack = minecraft.player.getMainHandItem();
        if( !ItemStackUtils.isItem(stack, ItemRegistry.DISRUPTOR) ) {
            this.lastSlot = -1;
            return;
        }

        IDisruptable.DisruptState state = ItemDisruptor.getState(stack);
        if( this.lastSlot != slot ) {
            this.lastSlot = slot;
            this.lastState = state;
            this.lastShownTime = System.nanoTime() - MAX_SHOWTIME_NANOSEC;
            return;
        }

        if( state != this.lastState ) {
            this.lastState = state;
            this.lastShownTime = System.nanoTime();
        }

        long shownTime = System.nanoTime() - this.lastShownTime;
        if( shownTime < MAX_SHOWTIME_NANOSEC ) {
            renderOverlay(graphics, minecraft.font, state, shownTime);
        }
    }

    private static void renderOverlay(GuiGraphicsExtractor graphics, Font font, IDisruptable.DisruptState state, long time) {
        IDisruptable.DisruptState[] states = IDisruptable.DisruptState.VALUES;
        float fade = 1.0F - Math.max(0L, time - FADEOUT_AT_NANOSEC) / (float) (MAX_SHOWTIME_NANOSEC - FADEOUT_AT_NANOSEC);
        int x = graphics.guiWidth() / 2 - ICON_SIZE / 2;
        int y = graphics.guiHeight() / 2 + 10;

        renderIcon(graphics, states[Math.floorMod(state.ordinal() - 1, states.length)], x - 34, y, 0.5F * fade);
        renderIcon(graphics, state, x, y, fade);
        renderIcon(graphics, states[(state.ordinal() + 1) % states.length], x + 34, y, 0.5F * fade);

        Component name = Component.translatable(ItemRegistry.DISRUPTOR.getDescriptionId() + ".state." + state.getSerializedName());
        graphics.centeredText(font, name, graphics.guiWidth() / 2, y + 36, ARGB.white(fade));
    }

    private static void renderIcon(GuiGraphicsExtractor graphics, IDisruptable.DisruptState state, int x, int y, float alpha) {
        graphics.blit(GuiPipeline.TEXTURED, CsmConstants.id("textures/gui/disruptor/" + state.getSerializedName() + ".png"), x, y, 0.0F, 0.0F,
                      ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE, ARGB.white(alpha));
    }
}
