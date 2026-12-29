/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.crafting;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.config.CsmConfig;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.function.BooleanSupplier;

/** Only loads a recipe, if it is enabled within the config of this mod. */
public record ConfigResourceCondition(Option option)
        implements ResourceCondition
{
    public static final ResourceConditionType<ConfigResourceCondition> TYPE =
            ResourceConditionType.create(CsmConstants.id("config"), StringRepresentable.fromEnum(Option::values).fieldOf("option").xmap(ConfigResourceCondition::new, ConfigResourceCondition::option));

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean test(HolderGetter.@Nullable Provider registryInfo) {
        return this.option.isEnabled.getAsBoolean();
    }

    public enum Option
            implements StringRepresentable
    {
        DYED_SOLDIER(() -> CsmConfig.Recipes.enableDyedSoldierRecipe),
        DYED_GLASS_SOLDIER(() -> CsmConfig.Recipes.enableDyedGlassSoldierRecipe),
        RESOURCE_SOLDIER(() -> CsmConfig.Recipes.enableResourceSoldierRecipe),
        SOLDIER_WASH(() -> CsmConfig.Recipes.enableSoldierWashRecipe),
        BRICK_SOLDIER_REVERSE(() -> CsmConfig.Recipes.enableBrickSoldierReverseRecipe);

        private final BooleanSupplier isEnabled;

        Option(BooleanSupplier isEnabled) {
            this.isEnabled = isEnabled;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
