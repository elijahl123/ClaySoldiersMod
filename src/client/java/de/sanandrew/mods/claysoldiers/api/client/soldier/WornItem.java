/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client.soldier;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/**
 * An item or block that is rendered on a soldier. Its model gets resolved once, so it should not depend on the soldier who wears it.
 */
public final class WornItem
{
    private final ItemModelResolver modelResolver;
    private final Supplier<ItemStack> stack;
    @Nullable
    private ItemStackRenderState model;

    public WornItem(ItemModelResolver modelResolver, Supplier<ItemStack> stack) {
        this.modelResolver = modelResolver;
        this.stack = stack;
    }

    /**
     * Renders the item.
     *
     * @param rotX  the rotation around the X axis in degrees, which is applied first
     * @param rotY  the rotation around the Y axis in degrees, which is applied second
     * @param rotZ  the rotation around the Z axis in degrees, which is applied last
     * @param scale the size of the item. A block is half as large as this value.
     */
    public void submit(SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector, double x, double y, double z,
                       float rotX, float rotY, float rotZ, float scale)
    {
        if( this.model == null ) {
            this.model = new ItemStackRenderState();
            this.modelResolver.updateForTopItem(this.model, this.stack.get(), ItemDisplayContext.FIXED, null, null, 0);
        }

        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.rotateDegrees(Axis.XP, rotX);
        poseStack.rotateDegrees(Axis.YP, rotY);
        poseStack.rotateDegrees(Axis.ZP, rotZ);
        poseStack.scale(scale, scale, scale);
        this.model.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
