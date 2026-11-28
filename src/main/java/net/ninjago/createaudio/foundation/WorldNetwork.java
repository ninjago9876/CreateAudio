package net.ninjago.createaudio.foundation;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;

public class WorldNetwork {


    @Nullable
    public static IAudioObject getAudioObject(IAudioObject.ID id, MinecraftServer server) {
        if (id instanceof IAudioObject.ID.BlockEntityID(
                net.minecraft.core.BlockPos blockPos,
                net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension
        )) {
            ServerLevel level = server.getLevel(dimension);
            if (level == null) return null;

            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (blockEntity == null) return null;
            if (blockEntity instanceof IAudioObject audioObject) {
                return audioObject;
            }
        }
        return null;
    }

    public static boolean isPortValid(IAudioObject.WorldInputPortID inputPortID, MinecraftServer server) {
        if (inputPortID == null) return false;
        if (inputPortID.inputPortIndex() < 0) return false;

        if (inputPortID.audioObjectID() == null) return false;

        IAudioObject audioObject = getAudioObject(inputPortID.audioObjectID(), server);
        if (audioObject == null) return false;

        if (inputPortID.inputPortIndex() >= audioObject.getInputPorts().length) return false;

        IAudioObject.WorldInputPort inputPort = audioObject.getInputPorts()[inputPortID.inputPortIndex()];
        return inputPort != null;
    }

    public static boolean isPortValid(IAudioObject.WorldOutputPortID outputPortID, MinecraftServer server) {
        if (outputPortID == null) return false;
        if (outputPortID.outputPortIndex() < 0) return false;

        if (outputPortID.audioObjectID() == null) return false;

        IAudioObject audioObject = getAudioObject(outputPortID.audioObjectID(), server);
        if (audioObject == null) return false;

        if (outputPortID.outputPortIndex() >= audioObject.getOutputPorts().length) return false;

        IAudioObject.WorldOutputPort outputPort = audioObject.getOutputPorts()[outputPortID.outputPortIndex()];
        return outputPort != null;
    }


}
