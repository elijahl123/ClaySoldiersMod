/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.item.ItemDisruptor;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumClayHorseType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumGeckoType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumTurtleType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumWoolBunnyType;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

import java.util.UUID;

/** The data stored on the items of this mod. */
public final class CsmDataComponents
{
    public static final DataComponentType<UUID> TEAM = register("team", UUIDUtil.STRING_CODEC, UUIDUtil.STREAM_CODEC);

    public static final DataComponentType<EnumClayHorseType> HORSE_TYPE = registerEnum("horse_type", EnumClayHorseType.class);
    public static final DataComponentType<EnumClayHorseType> PEGASUS_TYPE = registerEnum("pegasus_type", EnumClayHorseType.class);
    public static final DataComponentType<EnumTurtleType> TURTLE_TYPE = registerEnum("turtle_type", EnumTurtleType.class);
    public static final DataComponentType<EnumWoolBunnyType> BUNNY_TYPE = registerEnum("bunny_type", EnumWoolBunnyType.class);
    public static final DataComponentType<EnumGeckoType> GECKO_TYPE = registerEnum("gecko_type", EnumGeckoType.class);

    public static final DataComponentType<ItemDisruptor.DisruptorType> DISRUPTOR_TYPE = registerEnum("disruptor_type", ItemDisruptor.DisruptorType.class);
    public static final DataComponentType<IDisruptable.DisruptState> DISRUPTOR_STATE = registerEnum("disruptor_state", IDisruptable.DisruptState.class);
    /** The time in milliseconds at which the disruptor was last used. */
    public static final DataComponentType<Long> DISRUPTOR_LAST_USED =
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, CsmConstants.id("disruptor_last_used"),
                              DataComponentType.<Long>builder().persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).ignoreSwapAnimation().build());

    private CsmDataComponents() { }

    private static <T extends Enum<T> & StringRepresentable> DataComponentType<T> registerEnum(String name, Class<T> enumClass) {
        T[] values = enumClass.getEnumConstants();
        return register(name, StringRepresentable.fromEnum(enumClass::getEnumConstants),
                        ByteBufCodecs.idMapper(id -> values[Math.clamp(id, 0, values.length - 1)], Enum::ordinal));
    }

    private static <T> DataComponentType<T> register(String name, Codec<T> codec, StreamCodec<ByteBuf, T> streamCodec) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, CsmConstants.id(name),
                                 DataComponentType.<T>builder().persistent(codec).networkSynchronized(streamCodec).build());
    }

    /** Makes sure the data components are registered before they're used. */
    public static void initialize() { }
}
