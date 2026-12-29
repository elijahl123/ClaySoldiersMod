/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.mount;

import de.sanandrew.mods.claysoldiers.client.model.CsmModelLayers;
import de.sanandrew.mods.claysoldiers.client.model.mount.ModelClayPegasus;
import de.sanandrew.mods.claysoldiers.client.model.mount.ModelGecko;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityClayMount;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityGecko;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityPegasus;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderClayMount<T extends EntityClayMount<?, ?>>
        extends MobRenderer<T, MountRenderState, EntityModel<MountRenderState>>
{
    private static final float SCALE = 0.6F;

    public RenderClayMount(EntityRendererProvider.Context context, EntityModel<MountRenderState> model, float shadowSize) {
        super(context, model, shadowSize);
    }

    @Override
    public MountRenderState createRenderState() {
        return new MountRenderState();
    }

    @Override
    public void extractRenderState(T mount, MountRenderState state, float partialTicks) {
        super.extractRenderState(mount, state, partialTicks);

        state.texture = mount.getTexture();
        state.onGround = mount.onGround();
    }

    @Override
    protected void scale(MountRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public Identifier getTextureLocation(MountRenderState state) {
        return state.texture;
    }

    public static class Pegasus
            extends RenderClayMount<EntityPegasus>
    {
        public Pegasus(EntityRendererProvider.Context context) {
            super(context, new ModelClayPegasus(context.bakeLayer(CsmModelLayers.MOUNT_PEGASUS)), 0.2F);
        }

        @Override
        public void extractRenderState(EntityPegasus pegasus, MountRenderState state, float partialTicks) {
            super.extractRenderState(pegasus, state, partialTicks);

            state.wingSwing = Mth.lerp(partialTicks, pegasus.prevWingSwing, pegasus.wingSwing);
        }
    }

    public static class Gecko
            extends RenderClayMount<EntityGecko>
    {
        public Gecko(EntityRendererProvider.Context context) {
            super(context, new ModelGecko(context.bakeLayer(CsmModelLayers.MOUNT_GECKO)), 0.2F);

            this.addLayer(new LayerGeckoSpots(this));
        }

        @Override
        public void extractRenderState(EntityGecko gecko, MountRenderState state, float partialTicks) {
            super.extractRenderState(gecko, state, partialTicks);

            state.texture = gecko.getMountType().textureBody;
            state.spotsTexture = gecko.getMountType().textureSpots;
        }
    }
}
