package net.ninjago.createaudio.content.mechanical_record_player;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.ninjago.createaudio.registry.CABlockEntityTypes;
import net.ninjago.createaudio.registry.CAShapes;
import org.jetbrains.annotations.NotNull;

public class MechanicalRecordPlayerBlock extends HorizontalKineticBlock implements IBE<MechanicalRecordPlayerBlockEntity> {
    public MechanicalRecordPlayerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<MechanicalRecordPlayerBlockEntity> getBlockEntityClass() {
        return MechanicalRecordPlayerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalRecordPlayerBlockEntity> getBlockEntityType() {
        return CABlockEntityTypes.MECHANICAL_RECORD_PLAYER.get();
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter worldIn, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return CAShapes.CASING_7PX;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState blockState) {
        return Direction.Axis.Y;
    }
}
