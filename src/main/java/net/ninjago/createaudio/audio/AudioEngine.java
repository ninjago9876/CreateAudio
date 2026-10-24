package net.ninjago.createaudio.audio;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class AudioEngine implements Runnable {
    private final Thread thread;
    private volatile boolean running = true;

    public static final int SAMPLE_RATE = 48_000;
    public static final int FRAME_SIZE = 480;
    public static final long FRAME_TIME_NS = (long)(1000_000_000 * (long)FRAME_SIZE / 48_000.0);

    private final BooleanSupplier isPaused;

    long uidCounter = 0;

    private ProcessorGraph frontProcessGraph;
    private volatile ProcessorGraph backProcessGraph;

    private volatile boolean graphDirty = false;

    private final ProcessorGraphStructure graph = new ProcessorGraphStructure();

    public AudioEngine(BooleanSupplier isPaused) {
        this.isPaused = isPaused;
        thread = new Thread(this);
    }

    public AudioEngine() {
        this.isPaused = () -> false;
        thread = new Thread(this);
    }

    public void updateGraph() {
        if (!graph.isDirty()) return;
        graph.unDirty();
        backProcessGraph = graph.build();
        graphDirty = true;
    }

    public ProcessorGraphStructure getGraph() { return graph; }

    protected void processFrame(long currentFrame) {
        if (isPaused.getAsBoolean()) return;
        if (frontProcessGraph != null) frontProcessGraph.processFrame(currentFrame);
        if (graphDirty) {
            graphDirty = false;
            frontProcessGraph = backProcessGraph;
        }
    }

    public void start() {
        thread.setName("Audio Process Thread");
        thread.start();
    }

    public void shutdown() {
        running = false;
    }

    @Override
    public void run() {
        long framePosition = 0;
        long startTime = System.nanoTime();

        while (running) {
            framePosition++;
            processFrame(framePosition);
            long waitTimestamp = startTime + framePosition * FRAME_TIME_NS;
            long waitNanos = waitTimestamp - System.nanoTime();
            try {
                if (waitNanos > 0L) {
                    Thread.sleep(waitNanos / 1_000_000L, (int) (waitNanos % 1_000_000));
                }
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public long allocateUID() {
        uidCounter++;
        return uidCounter - 1;
    }
}
