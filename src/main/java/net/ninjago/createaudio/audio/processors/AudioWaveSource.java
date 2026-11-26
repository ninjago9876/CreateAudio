package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.AudioProcessor;
import net.ninjago.createaudio.audio.ProcessorInputMap;
import net.ninjago.createaudio.audio.ProcessorOutputBuffer;

public class AudioWaveSource extends AudioProcessor {
    float frequency = 0;
    float amplitude = 0;

    float targetFrequency;
    float targetAmplitude;

    volatile float frontFrequency;
    volatile float frontAmplitude;

    float phaseAcc = 0;

    public AudioWaveSource(AudioEngine engine, float frequency, float amplitude) {
        super("wave_source", engine);
        frontFrequency = frequency;
        frontAmplitude = amplitude;
    }

    public void setFrequency(float frequency) { frontFrequency = frequency; }
    public void setAmplitude(float amplitude) { frontAmplitude = amplitude; }

    @Override
    public void process(long currentFrame, ProcessorInputMap input, ProcessorOutputBuffer output) {
        targetFrequency = frontFrequency;
        targetAmplitude = frontAmplitude;

        for (int n = 0; n < AudioEngine.FRAME_SIZE; n++) {
            float frameParameter = (float) n / AudioEngine.FRAME_SIZE;
            float interpolatedFrequency = frequency * (1 - frameParameter) + targetFrequency * frameParameter;
            float interpolatedAmplitude = amplitude * (1 - frameParameter) + targetAmplitude * frameParameter;

            float phaseDelta = interpolatedFrequency / AudioEngine.SAMPLE_RATE;
            phaseAcc += phaseDelta;
            phaseAcc %= 1;
            output.getFrame(0)[n] = (float) Math.sin(2 * Math.PI * phaseAcc) * interpolatedAmplitude;
        }

        frequency = targetFrequency;
        amplitude = targetAmplitude;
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
