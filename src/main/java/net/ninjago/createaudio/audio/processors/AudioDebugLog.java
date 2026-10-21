package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.AudioProcessor;

import java.util.Arrays;

public class AudioDebugLog extends AudioProcessor {
    public AudioDebugLog(AudioEngine engine) {
        super("logger", engine.allocateUID());
    }

    @Override
    public float[][] process(long currentFrame, float[][] inputFrames) {
        CreateAudio.LOGGER.info("{} - {}", getID(), Arrays.toString(inputFrames[0]));
        return new float[0][0];
    }

    @Override
    public String[] getInputLabels() {
        return new String[] {"in"};
    }

    @Override
    public String[] getOutputLabels() {
        return new String[0];
    }
}
