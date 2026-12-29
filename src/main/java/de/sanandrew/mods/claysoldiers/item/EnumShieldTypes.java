/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public enum EnumShieldTypes
{
    SHIELD_NRM("shield_nrm"),
    SHIELD_STUD("shield_stud"),
    SHIELD_EEGG("starfruit"),
    SHIELD_EEGG_STUD("starfruit_stud");

    public final Identifier itemModel;

    public static final EnumShieldTypes[] VALUES = values();

    EnumShieldTypes(String modelName) {
        this.itemModel = CsmConstants.id(modelName);
    }

    public ItemStack createStack() {
        ItemStack stack = new ItemStack(ItemRegistry.SOLDIER_SHIELD);
        stack.set(DataComponents.ITEM_MODEL, this.itemModel);
        return stack;
    }
}
