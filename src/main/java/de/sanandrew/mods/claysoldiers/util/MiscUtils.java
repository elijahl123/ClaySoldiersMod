/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.util;

import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ColorCollection;
import org.jspecify.annotations.Nullable;

import java.util.Random;

public final class MiscUtils
{
    public static final RNG RNG = new RNG();

    private MiscUtils() { }

    public static <T> T defIfNull(@Nullable T val, T def) {
        return val != null ? val : def;
    }

    /**
     * Gets the color an item has within a group of dyed items (wool, stained glass, ...)
     * @return the color of the item or <tt>null</tt>, if the item isn't part of the collection.
     */
    @Nullable
    public static DyeColor getColor(ItemStack stack, ColorCollection<Item> items) {
        for( DyeColor color : DyeColor.values() ) {
            if( stack.is(items.pick(color)) ) {
                return color;
            }
        }

        return null;
    }

    /** Gets the RGB value for a color. This is the same value used for dyed leather armor and banners. */
    public static int getColorRgb(DyeColor color) {
        return CommonColors.TEXTURE_TINT_COLORS.pick(color) & 0xFFFFFF;
    }

    public static float randomPitch() {
        return ((RNG.randomFloat() - RNG.randomFloat()) * 0.7F + 1.0F) * 2.0F;
    }

    public static final class RNG
    {
        private final Random random = new Random();

        private RNG() { }

        public int randomInt(int bound) {
            return this.random.nextInt(bound);
        }

        public float randomFloat() {
            return this.random.nextFloat();
        }

        public double randomDouble() {
            return this.random.nextDouble();
        }

        public double randomGaussian() {
            return this.random.nextGaussian();
        }

        public boolean randomBool() {
            return this.random.nextBoolean();
        }
    }
}
