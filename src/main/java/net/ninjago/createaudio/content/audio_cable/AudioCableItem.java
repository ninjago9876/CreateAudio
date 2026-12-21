package net.ninjago.createaudio.content.audio_cable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.ninjago.createaudio.foundation.AudioPortID;
import net.ninjago.createaudio.foundation.IAudioObject;
import org.jetbrains.annotations.NotNull;

public class AudioCableItem extends Item {
    public AudioCableItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel level && !context.getLevel().isClientSide()) {
            BlockPos pos = context.getClickedPos();

            BlockEntity bottomBlockEntity = level.getBlockEntity(pos);
            if (bottomBlockEntity == null) return super.useOn(context);
            if (!(bottomBlockEntity instanceof IAudioObject sourceAudioObject)) return super.useOn(context);

            BlockEntity topBlockEntity = level.getBlockEntity(pos.above());
            if (topBlockEntity == null) return super.useOn(context);
            if (!(topBlockEntity instanceof IAudioObject targetAudioObject)) return super.useOn(context);

            sourceAudioObject.getAudioComponent().connectTo(
                    new AudioPortID.OutputPortID(targetAudioObject.getNetworkUUID(), 0), 0
            );
        }
        return super.useOn(context);
    }
}
