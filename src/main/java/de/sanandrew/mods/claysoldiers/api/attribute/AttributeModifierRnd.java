/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.attribute;

import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** An attribute modifier with a random part, which is determined whenever the modifier gets applied to an entity. */
public record AttributeModifierRnd(Identifier id, double amount, double rngMultiplier, AttributeModifier.Operation operation)
{
    public AttributeModifier roll(RandomSource random) {
        return new AttributeModifier(this.id, this.amount + random.nextFloat() * this.rngMultiplier, this.operation);
    }
}
