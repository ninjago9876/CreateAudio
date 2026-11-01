package net.ninjago.createaudio.content.mechanical_speaker;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.registry.CABlockEntityTypes;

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
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING)
                .getAxis();
    }
}
