/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.util;

public enum EnumParticle
{
    /** 20 particles of a breaking item */
    ITEM_BREAK,
    CRITICAL,
    HEARTS,
    SHOCKWAVE,
    /** needs an item with a firework explosion */
    FIREWORK,
    /** a small lightning bolt, which has the color of the item, if it is a concrete powder */
    LIGHTNING;

    public static final EnumParticle[] VALUES = values();
}
