/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.model.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Selects the item model by the team of a soldier doll.
 */
public record TeamModelProperty()
        implements SelectItemModelProperty<Identifier>
{
    public static final SelectItemModelProperty.Type<TeamModelProperty, Identifier> TYPE =
            SelectItemModelProperty.Type.create(MapCodec.unit(new TeamModelProperty()), Identifier.CODEC);

    @Override
    @Nullable
    public Identifier get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
        return ItemModelRegistry.getDisplayedTeam(stack).getItemModel();
    }

    @Override
    public Codec<Identifier> valueCodec() {
        return Identifier.CODEC;
    }

    @Override
    public SelectItemModelProperty.Type<TeamModelProperty, Identifier> type() {
        return TYPE;
    }
}
