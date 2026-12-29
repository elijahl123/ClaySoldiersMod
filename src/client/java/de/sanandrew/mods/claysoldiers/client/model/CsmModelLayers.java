/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.model;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Definitions of all entity models and of the accessories worn by soldiers.
 * Accessories are attached to the parts of a soldier model, so they are animated like the soldier who wears them.
 */
public final class CsmModelLayers
{
    public static final ModelLayerLocation CLAY_SOLDIER = main("clay_soldier");
    public static final ModelLayerLocation SOLDIER_CHARGE = layer("clay_soldier", "charge");
    public static final ModelLayerLocation SOLDIER_GUNPOWDER = layer("clay_soldier", "gunpowder");
    public static final ModelLayerLocation SOLDIER_GOLD_HOODIE = layer("clay_soldier", "gold_hoodie");
    public static final ModelLayerLocation SOLDIER_CROWN = layer("clay_soldier", "crown");
    public static final ModelLayerLocation SOLDIER_GOGGLES = layer("clay_soldier", "goggles");
    public static final ModelLayerLocation SOLDIER_LEATHER_ARMOR = layer("clay_soldier", "leather_armor");
    public static final ModelLayerLocation SOLDIER_WOOL_PADDING = layer("clay_soldier", "wool_padding");
    public static final ModelLayerLocation SOLDIER_LILY_PANTS = layer("clay_soldier", "lily_pants");
    public static final ModelLayerLocation SOLDIER_CAPE = layer("clay_soldier", "cape");
    public static final ModelLayerLocation MOUNT_HORSE = main("mount_horse");
    public static final ModelLayerLocation MOUNT_PEGASUS = main("mount_pegasus");
    public static final ModelLayerLocation MOUNT_TURTLE = main("mount_turtle");
    public static final ModelLayerLocation MOUNT_BUNNY = main("mount_bunny");
    public static final ModelLayerLocation MOUNT_GECKO = main("mount_gecko");

    private CsmModelLayers() { }

    private static ModelLayerLocation main(String model) {
        return layer(model, "main");
    }

    private static ModelLayerLocation layer(String model, String layer) {
        return new ModelLayerLocation(CsmConstants.id(model), layer);
    }

    public static void register() {
        ModelLayerRegistry.registerModelLayer(CLAY_SOLDIER, () -> createSoldierLayer(0.0F));
        ModelLayerRegistry.registerModelLayer(SOLDIER_CHARGE, () -> createSoldierLayer(0.5F));
        ModelLayerRegistry.registerModelLayer(SOLDIER_GUNPOWDER, () -> createSoldierLayer(0.001F));
        ModelLayerRegistry.registerModelLayer(SOLDIER_GOLD_HOODIE, () -> createSoldierLayer(0.005F));
        ModelLayerRegistry.registerModelLayer(SOLDIER_CROWN, CsmModelLayers::createCrownLayer);
        ModelLayerRegistry.registerModelLayer(SOLDIER_GOGGLES, CsmModelLayers::createGogglesLayer);
        ModelLayerRegistry.registerModelLayer(SOLDIER_LEATHER_ARMOR, CsmModelLayers::createLeatherArmorLayer);
        ModelLayerRegistry.registerModelLayer(SOLDIER_WOOL_PADDING, CsmModelLayers::createWoolPaddingLayer);
        ModelLayerRegistry.registerModelLayer(SOLDIER_LILY_PANTS, CsmModelLayers::createLilyPantsLayer);
        ModelLayerRegistry.registerModelLayer(SOLDIER_CAPE, CsmModelLayers::createCapeLayer);
        ModelLayerRegistry.registerModelLayer(MOUNT_HORSE, CsmModelLayers::createHorseLayer);
        ModelLayerRegistry.registerModelLayer(MOUNT_PEGASUS, CsmModelLayers::createPegasusLayer);
        ModelLayerRegistry.registerModelLayer(MOUNT_TURTLE, CsmModelLayers::createTurtleLayer);
        ModelLayerRegistry.registerModelLayer(MOUNT_BUNNY, CsmModelLayers::createBunnyLayer);
        ModelLayerRegistry.registerModelLayer(MOUNT_GECKO, CsmModelLayers::createGeckoLayer);
    }

    /**
     * Creates the soldier model, which is a small humanoid without a hat layer.
     *
     * @param scale the amount by which each box grows on every side
     */
    public static LayerDefinition createSoldierLayer(float scale) {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(scale), 0.0F);
        mesh.getRoot().getChild("head").addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** Creates a mesh with all the parts of a soldier, but without any boxes. */
    private static MeshDefinition createEmptySoldierMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO)
            .addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
        return mesh;
    }

    private static LayerDefinition createCapeLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("cape", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -1.0F, 10.0F, 16.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 2.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static LayerDefinition createCrownLayer() {
        MeshDefinition mesh = createEmptySoldierMesh();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.ZERO)
            .addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static LayerDefinition createGogglesLayer() {
        MeshDefinition mesh = createEmptySoldierMesh();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.ZERO)
            .addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static LayerDefinition createLeatherArmorLayer() {
        MeshDefinition mesh = createEmptySoldierMesh();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 8.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-3.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.offset(-5.0F, 2.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static LayerDefinition createWoolPaddingLayer() {
        MeshDefinition mesh = createEmptySoldierMesh();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 22).addBox(-4.0F, 7.0F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.49F)), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 18).addBox(-1.0F, 1.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.49F)), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 18).mirror().addBox(-3.0F, 1.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.49F)), PartPose.offset(-5.0F, 2.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static LayerDefinition createLilyPantsLayer() {
        MeshDefinition mesh = createEmptySoldierMesh();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 0).addBox(-4.0F, 10.0F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-1.9F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static MeshDefinition createHorseMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, 8.25F, -7.75F));
        head.addOrReplaceChild("ear1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.25F, -0.8F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.ZERO);
        head.addOrReplaceChild("ear2", CubeListBuilder.create().texOffs(0, 0).addBox(0.25F, -0.8F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 8).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 4.0F, 8.0F), PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(12, 0).addBox(-1.0F, 0.0F, -6.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.4F)), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, -0.6F, 0.0F, 0.0F));
        neck.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(28, 0).addBox(-1.0F, -1.1F, -6.0F, 2.0F, 1.0F, 6.0F), PartPose.ZERO);
        root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(24, 10).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offset(-1.0F, 15.75F, -2.75F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(24, 10).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offset(1.0F, 15.75F, -2.75F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(24, 10).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offset(-1.0F, 15.75F, 2.75F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(24, 10).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offset(1.0F, 15.75F, 2.75F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(36, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offset(0.0F, 12.0F, 3.75F));
        return mesh;
    }

    private static LayerDefinition createHorseLayer() {
        return LayerDefinition.create(createHorseMesh(), 64, 32);
    }

    private static LayerDefinition createPegasusLayer() {
        MeshDefinition mesh = createHorseMesh();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 22).addBox(-13.5F, 0.25F, -2.25F, 13.0F, 1.0F, 5.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 12.25F, 0.0F));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(0.5F, 0.25F, -2.25F, 13.0F, 1.0F, 5.0F, new CubeDeformation(0.15F)), PartPose.offset(0.0F, 12.25F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static LayerDefinition createTurtleLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, 21.0F, -5.0F));
        PartDefinition shellMain = root.addOrReplaceChild("shell_main", CubeListBuilder.create().texOffs(8, 0).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, 20.0F, -3.0F));
        shellMain.addOrReplaceChild("shell_top", CubeListBuilder.create().texOffs(8, 9).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.2F)), PartPose.ZERO);
        root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 4).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(-2.0F, 22.0F, -3.0F, 0.0F, 0.0F, 1.003822F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 4).mirror().addBox(0.0F, 0.0F, -1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(2.0F, 22.0F, -3.0F, 0.0F, 0.0F, -1.003822F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(4, 4).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(-2.0F, 22.0F, 0.0F, 0.0F, 0.0F, 1.003822F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(4, 4).mirror().addBox(0.0F, 0.0F, 0.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(2.0F, 22.0F, 0.0F, 0.0F, 0.0F, -1.003822F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static LayerDefinition createBunnyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, 21.5F, -1.0F));
        root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 9).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offset(-0.5F, 23.0F, 1.0F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 9).mirror().addBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offset(0.5F, 23.0F, 1.0F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(0, 9).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offset(-0.5F, 23.0F, 0.0F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(0, 9).mirror().addBox(0.0F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offset(0.5F, 23.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 4).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 21.5F, 1.0F, 1.5707963F, 0.0F, 0.0F));
        head.addOrReplaceChild("ear1", CubeListBuilder.create().texOffs(8, 0).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 0.5F, -0.5F, 0.0F, 0.0F, -0.3926991F));
        head.addOrReplaceChild("ear2", CubeListBuilder.create().texOffs(8, 0).mirror().addBox(-0.5F, -4.0F, -1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 0.5F, -0.5F, 0.0F, 0.0F, 0.3926991F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(4, 9).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 21.5F, 2.0F, 1.747395F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static LayerDefinition createGeckoLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, 21.0F, -4.0F));
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(0, 8).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(8, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 1.0F, 7.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, 22.0F, -2.0F));
        root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 3).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(-1.0F, 22.0F, -2.0F, 0.0F, -0.2617994F, 1.2566371F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 3).mirror().addBox(0.0F, 0.0F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(1.0F, 22.0F, -2.0F, 0.0F, 0.2617994F, -1.2566371F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(4, 3).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(-1.0F, 22.0F, 2.0F, 0.0F, 0.2617994F, 1.2566371F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(4, 3).mirror().addBox(0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(1.0F, 22.0F, 2.0F, 0.0F, -0.2617994F, -1.2566371F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 21.5F, 3.0F, 1.4959965F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
