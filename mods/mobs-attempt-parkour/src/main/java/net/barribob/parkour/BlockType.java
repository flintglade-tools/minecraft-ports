package net.barribob.parkour;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** What a mob thinks of standing somewhere. */
public enum BlockType {
    OPEN, BLOCKED, SOLID_OBSTACLE, PASSABLE_OBSTACLE, WALKABLE;

    public static BlockType at(Level level, BlockPos pos) { return at(level, pos, 2); }

    private static BlockType at(Level level, BlockPos pos, int further) {
        BlockState block = level.getBlockState(pos);
        FluidState fluid = block.getFluidState();
        if (block.is(Blocks.SWEET_BERRY_BUSH) || block.is(BlockTags.FIRE) || CampfireBlock.isLitCampfire(block) || fluid.is(FluidTags.WATER)) return PASSABLE_OBSTACLE;
        if (fluid.is(FluidTags.LAVA) || block.is(Blocks.CACTUS) || block.is(Blocks.HONEY_BLOCK) || block.is(Blocks.MAGMA_BLOCK)) return SOLID_OBSTACLE;
        if (block.is(BlockTags.LEAVES) || block.is(BlockTags.FENCES) || block.is(BlockTags.WALLS) || block.getBlock() instanceof DoorBlock
                || block.getBlock() instanceof FenceGateBlock && !block.getValue(FenceGateBlock.OPEN) || !block.isPathfindable(PathComputationType.LAND)) return BLOCKED;
        BlockType below = pos.getY() > level.getMinY() && further > 0 ? at(level, pos.below(), further - 1) : OPEN;
        return switch (below) {
            case BLOCKED -> WALKABLE;
            case WALKABLE -> OPEN;
            default -> PASSABLE_OBSTACLE;
        };
    }
}
