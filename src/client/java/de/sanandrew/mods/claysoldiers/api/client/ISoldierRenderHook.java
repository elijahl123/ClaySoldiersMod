/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client;

import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;

/**
 * A hook which is called right before and right after the body of a soldier is rendered.
 */
public interface ISoldierRenderHook
{
    /**
     * Hooks with a lower priority value are called first.
     */
    int getPriority();

    /**
     * Called before the body of the soldier is submitted.
     * Transformations applied to the pose stack also affect everything the soldier wears or holds.
     * Changes to {@code state.lightCoords}, {@code state.translucentBody} and {@code state.bodyColor} only affect the body.
     *
     * @param state     the render state of the soldier
     * @param poseStack the pose stack
     */
    default void renderModelPre(SoldierRenderState state, PoseStack poseStack) { }

    /**
     * Called after the body of the soldier is submitted and before the render layers are.
     *
     * @param state     the render state of the soldier
     * @param poseStack the pose stack
     * @param collector the collector for everything that should be rendered additionally
     */
    default void renderModelPost(SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) { }
}
