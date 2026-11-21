package net.ninjago.createaudio.content.mechanical_record_player;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.ninjago.createaudio.registry.CABlockEntityTypes;

public class MechanicalRecordPlayerBlock extends Block implements IBE<MechanicalRecordPlayerBlockEntity> {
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
}
