package com.rinkynooble.lathe.block;

import com.rinkynooble.lathe.Material;
import com.rinkynooble.lathe.Octants;
import com.rinkynooble.lathe.Placement;
import com.rinkynooble.lathe.Shape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * Elbows: three eighths in an L, lying in one half of the block. {@code eighth} is the bend, the eighth both arms
 * share; {@code split} says which half the L lies in (the one holding the bend): {@code ud} lies flat (the top step
 * of an inner stair, or two beams meeting at a corner), {@code ew} and {@code ns} stand up (a pole with a foot, or
 * a beam turning down into a pole). 8 bends by 3 splits, 24 states, all valid and all different.
 */
public class LatheElbowBlock extends LathePieceBlock {
    public static final EnumProperty<Eighth> EIGHTH = EnumProperty.create("eighth", Eighth.class);
    public static final EnumProperty<ElbowSplit> SPLIT = EnumProperty.create("split", ElbowSplit.class);

    /** For each of the 256 masks, the elbow state's {@code eighth * 3 + split}, or -1 when it isn't an elbow. */
    private static final int[] BY_MASK = new int[256];

    static {
        Arrays.fill(BY_MASK, -1);
        for (Eighth eighth : Eighth.values()) {
            for (ElbowSplit split : ElbowSplit.values()) BY_MASK[mask(eighth, split)] = eighth.ordinal() * 3 + split.ordinal();
        }
    }

    public LatheElbowBlock(Material material) {
        super(material, Shape.ELBOW);
        registerDefaultState(stateDefinition.any().setValue(EIGHTH, Eighth.BOTTOM_NORTH_WEST).setValue(SPLIT, ElbowSplit.NS)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EIGHTH, SPLIT, WATERLOGGED);
    }

    /** The half holding the bend, without the eighth across that half from the bend. */
    public static int mask(Eighth bend, ElbowSplit split) {
        int across = bend.index();
        for (Direction.Axis axis : Direction.Axis.values()) {
            if (axis != split.axis) across ^= Octants.flip(axis);
        }
        return Octants.half(bend.side(split.axis)) & ~(1 << across);
    }

    public static int mask(BlockState state) {
        return mask(state.getValue(EIGHTH), state.getValue(SPLIT));
    }

    @Override
    protected int pieceMask(BlockState state) {
        return mask(state);
    }

    /** The elbow with exactly these eighths, or null when they aren't one of the 24. */
    @Nullable
    public BlockState byMask(int mask) {
        if (mask < 0 || mask > 255 || BY_MASK[mask] < 0) return null;
        int index = BY_MASK[mask];
        return defaultBlockState().setValue(EIGHTH, Eighth.values()[index / 3]).setValue(SPLIT, ElbowSplit.values()[index % 3]);
    }

    /**
     * Not sneaking, the elbow the neighbours call for: where their partial faces overlap, else everything they cover
     * together (two beams meeting at a corner, a pole meeting a beam). Otherwise, and always when sneaking, by aim
     * (see {@link Placement#elbowByAim}).
     */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = null;
        if (!context.isSecondaryUseActive()) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            state = byMask(Placement.fitFromNeighbours(level, pos, false));
            if (state == null) state = byMask(Placement.fitFromNeighbours(level, pos, true));
        }
        if (state == null) state = byMask(Placement.elbowByAim(context.getClickedFace(), local(context)));
        return state.setValue(WATERLOGGED, inWater(context));
    }

    /** Turns the bend; a quarter turn swaps which horizontal axis a standing elbow's half is split along. */
    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState state, Rotation rotation) {
        ElbowSplit split = state.getValue(SPLIT);
        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) {
            if (split == ElbowSplit.EW) split = ElbowSplit.NS;
            else if (split == ElbowSplit.NS) split = ElbowSplit.EW;
        }
        return state.setValue(EIGHTH, state.getValue(EIGHTH).rotate(rotation)).setValue(SPLIT, split);
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(EIGHTH, state.getValue(EIGHTH).mirror(mirror));
    }
}
