package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.audio.*;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Supplier;

public class BufferedAudioSupplier extends AudioProcessor {
    public static final int NUM_BUFFER_FRAMES = 10;

//    final short[][] pcmBuffer = new short[NUM_BUFFER_FRAMES][AudioEngine.FRAME_SIZE];
//    volatile int bufferHead = 0;
    ArrayBlockingQueue<short[]> pcmBuffer = new ArrayBlockingQueue<>(NUM_BUFFER_FRAMES);

    private boolean hasPreviousSample = false;
    private short previousSample;
    private final LongAdder longWaits = new LongAdder();
    private final LongAdder totalWaitNs = new LongAdder();

    public BufferedAudioSupplier(AudioEngine engine) {
        super("svc_sink", engine);
    }

    @Override
    public void process(long currentFrame, ProcessorInputMap input, ProcessorOutputBuffer output) {
        float[] inputSignal = input.getFrame(0);
        short[] pcm = AudioUtils.floatToPCM(inputSignal);

        if (hasPreviousSample && pcm.length > 0) {
            int jump = Math.abs((int) pcm[0] - previousSample);

            if (jump > 10000) {
                CreateAudio.LOGGER.warn(
                        "PCM discontinuity at frame {}: previous={}, current={}, jump={}",
                        currentFrame,
                        previousSample,
                        pcm[0],
                        jump
                );
            }
        }

        if (pcm.length > 0) {
            previousSample = pcm[pcm.length - 1];
            hasPreviousSample = true;
        }

        if (!pcmBuffer.offer(pcm))
            CreateAudio.LOGGER.warn("Buffer Filled! Frame dropped");
//        pcmBuffer.offer(pcm);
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
