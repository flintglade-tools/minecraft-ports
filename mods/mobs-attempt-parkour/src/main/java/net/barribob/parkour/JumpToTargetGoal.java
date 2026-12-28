package net.barribob.parkour;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Jumping AI by Barribob.
 *
 * Finds gaps, water, lava and fire on the way to where the mob is going, and jumps over them.
 * It doesn't plan ahead, so a mob can't work out a series of jumps.
 */
public class JumpToTargetGoal extends Goal {
    private static final double MIN_TARGET_DISTANCE = 1.5, CLEARANCE_ABOVE_HEAD = 1, EDGE_DISTANCE = 2, GRAVITY = 0.1, Y_VELOCITY_SCALE = 1.53, JUMP_NOISE = 0.1, AIR_SPEED = 5;
    private static final int EDGE_POINTS = 16, MAX_TICKS = 40;

    private record Jump(double speed, double up, Vec3 direction, Vec3 edge) {}

    private final Mob mob;
    private final Map<BlockPos, BlockType> seen = new HashMap<>();
    private Jump jump;
    private int ticks;
    private boolean inAir;
    private Path checked;
    private boolean clear;

    public JumpToTargetGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        Path path = mob.getNavigation().getPath();
        if (path == null || !mob.onGround()) return false;
        seen.clear();
        if (mob.getNavigation().isInProgress() && path.canReach() && isClear(path)) return false;
        BlockPos to = mob.getNavigation().getTargetPos();
        if (to == null) return false;
        Vec3 target = Vec3.atBottomCenterOf(to);
        if (target.distanceTo(mob.position()) < MIN_TARGET_DISTANCE) return false;
        jump = findJump(target);
        return jump != null;
    }

    @Override
    public boolean canContinueToUse() { return jump != null; }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void start() {
        ticks = 0;
        inAir = false;
    }

    @Override
    public void stop() { jump = null; }

    @Override
    public void tick() {
        ticks++;
        if (inAir) {
            // keep pressing forward until it lands
            if (ticks > 2 && mob.onGround() || ticks > MAX_TICKS) jump = null;
            else if (!mob.onGround()) {
                Vec3 ahead = mob.position().add(jump.direction.scale(3));
                mob.getMoveControl().setWantedPosition(ahead.x, ahead.y, ahead.z, AIR_SPEED);
            }
        } else if (ticks > MAX_TICKS) {
            mob.getNavigation().stop();
            jump = null;
        } else if (!mob.blockPosition().equals(BlockPos.containing(jump.edge))) {
            mob.getMoveControl().setWantedPosition(jump.edge.x, jump.edge.y, jump.edge.z, 1);
        } else {
            leap();
            mob.getNavigation().stop();
            inAir = true;
            ticks = 0;
        }
    }

    private void leap() {
        double speed = jump.speed * (1 + (mob.getRandom().nextDouble() * 2 - 1) * JUMP_NOISE);
        Vec3 now = mob.getDeltaMovement(), flat = new Vec3(now.x, 0, now.z).add(jump.direction.scale(speed));
        if (flat.length() > speed) flat = flat.normalize().scale(speed);
        mob.setDeltaMovement(flat.x, jump.up > 0 || now.y >= 0.1 ? now.y : now.y + 0.1, flat.z);
        if (jump.up > 0) mob.getJumpControl().jump();
    }

    /** Whether nothing along the path is in the way. Asked once for each path. */
    private boolean isClear(Path path) {
        if (path != checked) {
            checked = path;
            clear = true;
            for (int i = path.getNextNodeIndex(); i < path.getNodeCount() && clear; i++) {
                BlockType type = at(path.getNodePos(i));
                clear = type != BlockType.PASSABLE_OBSTACLE && type != BlockType.SOLID_OBSTACLE;
            }
        }
        return clear;
    }

    /** Looks for an edge up to 45 degrees to either side of where the mob is going. */
    private Jump findJump(Vec3 target) {
        Vec3 way = target.subtract(mob.position()).multiply(1, 0, 1).normalize();
        for (int angle = -45; angle <= 45; angle += 5) {
            Vec3 direction = way.yRot((float) Math.toRadians(angle));
            if (mob.getDeltaMovement().add(direction).lengthSqr() < direction.lengthSqr()) continue;
            Vec3 edge = null;
            BlockType last = at(mob.blockPosition());
            boolean ground = false;
            for (int i = 1; i < EDGE_POINTS; i++) {
                Vec3 point = mob.position().add(direction.scale(EDGE_DISTANCE * i / (EDGE_POINTS - 1)));
                BlockType type = at(BlockPos.containing(point));
                if (last == BlockType.WALKABLE && type == BlockType.WALKABLE) ground = true;
                if (last == BlockType.WALKABLE && type == BlockType.PASSABLE_OBSTACLE && edge == null) edge = point;
                last = type;
            }
            Jump found = edge == null || !ground ? null : measure(edge, direction);
            if (found != null) return found;
        }
        return null;
    }

    /** How fast to jump from just past an edge to the nearest ground this way, if the mob can. */
    private Jump measure(Vec3 edge, Vec3 direction) {
        double up = mob.getAttributeValue(Attributes.JUMP_STRENGTH) * jumpFactor() + mob.getJumpBoostPower(), fastest = mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        int highest = (int) (up * 4), steps = fastest < 0.24 ? 3 : fastest < 0.3 ? 4 : 5;
        for (int sum = 0; sum <= steps; sum++) for (int far = 0; far <= sum; far++) {
            BlockPos column = BlockPos.containing(edge.add(direction.scale(1 + far)));
            BlockPos ground = groundAt(column, sum - far, highest);
            if (ground == null) continue;
            VoxelShape shape = mob.level().getBlockState(ground).getCollisionShape(mob.level(), ground);
            if (shape.isEmpty()) continue;
            Vec3 corner = nearestCorner(edge.subtract(Vec3.atLowerCornerOf(ground)), shape).add(Vec3.atLowerCornerOf(ground));
            Vec3 across = new Vec3(corner.x - edge.x, 0, corner.z - edge.z);
            double length = across.length() - mob.getBbWidth() * 0.5, height = ground.getY() + shape.bounds().getYsize() - edge.y;
            if (!hasClearance(edge, length, direction)) return null;
            for (double effort : new double[] {0, up}) {
                double speed = speedFor(length, height, effort);
                if (speed < fastest) return new Jump(speed, effort, across.normalize(), edge);
            }
            return null;
        }
        return null;
    }

    private double jumpFactor() {
        float in = mob.level().getBlockState(mob.blockPosition()).getBlock().getJumpFactor();
        return in == 1 ? mob.level().getBlockState(BlockPos.containing(mob.getX(), mob.getBoundingBox().minY - 0.5000001, mob.getZ())).getBlock().getJumpFactor() : in;
    }

    private static double speedFor(double length, double height, double up) {
        double v = up * Y_VELOCITY_SCALE, root = Math.sqrt(v * v - 4 * height * GRAVITY), time = (v + root) / (2 * GRAVITY);
        return Double.isNaN(root) || time == 0 ? Double.POSITIVE_INFINITY : length / time;
    }

    /** The first ground from this far below up to as high as the mob jumps. */
    private BlockPos groundAt(BlockPos pos, int below, int highest) {
        for (int y = -below; y <= highest; y++) if (at(pos.above(y)) == BlockType.WALKABLE) return pos.above(y - 1);
        return null;
    }

    private boolean hasClearance(Vec3 edge, double length, Vec3 direction) {
        Vec3 from = edge.add(0, mob.getBbHeight() + CLEARANCE_ABOVE_HEAD, 0);
        return mob.level().clip(new ClipContext(from, from.add(direction.scale(length)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS;
    }

    private static Vec3 nearestCorner(Vec3 from, VoxelShape shape) {
        List<Vec3> corners = new ArrayList<>();
        for (AABB box : shape.toAabbs()) {
            double[] xs = {box.minX, (box.minX + box.maxX) / 2, box.maxX}, zs = {box.minZ, (box.minZ + box.maxZ) / 2, box.maxZ};
            for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) if (x != 1 || z != 1) corners.add(new Vec3(xs[x], box.maxY, zs[z]));
        }
        return Collections.min(corners, Comparator.comparingDouble(from::distanceToSqr));
    }

    /** Nearby places are asked about many times over, so each is looked up once. */
    private BlockType at(BlockPos pos) { return seen.computeIfAbsent(pos.immutable(), p -> BlockType.at(mob.level(), p)); }
}
