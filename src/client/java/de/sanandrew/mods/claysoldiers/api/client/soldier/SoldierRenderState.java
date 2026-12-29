/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client.soldier;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/**
 * The render state of a soldier.
 */
public class SoldierRenderState
        extends HumanoidRenderState
{
    /** The rendered soldier. Only use this to read values while the soldier is rendered. */
    public ISoldier<?> soldier;
    public float partialTicks;
    public Identifier texture;
    public boolean onGround;
    /** Whether the soldier is rendered twice as large as usual. */
    public boolean isLarge;

    /** The light coordinates of the soldier without the changes made by render hooks. */
    public int originalLightCoords;
    /** The color the body is multiplied with. */
    public int bodyColor;
    /** Whether the body is rendered with translucency. */
    public boolean translucentBody;

    /** The rotation of the cape in degrees. */
    public float capeFlap;
    public float capeLean;
    public float capeLean2;
}
