/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.entity;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

public interface IDisruptable
{
    /** The damage type used by the disruptor. It kills soldiers and their mounts instantly, without triggering most upgrades. */
    ResourceKey<DamageType> DISRUPT_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CsmConstants.id("disrupt"));

    void disrupt();

    DisruptState getDisruptableState();

    static DamageSource disruptDamage(Level level) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DISRUPT_DAMAGE));
    }

    static boolean isDisruptDamage(@Nullable DamageSource source) {
        return source != null && source.is(DISRUPT_DAMAGE);
    }

    enum DisruptState
            implements StringRepresentable
    {
        ALL,
        ALL_DOLLS,
        SOLDIERS,
        MOUNTS,
        COMPANIONS,
        CLAY;

        public static final DisruptState[] VALUES = values();
        public static final Codec<DisruptState> CODEC = StringRepresentable.fromEnum(DisruptState::values);

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
