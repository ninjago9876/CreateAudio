package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.AudioProcessor;

public class AudioWaveSource extends AudioProcessor {
    public final long FREQUENCY_HZ;

    public AudioWaveSource(AudioEngine engine, long frequency) {
        super("wave_source", engine.allocateUID());
        FREQUENCY_HZ = frequency;
    }

    @Override
    public float[][] process(long currentFrame, float[][] inputFrames) {
        long nanoSeconds = currentFrame * AudioEngine.FRAME_TIME_NS;
        double seconds = nanoSeconds / 1000_000_000.0;
        float[] frame = new float[AudioEngine.FRAME_SIZE];
        for (int n = 0; n < AudioEngine.FRAME_SIZE; n++) {
            frame[n] = (float) Math.sin((seconds + (double) n / AudioEngine.SAMPLE_RATE) * 2 * Math.PI * FREQUENCY_HZ);
        }
        return new float[][] {frame};
    }

    @Override
    public String[] getInputLabels() {
        return new String[0];
    }

    @Override
    public String[] getOutputLabels() {
        return new String[] {"out"};
    }
}
