package net.ninjago.createaudio.audio;

import java.util.Arrays;

public class ProcessorOutputBuffer {
    private final float[][] frames;

    public ProcessorOutputBuffer(int numBuffers, int bufferSize) {
        this.frames = new float[numBuffers][bufferSize];
    }

    public float[] getFrame(int index) {
        return frames[index];
    }

    public void clear() {
        for (float[] frame : frames) {
            Arrays.fill(frame, 0.0f);
        }
    }

    public int length() {
        return frames.length;
    }
}
