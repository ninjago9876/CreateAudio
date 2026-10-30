package net.ninjago.createaudio.content.test;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.ninjago.createaudio.registry.CABlockEntityTypes;

public class TestBlock extends Block implements IBE<TestBlockEntity> {
    public TestBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<TestBlockEntity> getBlockEntityClass() {
        return TestBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TestBlockEntity> getBlockEntityType() {
        return CABlockEntityTypes.TEST.get();
    }
}
