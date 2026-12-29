/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.soldier;

import de.sanandrew.mods.claysoldiers.api.client.ISoldierRenderHook;
import de.sanandrew.mods.claysoldiers.api.client.soldier.ISoldierRender;
import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;
import de.sanandrew.mods.claysoldiers.api.client.soldier.WornItem;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.client.ClaySoldiersClient;
import de.sanandrew.mods.claysoldiers.client.model.CsmModelLayers;
import de.sanandrew.mods.claysoldiers.client.model.ModelClaySoldier;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractSkullBlock;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Supplier;

public class RenderClaySoldier
        extends MobRenderer<EntityClaySoldier, SoldierRenderState, HumanoidModel<SoldierRenderState>>
        implements ISoldierRender
{
    private static final float SCALE = 0.2F;
    private static final float SCALE_LARGE = 0.4F;

    private final EntityRendererProvider.Context context;
    private final NavigableMap<Integer, List<ISoldierRenderHook>> renderHooks = new TreeMap<>();

    public RenderClaySoldier(EntityRendererProvider.Context context) {
        super(context, new ModelClaySoldier(context.bakeLayer(CsmModelLayers.CLAY_SOLDIER)), 0.1F);
        this.context = context;

        this.addLayer(new PostRenderHooks());
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        ClaySoldiersClient.PLUGINS.forEach(plugin -> plugin.registerSoldierRenderLayer(this));
        ClaySoldiersClient.PLUGINS.forEach(plugin -> plugin.registerSoldierRenderHook(this::addRenderHook));
    }

    @Override
    public SoldierRenderState createRenderState() {
        return new SoldierRenderState();
    }

    @Override
    public void extractRenderState(EntityClaySoldier soldier, SoldierRenderState state, float partialTicks) {
        super.extractRenderState(soldier, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(soldier, state, partialTicks, this.itemModelResolver);

        state.soldier = soldier;
        state.partialTicks = partialTicks;
        state.texture = getTexture(soldier);
        state.onGround = soldier.onGround();
        state.isLarge = Boolean.TRUE.equals(soldier.i58O55);
        state.bodyColor = -1;
        state.translucentBody = false;

        extractSkull(soldier, state);
        extractCape(soldier, state, partialTicks);
    }

    private static Identifier getTexture(EntityClaySoldier soldier) {
        int textureId = soldier.getTextureId();
        return switch( soldier.getTextureType() ) {
            case 0x02 -> soldier.getSoldierTeam().getUniqueTexture(textureId);
            case 0x01 -> soldier.getSoldierTeam().getRareTexture(textureId);
            default -> soldier.getSoldierTeam().getNormalTexture(textureId);
        };
    }

    private static void extractSkull(EntityClaySoldier soldier, SoldierRenderState state) {
        ISoldierUpgradeInst skull = soldier.getUpgradeInstance(Upgrades.MC_SKULL, EnumUpgradeType.MISC);
        if( skull != null && skull.getSavedStack().getItem() instanceof BlockItem item && item.getBlock() instanceof AbstractSkullBlock block ) {
            state.wornHeadType = block.getType();
            state.wornHeadProfile = skull.getSavedStack().get(DataComponents.PROFILE);
            state.headItem.clear();
        }
    }

    private static void extractCape(EntityClaySoldier soldier, SoldierRenderState state, float partialTicks) {
        double dX = soldier.getChasingPosX(partialTicks) - Mth.lerp(partialTicks, soldier.xo, soldier.getX());
        double dY = soldier.getChasingPosY(partialTicks) - Mth.lerp(partialTicks, soldier.yo, soldier.getY());
        double dZ = soldier.getChasingPosZ(partialTicks) - Mth.lerp(partialTicks, soldier.zo, soldier.getZ());
        float yaw = state.bodyRot * Mth.DEG_TO_RAD;
        double sinYaw = Mth.sin(yaw);
        double cosYaw = -Mth.cos(yaw);

        state.capeFlap = Math.clamp((float) dY * 10.0F, -6.0F, 32.0F) + Mth.sin(state.walkAnimationPos) * 3.2F * state.walkAnimationSpeed;
        state.capeLean = Math.clamp((float) (dX * sinYaw + dZ * cosYaw) * 100.0F, 0.0F, 150.0F);
        state.capeLean2 = Math.clamp((float) (dX * cosYaw - dZ * sinYaw) * 100.0F, -20.0F, 20.0F);
    }

    @Override
    protected void scale(SoldierRenderState state, PoseStack poseStack) {
        float scale = state.isLarge ? SCALE_LARGE : SCALE;
        poseStack.scale(scale, scale, scale);

        poseStack.translate(0.0F, EntityModel.MODEL_Y_OFFSET, 0.0F);
        state.originalLightCoords = state.lightCoords;
        this.renderHooks.values().forEach(hooks -> hooks.forEach(hook -> hook.renderModelPre(state, poseStack)));
        poseStack.translate(0.0F, -EntityModel.MODEL_Y_OFFSET, 0.0F);
    }

    @Override
    protected int getModelTint(SoldierRenderState state) {
        return state.bodyColor;
    }

    @Override
    @Nullable
    protected RenderType getRenderType(SoldierRenderState state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing) {
        if( isBodyVisible && state.translucentBody ) {
            return RenderTypes.entityTranslucent(this.getTextureLocation(state));
        }

        return super.getRenderType(state, isBodyVisible, forceTransparent, appearGlowing);
    }

    @Override
    public Identifier getTextureLocation(SoldierRenderState state) {
        return state.texture;
    }

    @Override
    public boolean addRenderHook(ISoldierRenderHook renderer) {
        return renderer != null && this.renderHooks.computeIfAbsent(renderer.getPriority(), key -> new ArrayList<>()).add(renderer);
    }

    @Override
    public boolean addRenderLayer(RenderLayer<SoldierRenderState, HumanoidModel<SoldierRenderState>> layer) {
        return this.addLayer(layer);
    }

    @Override
    public HumanoidModel<SoldierRenderState> createSoldierModel(ModelLayerLocation layer) {
        return new ModelClaySoldier(this.context.bakeLayer(layer));
    }

    @Override
    public WornItem createWornItem(Supplier<ItemStack> stack) {
        return new WornItem(this.itemModelResolver, stack);
    }

    @Override
    public EntityModelSet getModelSet() {
        return this.context.getModelSet();
    }

    /** The first layer, which is rendered directly after the body. */
    private class PostRenderHooks
            extends RenderLayer<SoldierRenderState, HumanoidModel<SoldierRenderState>>
    {
        PostRenderHooks() {
            super(RenderClaySoldier.this);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, SoldierRenderState state, float yRot, float xRot) {
            state.lightCoords = state.originalLightCoords;
            RenderClaySoldier.this.renderHooks.values().forEach(hooks -> hooks.forEach(hook -> hook.renderModelPost(state, poseStack, collector)));
        }
    }
}
