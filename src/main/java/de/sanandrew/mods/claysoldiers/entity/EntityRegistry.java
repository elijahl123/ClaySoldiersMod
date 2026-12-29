/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityClayHorse;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityClayMount;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityGecko;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityPegasus;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityTurtle;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityWoolBunny;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityClayProjectile;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityProjectileEmerald;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityProjectileFirecharge;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityProjectileGravel;
import de.sanandrew.mods.claysoldiers.entity.projectile.EntityProjectileSnow;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;

public final class EntityRegistry
{
    public static final EntityType<EntityClaySoldier> CLAY_SOLDIER = register("clay_soldier", mob(EntityClaySoldier::new, 0.2F, 0.4F));

    public static final EntityType<EntityProjectileGravel> PROJECTILE_GRAVEL = register("gravel_projectile", projectile(EntityProjectileGravel::new));
    public static final EntityType<EntityProjectileSnow> PROJECTILE_SNOW = register("snow_projectile", projectile(EntityProjectileSnow::new));
    public static final EntityType<EntityProjectileFirecharge> PROJECTILE_FIRECHARGE = register("fire_projectile", projectile(EntityProjectileFirecharge::new));
    public static final EntityType<EntityProjectileEmerald> PROJECTILE_EMERALD = register("emerald_projectile", projectile(EntityProjectileEmerald::new));

    public static final EntityType<EntityClayHorse> MOUNT_HORSE = register("mount_horse", EntityRegistry.<EntityClayHorse>mob(EntityClayHorse::new, 0.35F, 0.5F).passengerAttachments(0.3F));
    public static final EntityType<EntityPegasus> MOUNT_PEGASUS = register("mount_pegasus", EntityRegistry.<EntityPegasus>mob(EntityPegasus::new, 0.35F, 0.5F).passengerAttachments(0.3F));
    public static final EntityType<EntityTurtle> MOUNT_TURTLE = register("mount_turtle", EntityRegistry.<EntityTurtle>mob(EntityTurtle::new, 0.35F, 0.15F).passengerAttachments(0.06F));
    public static final EntityType<EntityWoolBunny> MOUNT_BUNNY = register("mount_bunny", EntityRegistry.<EntityWoolBunny>mob(EntityWoolBunny::new, 0.35F, 0.5F).passengerAttachments(0.0F));
    public static final EntityType<EntityGecko> MOUNT_GECKO = register("mount_gecko", EntityRegistry.<EntityGecko>mob(EntityGecko::new, 0.35F, 0.15F).eyeHeight(0.075F).passengerAttachments(0.06F));

    private EntityRegistry() { }

    private static <T extends Mob> EntityType.Builder<T> mob(EntityType.EntityFactory<T> factory, float width, float height) {
        return EntityType.Builder.of(factory, MobCategory.MISC).sized(width, height).noLootTable().clientTrackingRange(4).updateInterval(1);
    }

    private static <T extends EntityClayProjectile> EntityType.Builder<T> projectile(EntityType.EntityFactory<T> factory) {
        return EntityType.Builder.of(factory, MobCategory.MISC).sized(0.08F, 0.08F).noLootTable().clientTrackingRange(4).updateInterval(1);
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, CsmConstants.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(CLAY_SOLDIER, EntityClaySoldier.createAttributes());
        FabricDefaultAttributeRegistry.register(MOUNT_HORSE, EntityClayMount.createAttributes());
        FabricDefaultAttributeRegistry.register(MOUNT_PEGASUS, EntityClayMount.createAttributes());
        FabricDefaultAttributeRegistry.register(MOUNT_TURTLE, EntityClayMount.createAttributes());
        FabricDefaultAttributeRegistry.register(MOUNT_BUNNY, EntityClayMount.createAttributes());
        FabricDefaultAttributeRegistry.register(MOUNT_GECKO, EntityClayMount.createAttributes());
    }
}
