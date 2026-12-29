/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.model.item;

import de.sanandrew.mods.claysoldiers.api.doll.ItemDoll;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumGeckoType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumTurtleType;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Colors a layer of a doll by its team or type.
 *
 * @param layer the index of the layer. The dolls of geckos and turtles have two layers with different colors.
 */
public record DollColorTint(int layer)
        implements ItemTintSource
{
    public static final MapCodec<DollColorTint> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("layer", 0).forGetter(DollColorTint::layer))
                                .apply(instance, DollColorTint::new)
    );

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return getColor(stack, this.layer);
    }

    /**
     * Gets the color of a doll. This returns white for every other item.
     */
    public static int getColor(ItemStack stack, int layer) {
        Item item = stack.getItem();
        int color;
        if( item == ItemRegistry.DOLL_SOLDIER ) {
            color = ItemModelRegistry.getDisplayedTeam(stack).getItemColor();
        } else if( item == ItemRegistry.DOLL_GECKO ) {
            EnumGeckoType type = ItemRegistry.DOLL_GECKO.getType(stack);
            color = layer == 0 ? type.itemColorBody : type.itemColorSpots;
        } else if( item == ItemRegistry.DOLL_TURTLE ) {
            EnumTurtleType type = ItemRegistry.DOLL_TURTLE.getType(stack);
            color = layer == 0 ? type.itemColorBody : type.itemColorShell;
        } else if( item instanceof ItemDoll<?, ?> doll && layer == 0 ) {
            color = doll.getType(stack).getItemColor();
        } else {
            color = -1;
        }

        return ARGB.opaque(color);
    }

    @Override
    public MapCodec<DollColorTint> type() {
        return MAP_CODEC;
    }
}
