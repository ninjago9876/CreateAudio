package net.ninjago.createaudio.audio;

public class ProcessorInputMap {
    private final float[][] frames;

    private static final float[] SILENT_FRAME = new float[AudioEngine.FRAME_SIZE];

    public ProcessorInputMap(int numBuffers, int bufferSize) {
        this.frames = new float[numBuffers][bufferSize];
    }

    public float[] getFrame(int index) {
        float[] frame = frames[index];
        return frame.length != AudioEngine.FRAME_SIZE ? SILENT_FRAME : frame;
    }

    public void setFrame(int index, float[] frame) {
        assert index >= 0 && index < frame.length;
        frames[index] = frame;
    }

    public int length() {
        return frames.length;
    }
}
