/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.projectile;

import de.sanandrew.mods.claysoldiers.entity.projectile.EntityClayProjectile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Renders a projectile as a tiny block.
 */
public class RenderProjectile<T extends EntityClayProjectile>
        extends EntityRenderer<T, RenderProjectile.ProjectileRenderState>
{
    private static final float SCALE = 0.15F;

    private final ItemModelResolver itemModelResolver;
    private final Block renderedBlock;

    public RenderProjectile(EntityRendererProvider.Context context, Block renderedBlock) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
        this.renderedBlock = renderedBlock;
    }

    @Override
    public ProjectileRenderState createRenderState() {
        return new ProjectileRenderState();
    }

    @Override
    public void extractRenderState(T projectile, ProjectileRenderState state, float partialTicks) {
        super.extractRenderState(projectile, state, partialTicks);

        this.itemModelResolver.updateForNonLiving(state.item, new ItemStack(this.renderedBlock), ItemDisplayContext.FIXED, projectile);
    }

    @Override
    public void submit(ProjectileRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(SCALE, SCALE, SCALE);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();

        super.submit(state, poseStack, collector, camera);
    }

    public static class ProjectileRenderState
            extends EntityRenderState
    {
        public final ItemStackRenderState item = new ItemStackRenderState();
    }
}
