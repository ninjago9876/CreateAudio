package net.ninjago.createaudio.registry;

import com.simibubi.create.AllShapes;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CAShapes {
    public static final VoxelShape CASING_7PX = new AllShapes.Builder(Block.box(0, 0, 0, 16, 7, 16)).build();
}
