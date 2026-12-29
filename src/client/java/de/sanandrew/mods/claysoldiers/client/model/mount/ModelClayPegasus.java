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

public class ModelClayPegasus
        extends ModelClayHorse
{
    private final ModelPart wingL;
    private final ModelPart wingR;

    public ModelClayPegasus(ModelPart root) {
        super(root);

        this.wingL = root.getChild("wing_l");
        this.wingR = root.getChild("wing_r");
    }

    @Override
    public void setupAnim(MountRenderState state) {
        super.setupAnim(state);

        this.wingL.yRot = Mth.sin(state.wingSwing) / 6.0F;
        this.wingR.yRot = -this.wingL.yRot;
        this.wingL.zRot = Mth.cos(state.wingSwing) / (state.onGround ? 10.0F : 1.5F);
        this.wingR.zRot = -this.wingL.zRot;
    }
}
