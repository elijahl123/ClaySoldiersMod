/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.model.mount;

import de.sanandrew.mods.claysoldiers.client.renderer.mount.MountRenderState;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class ModelGecko
        extends ModelSmallMount
{
    private final ModelPart tail;

    public ModelGecko(ModelPart root) {
        super(root, 0.6662F, 0.5F);

        this.tail = root.getChild("tail");
    }

    @Override
    public void setupAnim(MountRenderState state) {
        super.setupAnim(state);

        this.tail.yRot = Mth.cos(state.walkAnimationPos * 0.6662F + Mth.PI) * 0.5F * state.walkAnimationSpeed;
    }
}
