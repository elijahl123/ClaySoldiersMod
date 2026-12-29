/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.attribute;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public final class CsmMobAttributes
{
    /** The chance of a soldier not being knocked back at all. */
    public static final Holder<Attribute> KB_RESISTANCE = register("knockback_resistance", 0.0D, 0.0D, 1.0D, false);
    /** A multiplier for the movement direction. 1 lets the entity move forward, -1 backward. */
    public static final Holder<Attribute> MV_FWDIRECTION = register("movement_direction", 1.0D, -1.0D, 1.0D, true);

    private CsmMobAttributes() { }

    private static Holder<Attribute> register(String name, double base, double min, double max, boolean sync) {
        return Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, CsmConstants.id(name),
                                          new RangedAttribute("attribute.name." + CsmConstants.ID + '.' + name, base, min, max).setSyncable(sync));
    }

    /** Makes sure the attributes are registered before they're used. */
    public static void initialize() { }
}
