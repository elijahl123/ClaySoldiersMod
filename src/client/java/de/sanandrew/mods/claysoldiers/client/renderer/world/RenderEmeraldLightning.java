/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.world;

import de.sanandrew.mods.claysoldiers.client.eventhandler.ClientEventHandler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders the tiny lightning bolts that appear where an emerald projectile hits.
 */
public final class RenderEmeraldLightning
{
    public static final RenderEmeraldLightning INSTANCE = new RenderEmeraldLightning();

    private static final int MAX_TICKS_VISIBLE = 10;
    private static final float SCALE = 0.01F;
    private static final float LUMINANCE = 0.5F;
    private static final int SEGMENTS = 8;

    private final List<Bolt> bolts = new ArrayList<>();

    private RenderEmeraldLightning() { }

    public void add(ClientLevel level, Vec3 pos, int color) {
        this.bolts.add(new Bolt(level, pos, color, level.getRandom().nextLong(), ClientEventHandler.ticksInGame + MAX_TICKS_VISIBLE));
    }

    public void submit(LevelSubmitContext context) {
        if( this.bolts.isEmpty() ) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        this.bolts.removeIf(bolt -> bolt.endTick <= ClientEventHandler.ticksInGame || bolt.level != minecraft.level);

        float partialTicks = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 camera = context.levelState().cameraRenderState.pos;
        PoseStack poseStack = context.poseStack();
        for( Bolt bolt : this.bolts ) {
            float alpha = Math.clamp((bolt.endTick - ClientEventHandler.ticksInGame - partialTicks) / MAX_TICKS_VISIBLE, 0.0F, 1.0F);
            int color = ARGB.color(alpha, ARGB.scaleRGB(bolt.color, LUMINANCE));

            poseStack.pushPose();
            poseStack.translate(bolt.pos.x - camera.x, bolt.pos.y - camera.y, bolt.pos.z - camera.z);
            poseStack.scale(SCALE, SCALE, SCALE);
            context.submitNodeCollector().submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> renderBolt(pose, buffer, bolt.seed, color));
            poseStack.popPose();
        }
    }

    private static void renderBolt(PoseStack.Pose pose, VertexConsumer buffer, long seed, int color) {
        float[] xPos = new float[SEGMENTS];
        float[] zPos = new float[SEGMENTS];
        float maxX = 0.0F;
        float maxZ = 0.0F;

        RandomSource random = RandomSource.createThreadLocalInstance(seed);
        for( int i = SEGMENTS - 1; i >= 0; i-- ) {
            xPos[i] = maxX;
            zPos[i] = maxZ;
            maxX += random.nextInt(11) - 5;
            maxZ += random.nextInt(11) - 5;
        }

        for( int layer = 0; layer < 4; layer++ ) {
            random = RandomSource.createThreadLocalInstance(seed);
            for( int branch = 0; branch < 3; branch++ ) {
                boolean isTrunk = branch == 0;
                int minSegment = random.nextInt(SEGMENTS - 1);
                float x = xPos[SEGMENTS - 1] - maxX;
                float z = zPos[SEGMENTS - 1] - maxZ;

                for( int segment = SEGMENTS - 1; segment >= minSegment; segment-- ) {
                    float topX = x;
                    float topZ = z;
                    int spread = isTrunk ? 5 : 15;
                    x += random.nextInt(spread * 2 + 1) - spread;
                    z += random.nextInt(spread * 2 + 1) - spread;

                    float topRadius = 0.1F + layer * 0.2F;
                    float bottomRadius = topRadius;
                    if( isTrunk ) {
                        topRadius *= segment * 0.1F + 1.0F;
                        bottomRadius *= (segment - 1) * 0.1F + 1.0F;
                    }

                    renderSide(pose, buffer, color, segment, x, z, bottomRadius, topX, topZ, topRadius, -1, -1, 1, -1);
                    renderSide(pose, buffer, color, segment, x, z, bottomRadius, topX, topZ, topRadius, 1, -1, 1, 1);
                    renderSide(pose, buffer, color, segment, x, z, bottomRadius, topX, topZ, topRadius, 1, 1, -1, 1);
                    renderSide(pose, buffer, color, segment, x, z, bottomRadius, topX, topZ, topRadius, -1, 1, -1, -1);
                }
            }
        }
    }

    private static void renderSide(PoseStack.Pose pose, VertexConsumer buffer, int color, int segment, float bottomX, float bottomZ, float bottomRadius,
                                   float topX, float topZ, float topRadius, int x1, int z1, int x2, int z2)
    {
        float bottomY = segment * 16.0F;
        float topY = bottomY + 16.0F;

        buffer.addVertex(pose, bottomX + bottomRadius * x1, bottomY, bottomZ + bottomRadius * z1).setColor(color);
        buffer.addVertex(pose, topX + topRadius * x1, topY, topZ + topRadius * z1).setColor(color);
        buffer.addVertex(pose, topX + topRadius * x2, topY, topZ + topRadius * z2).setColor(color);
        buffer.addVertex(pose, bottomX + bottomRadius * x2, bottomY, bottomZ + bottomRadius * z2).setColor(color);
    }

    private record Bolt(ClientLevel level, Vec3 pos, int color, long seed, int endTick) { }
}
