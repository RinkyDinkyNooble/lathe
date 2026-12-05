package com.rinkynooble.lathe.block;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

/**
 * Which way the block is split to give the half an elbow lies in, named as the corner's outer kinds are:
 * {@code ud} the bottom or top half (the elbow lies flat), {@code ew} the east or west half, {@code ns} the north or
 * south half (the elbow stands up).
 */
public enum ElbowSplit implements StringRepresentable {
    UD("ud", Direction.Axis.Y),
    EW("ew", Direction.Axis.X),
    NS("ns", Direction.Axis.Z);

    private final String name;
    public final Direction.Axis axis;

    ElbowSplit(String name, Direction.Axis axis) {
        this.name = name;
        this.axis = axis;
    }

    public static ElbowSplit of(Direction.Axis axis) {
        return switch (axis) {
            case X -> EW;
            case Y -> UD;
            case Z -> NS;
        };
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
