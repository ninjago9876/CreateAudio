package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.audio.*;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Supplier;

public class BufferedAudioSupplier extends AudioProcessor {
    public static final int NUM_BUFFER_FRAMES = 10;

    ArrayBlockingQueue<short[]> pcmBuffer = new ArrayBlockingQueue<>(NUM_BUFFER_FRAMES);

    private final LongAdder longWaits = new LongAdder();
    private final LongAdder totalWaitNs = new LongAdder();

    public BufferedAudioSupplier(AudioEngine engine) {
        super("svc_sink", engine);
    }

    @Override
    public void process(long currentFrame, ProcessorInputMap input, ProcessorOutputBuffer output) {
        float[] inputSignal = input.getFrame(0);
        short[] pcm = AudioUtils.floatToPCM(inputSignal);
        if (!pcmBuffer.offer(pcm))
            CreateAudio.LOGGER.warn("Buffer Filled! Frame dropped");
    }

    public Supplier<short[]> getSupplier() {
        return () -> {
            try {
                long start = System.nanoTime();
                short[] frame = pcmBuffer.take();
                long waitNs = System.nanoTime() - start;

                totalWaitNs.add(waitNs);

                if (waitNs > 2_000_000L) {
                    longWaits.increment();
                }

                return frame;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        };
    }

    @Override
    public String[] getInputLabels() {
        return new String[] { "in" };
    }

    @Override
    public String[] getOutputLabels() {
        return new String[0];
    }

    public boolean isPrebuffered() {
        return pcmBuffer.size() >= 3;
    }
}
