/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.mount;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class MountRenderState
        extends LivingEntityRenderState
{
    public Identifier texture;
    /** The texture of the spots of a gecko. */
    @Nullable
    public Identifier spotsTexture;
    public boolean onGround;
    /** The progress of the wing animation of a pegasus. */
    public float wingSwing;
}
