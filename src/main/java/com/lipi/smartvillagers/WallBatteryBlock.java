package com.lipi.smartvillagers;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import javax.annotation.Nonnull;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WallBatteryBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<WallBatteryBlock> CODEC = simpleCodec(WallBatteryBlock::new);
    public static final BooleanProperty TOP = BooleanProperty.create("top");

    // 1. SHAPES alineado con los ejes reales de Minecraft (NORTH = -Z, EAST = +X, SOUTH = +Z, WEST = -X)
    private static final Map<Direction, VoxelShape> SHAPES = Map.of(
        Direction.NORTH, Block.box(0, 0, 13, 16, 16, 16),
        Direction.EAST,  Block.box(0, 0, 0, 3, 16, 16),
        Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 3),
        Direction.WEST,  Block.box(13, 0, 0, 16, 16, 16)
    );

    @SuppressWarnings("null")
    public WallBatteryBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(TOP, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    @SuppressWarnings("null")
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TOP);
    }

    // 2. La batería siempre apunta su frente hacia donde estás mirando
    @Override
    public BlockState getStateForPlacement(@Nonnull BlockPlaceContext context) {
        LevelAccessor level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();

        Direction facing = clickedFace.getAxis().isHorizontal()
            ? clickedFace
            : context.getHorizontalDirection().getOpposite();

        boolean hasBatteryBelow = level.getBlockState(pos.below()).is(this);
        return defaultBlockState()
            .setValue(FACING, facing)
            .setValue(TOP, hasBatteryBelow);
    }


    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos
    ) {
        if (direction == Direction.DOWN) {
            return state.setValue(TOP, neighborState.is(this));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.getOrDefault(state.getValue(FACING), SHAPES.get(Direction.NORTH));
    }
}
