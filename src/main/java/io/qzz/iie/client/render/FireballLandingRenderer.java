package io.qzz.iie.client.render;

import io.qzz.iie.client.config.ClientConfig;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class FireballLandingRenderer {
    private static final double MAX_PREDICTION_DISTANCE = 256.0D;
    private static final Map<Integer, LineSegment> SMALL_FIREBALL_LINES = new HashMap<>();
    private static final Map<Integer, BlockPos> GHAST_FIREBALL_LANDINGS = new HashMap<>();
    private static boolean smallFireballPreviewEnabled = true;
    private static boolean ghastFireballPreviewEnabled = true;
    private static ClientWorld previewWorld;

    private FireballLandingRenderer() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(FireballLandingRenderer::updatePredictions);
        WorldRenderEvents.AFTER_ENTITIES.register(FireballLandingRenderer::renderPredictedLandingPositions);
    }

    public static boolean isSmallFireballPreviewEnabled() {
        return smallFireballPreviewEnabled;
    }

    public static boolean isGhastFireballPreviewEnabled() {
        return ghastFireballPreviewEnabled;
    }

    public static void setSmallFireballPreviewEnabled(boolean enabled) {
        smallFireballPreviewEnabled = enabled;
        if (!enabled) {
            SMALL_FIREBALL_LINES.clear();
        }
        ClientConfig.save();
    }

    public static void setGhastFireballPreviewEnabled(boolean enabled) {
        ghastFireballPreviewEnabled = enabled;
        if (!enabled) {
            GHAST_FIREBALL_LANDINGS.clear();
        }
        ClientConfig.save();
    }

    /**
     * Raycasts and entity queries run once per client tick instead of once per render frame.
     * Rendering at 120 FPS therefore performs no extra world queries compared with 20 FPS.
     */
    private static void updatePredictions(MinecraftClient client) {
        if (client.world != previewWorld) {
            previewWorld = client.world;
            SMALL_FIREBALL_LINES.clear();
            GHAST_FIREBALL_LANDINGS.clear();
        }

        if (client.world == null || client.getCameraEntity() == null) {
            return;
        }

        double renderDistance = client.options.getViewDistance().getValue() * 16.0D;
        float tickProgress = client.getRenderTickCounter().getTickProgress(false);
        Vec3d cameraPos = client.getCameraEntity().getCameraPosVec(tickProgress);
        Box searchBox = new Box(cameraPos, cameraPos).expand(renderDistance);

        if (!smallFireballPreviewEnabled) {
            SMALL_FIREBALL_LINES.clear();
        } else {
            Set<Integer> activeSmallFireballIds = new HashSet<>();
            for (SmallFireballEntity smallFireball : client.world.getEntitiesByClass(
                    SmallFireballEntity.class, searchBox, entity -> true)) {
                int entityId = smallFireball.getId();
                activeSmallFireballIds.add(entityId);
                SMALL_FIREBALL_LINES.computeIfAbsent(
                        entityId,
                        ignored -> createStraightLine(client, smallFireball, tickProgress)
                );
            }
            SMALL_FIREBALL_LINES.keySet().removeIf(id -> !activeSmallFireballIds.contains(id));
        }

        if (!ghastFireballPreviewEnabled) {
            GHAST_FIREBALL_LANDINGS.clear();
        } else {
            Set<Integer> activeGhastFireballIds = new HashSet<>();
            for (FireballEntity fireball : client.world.getEntitiesByClass(FireballEntity.class, searchBox, entity -> true)) {
                int entityId = fireball.getId();
                activeGhastFireballIds.add(entityId);
                BlockPos landingPos = predictLandingPosition(client, fireball, tickProgress);
                if (landingPos != null) {
                    GHAST_FIREBALL_LANDINGS.put(entityId, landingPos);
                } else {
                    GHAST_FIREBALL_LANDINGS.remove(entityId);
                }
            }
            GHAST_FIREBALL_LANDINGS.keySet().removeIf(id -> !activeGhastFireballIds.contains(id));
        }
    }

    private static void renderPredictedLandingPositions(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || context.matrices() == null || context.consumers() == null) {
            return;
        }

        float tickProgress = client.getRenderTickCounter().getTickProgress(true);
        if (client.getCameraEntity() == null) {
            return;
        }
        Vec3d cameraPos = client.getCameraEntity().getCameraPosVec(tickProgress);
        MatrixStack matrices = context.matrices();
        VertexConsumerProvider consumers = context.consumers();

        for (LineSegment line : SMALL_FIREBALL_LINES.values()) {
            renderRedLine(matrices, consumers, cameraPos, line);
        }

        BlockRenderManager blockRenderManager = client.getBlockRenderManager();
        for (BlockPos landingPos : GHAST_FIREBALL_LANDINGS.values()) {
            // 以预测落点为中心，渲染水平 3x3 的红色玻璃区域。
            for (int offsetX = -1; offsetX <= 1; offsetX++) {
                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    matrices.push();
                    matrices.translate(
                            landingPos.getX() + offsetX - cameraPos.x,
                            landingPos.getY() - cameraPos.y,
                            landingPos.getZ() + offsetZ - cameraPos.z
                    );
                    blockRenderManager.renderBlockAsEntity(
                            Blocks.RED_STAINED_GLASS.getDefaultState(),
                            matrices,
                            consumers,
                            LightmapTextureManager.MAX_LIGHT_COORDINATE,
                            OverlayTexture.DEFAULT_UV
                    );
                    matrices.pop();
                }
            }
        }
    }

    private static BlockPos predictLandingPosition(MinecraftClient client, Entity fireball, float tickProgress) {
        Vec3d position = fireball.getLerpedPos(tickProgress);
        Vec3d velocity = fireball.getVelocity();

        // 将火球视为沿当前速度方向做直线运动，直接寻找直线与实体方块的第一次交点。
        if (velocity.lengthSquared() < 1.0E-7D) {
            return null;
        }

        Vec3d end = position.add(velocity.normalize().multiply(MAX_PREDICTION_DISTANCE));
        BlockHitResult hit = client.world.raycast(new RaycastContext(
                position,
                end,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                fireball
        ));

        if (hit.getType() == HitResult.Type.MISS) {
            return null;
        }

        return new BlockPos(
                (int) Math.floor(hit.getPos().x),
                (int) Math.floor(hit.getPos().y),
                (int) Math.floor(hit.getPos().z)
        );
    }

    private static LineSegment createStraightLine(
            MinecraftClient client,
            Entity fireball,
            float tickProgress
    ) {
        Vec3d start = fireball.getLerpedPos(tickProgress);
        Vec3d velocity = fireball.getVelocity();

        if (velocity.lengthSquared() < 1.0E-7D) {
            return null;
        }

        Vec3d end = start.add(velocity.normalize().multiply(MAX_PREDICTION_DISTANCE));
        BlockHitResult hit = client.world.raycast(new RaycastContext(
                start,
                end,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                fireball
        ));

        if (hit.getType() != HitResult.Type.MISS) {
            end = hit.getPos();
        }

        return new LineSegment(start, end);
    }

    private static void renderRedLine(
            MatrixStack matrices,
            VertexConsumerProvider consumers,
            Vec3d cameraPos,
            LineSegment line
    ) {
        VertexConsumer vertexConsumer = consumers.getBuffer(RenderLayers.lines());
        MatrixStack.Entry entry = matrices.peek();

        vertexConsumer.vertex(
                entry,
                (float) (line.start().x - cameraPos.x),
                (float) (line.start().y - cameraPos.y),
                (float) (line.start().z - cameraPos.z)
        ).color(255, 0, 0, 255).normal(entry, 0.0F, 1.0F, 0.0F).lineWidth(2.0F);

        vertexConsumer.vertex(
                entry,
                (float) (line.end().x - cameraPos.x),
                (float) (line.end().y - cameraPos.y),
                (float) (line.end().z - cameraPos.z)
        ).color(255, 0, 0, 255).normal(entry, 0.0F, 1.0F, 0.0F).lineWidth(2.0F);
    }

    private record LineSegment(Vec3d start, Vec3d end) {
    }
}
