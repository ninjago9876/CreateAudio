package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.AudioProcessor;

public class AudioMixer extends AudioProcessor {
    public AudioMixer(AudioEngine engine) {
        super("mixer", engine.allocateUID());
    }

    @Override
    public float[][] process(long currentFrame, float[][] inputFrames) {
        assert inputFrames.length == getInputLabels().length;
        assert inputFrames[0].length == AudioEngine.FRAME_SIZE;
        assert inputFrames[1].length == AudioEngine.FRAME_SIZE;

        float[][] outputFrames = new float[AudioEngine.FRAME_SIZE][1];
        assert outputFrames.length == getOutputLabels().length;

        for (int i = 0; i < AudioEngine.FRAME_SIZE; i++) {
            outputFrames[0][i] = inputFrames[0][i] + inputFrames[1][i];
        }

        return outputFrames;
    }

    @Override
    public String[] getInputLabels() {
        return new String[] {"a", "b"};
    }

    @Override
    public String[] getOutputLabels() {
        return new String[] {"out"};
    }
}
