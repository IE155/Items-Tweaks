package io.qzz.iie.events.item;

import io.qzz.iie.network.DetachEnderEyeTetherPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Maintains the one active ender-eye tether for each player. */
public final class EnderEyeFishingRodTetherEvent {
    private static final double NAVIGATION_STEP = 5.5D;
    private static final double MAX_HORIZONTAL_CATCH_UP_SPEED = 0.25D;
    private static final double MAX_VERTICAL_CATCH_UP_SPEED = 0.45D;
    private static final double STRONGHOLD_ARRIVAL_HORIZONTAL_DISTANCE = 3.0D;
    private static final double MIN_FLIGHT_Y = 101.0D;
    private static final double TERRAIN_CLEARANCE = 4.0D;
    private static final Map<UUID, Tether> ACTIVE_TETHERS = new HashMap<>();

    private EnderEyeFishingRodTetherEvent() {
    }

    public static void registerEvents() {
        PayloadTypeRegistry.playC2S().register(DetachEnderEyeTetherPayload.ID, DetachEnderEyeTetherPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
                DetachEnderEyeTetherPayload.ID,
                (payload, context) -> detach(context.player())
        );
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> detach(handler.player));
        ServerTickEvents.END_WORLD_TICK.register(EnderEyeFishingRodTetherEvent::pullTetheredPlayers);
    }

    public static void attach(
            ServerPlayerEntity player,
            EyeOfEnderEntity eye,
            ServerWorld world,
            BlockPos strongholdPos
    ) {
        Tether previous = ACTIVE_TETHERS.put(player.getUuid(), new Tether(world, eye.getUuid(), strongholdPos));
        if (previous != null && previous.world() == world) {
            Entity previousEye = world.getEntity(previous.eyeUuid());
            if (previousEye instanceof EyeOfEnderEntity) {
                previousEye.discard();
            }
        }
    }

    private static void pullTetheredPlayers(ServerWorld world) {
        for (Iterator<Map.Entry<UUID, Tether>> iterator = ACTIVE_TETHERS.entrySet().iterator(); iterator.hasNext(); ) {
            Map.Entry<UUID, Tether> entry = iterator.next();
            Tether tether = entry.getValue();
            if (tether.world() != world) {
                continue;
            }

            Entity eyeEntity = world.getEntity(tether.eyeUuid());
            Entity playerEntity = world.getEntity(entry.getKey());
            if (!(eyeEntity instanceof EyeOfEnderEntity eye) || eye.isRemoved()
                    || !(playerEntity instanceof ServerPlayerEntity player) || player.isRemoved()) {
                iterator.remove();
                continue;
            }

            BlockPos strongholdPos = tether.strongholdPos();
            if (eye.getEntityPos().squaredDistanceTo(strongholdPos.getX() + 0.5D, eye.getY(), strongholdPos.getZ() + 0.5D)
                    <= STRONGHOLD_ARRIVAL_HORIZONTAL_DISTANCE * STRONGHOLD_ARRIVAL_HORIZONTAL_DISTANCE) {
                finishTether(world, eye);
                iterator.remove();
                continue;
            }

            navigateEyeTowardStronghold(world, eye, strongholdPos);
            pullPlayerTowardEye(player, eye);
        }
    }

    /**
     * EyeOfEnderEntity only flies for 80 ticks after one target assignment. By assigning a new
     * short waypoint each tick, it keeps the normal eye movement while navigating until arrival.
     */
    private static void navigateEyeTowardStronghold(ServerWorld world, EyeOfEnderEntity eye, BlockPos stronghold) {
        Vec3d currentPos = eye.getEntityPos();
        Vec3d horizontalOffset = new Vec3d(stronghold.getX() + 0.5D - currentPos.x, 0.0D, stronghold.getZ() + 0.5D - currentPos.z);
        double horizontalDistance = horizontalOffset.horizontalLength();
        Vec3d horizontalStep = horizontalOffset.normalize().multiply(Math.min(NAVIGATION_STEP, horizontalDistance));
        double waypointX = currentPos.x + horizontalStep.x;
        double waypointZ = currentPos.z + horizontalStep.z;
        double waypointY = getSafeFlightY(world, currentPos.x, currentPos.z, waypointX, waypointZ);
        Vec3d waypoint = new Vec3d(waypointX, waypointY, waypointZ);
        eye.initTargetPos(waypoint);
    }

    /** Samples each navigation segment so the eye stays above both Y=100 and intervening terrain. */
    private static double getSafeFlightY(
            ServerWorld world,
            double startX,
            double startZ,
            double endX,
            double endZ
    ) {
        double highestTerrainY = MIN_FLIGHT_Y - TERRAIN_CLEARANCE;
        for (int step = 0; step <= 6; step++) {
            double progress = step / 6.0D;
            int x = (int) Math.floor(startX + (endX - startX) * progress);
            int z = (int) Math.floor(startZ + (endZ - startZ) * progress);
            highestTerrainY = Math.max(
                    highestTerrainY,
                    world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z)
            );
        }
        return Math.max(MIN_FLIGHT_Y, highestTerrainY + TERRAIN_CLEARANCE);
    }

    private static void finishTether(ServerWorld world, EyeOfEnderEntity eye) {
        // End the special eye before its vanilla expiry logic and always return the eye item.
        world.spawnEntity(new ItemEntity(world, eye.getX(), eye.getY(), eye.getZ(), eye.getStack().copy()));
        eye.discard();
    }

    private static void pullPlayerTowardEye(ServerPlayerEntity player, EyeOfEnderEntity eye) {
        Entity carrier = player.getVehicle();
        if (carrier == null) {
            carrier = player;
        }

        Vec3d eyeCenter = eye.getBoundingBox().getCenter();
        Vec3d carrierCenter = carrier.getBoundingBox().getCenter();
        Vec3d positionGap = eyeCenter.subtract(carrierCenter);
        Vec3d eyeVelocity = eye.getVelocity();

        // The carrier inherits the eye's exact flight velocity. Small corrective terms close any initial gap.
        double correctionX = clamp(positionGap.x * 0.04D, -MAX_HORIZONTAL_CATCH_UP_SPEED, MAX_HORIZONTAL_CATCH_UP_SPEED);
        double correctionZ = clamp(positionGap.z * 0.04D, -MAX_HORIZONTAL_CATCH_UP_SPEED, MAX_HORIZONTAL_CATCH_UP_SPEED);
        // Add a gravity offset so the player/vehicle neither sinks nor falls behind the high-flight eye.
        double correctionY = clamp(positionGap.y * 0.05D, -0.20D, MAX_VERTICAL_CATCH_UP_SPEED) + 0.08D;
        Vec3d synchronizedVelocity = new Vec3d(
                eyeVelocity.x + correctionX,
                eyeVelocity.y + correctionY,
                eyeVelocity.z + correctionZ
        );

        carrier.addVelocity(synchronizedVelocity.subtract(carrier.getVelocity()));
        // Explicitly synchronize to the riding player; their own entity is not always tracked client-side.
        player.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(carrier));
    }

    private static void detach(ServerPlayerEntity player) {
        Tether tether = ACTIVE_TETHERS.remove(player.getUuid());
        if (tether == null) {
            return;
        }

        Entity eye = tether.world().getEntity(tether.eyeUuid());
        if (eye instanceof EyeOfEnderEntity) {
            eye.discard();
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private record Tether(ServerWorld world, UUID eyeUuid, BlockPos strongholdPos) {
    }
}
