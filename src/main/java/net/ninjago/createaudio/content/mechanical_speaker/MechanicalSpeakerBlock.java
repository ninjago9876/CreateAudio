package net.ninjago.createaudio.content.mechanical_speaker;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.ninjago.createaudio.registry.CABlockEntityTypes;
import net.ninjago.createaudio.registry.CAShapes;
import org.jetbrains.annotations.NotNull;

public class MechanicalSpeakerBlock extends DirectionalKineticBlock implements IBE<MechanicalSpeakerBlockEntity>, ICogWheel {
    public MechanicalSpeakerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<MechanicalSpeakerBlockEntity> getBlockEntityClass() {
        return MechanicalSpeakerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalSpeakerBlockEntity> getBlockEntityType() {
        return CABlockEntityTypes.MECHANICAL_SPEAKER.get();
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter worldIn, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return AllShapes.CASING_14PX.get(state.getValue(FACING));
    }

    @Override
    public SpeedLevel getMinimumRequiredSpeedLevel() {
        return SpeedLevel.MEDIUM;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING)
                .getAxis();
    }
}
