/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.network.packet;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tells the client about the recipes of this mod, since the game itself doesn't send them. They are shown in the lexicon.
 * Recipes without a fixed layout (e.g. dyeing soldiers) have no displays, but are part of the map if they're enabled.
 */
public record PacketSyncRecipes(Map<Identifier, List<RecipeDisplay>> recipes)
        implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<PacketSyncRecipes> TYPE = new CustomPacketPayload.Type<>(CsmConstants.id("sync_recipes"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSyncRecipes> STREAM_CODEC =
            ByteBufCodecs.<RegistryFriendlyByteBuf, Identifier, List<RecipeDisplay>, Map<Identifier, List<RecipeDisplay>>>map(
                    LinkedHashMap::new, Identifier.STREAM_CODEC, RecipeDisplay.STREAM_CODEC.apply(ByteBufCodecs.list())
            ).map(PacketSyncRecipes::new, PacketSyncRecipes::recipes);

    public static PacketSyncRecipes create(MinecraftServer server) {
        Map<Identifier, List<RecipeDisplay>> recipes = new TreeMap<>();
        for( RecipeHolder<?> holder : server.getRecipeManager().getRecipes() ) {
            Identifier id = holder.id().identifier();
            if( id.getNamespace().equals(CsmConstants.ID) ) {
                recipes.put(id, holder.value().display());
            }
        }

        return new PacketSyncRecipes(recipes);
    }

    @Override
    public CustomPacketPayload.Type<PacketSyncRecipes> type() {
        return TYPE;
    }
}
