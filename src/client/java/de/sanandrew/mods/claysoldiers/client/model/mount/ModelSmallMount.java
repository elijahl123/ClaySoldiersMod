/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.model.mount;

import de.sanandrew.mods.claysoldiers.client.renderer.mount.MountRenderState;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The model of the four-legged mounts that are smaller than a horse.
 */
public class ModelSmallMount
        extends EntityModel<MountRenderState>
{
    private final ModelPart head;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart leg3;
    private final ModelPart leg4;
    private final float legSpeed;
    private final float legSwing;

    protected ModelSmallMount(ModelPart root, float legSpeed, float legSwing) {
        super(root);

        this.head = root.getChild("head");
        this.leg1 = root.getChild("leg1");
        this.leg2 = root.getChild("leg2");
        this.leg3 = root.getChild("leg3");
        this.leg4 = root.getChild("leg4");
        this.legSpeed = legSpeed;
        this.legSwing = legSwing;
    }

    @Override
    public void setupAnim(MountRenderState state) {
        super.setupAnim(state);

        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

        this.leg1.xRot = Mth.cos(state.walkAnimationPos * this.legSpeed + Mth.PI) * this.legSwing * state.walkAnimationSpeed;
        this.leg2.xRot = Mth.cos(state.walkAnimationPos * this.legSpeed) * this.legSwing * state.walkAnimationSpeed;
        this.leg3.xRot = this.leg2.xRot;
        this.leg4.xRot = this.leg1.xRot;
    }

    public static ModelSmallMount turtle(ModelPart root) {
        return new ModelSmallMount(root, 1.6662F, 1.5F);
    }

    public static ModelSmallMount woolBunny(ModelPart root) {
        return new ModelSmallMount(root, 1.6662F, 1.5F);
    }
}
