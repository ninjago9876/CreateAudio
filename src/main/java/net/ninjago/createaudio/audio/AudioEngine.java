package net.ninjago.createaudio.audio;

import java.util.*;

public class AudioEngine implements Runnable {
    private final Thread thread;
    private volatile boolean running = true;

    public static final int SAMPLE_RATE = 48_000;
    public static final int FRAME_SIZE = 960;
    public static final long FRAME_TIME_NS = (long)(1000_000_000 * (long)FRAME_SIZE / 48_000.0);

    public record OutputPortID(String processorID, int outputPortIndex) { }
    public record InputPortID(String processorID, int inputPortIndex) { }
    long uidCounter = 0;

    private Map<String, AudioProcessor> processors = new HashMap<>();

    // output -> input mapping between loaded processors
    private Map<InputPortID, OutputPortID> processorLinks = new HashMap<>();

    // Topological ordering, rebuilt after each graph mutation.
    private final List<String> topologicalOrder = new ArrayList<>();

    // ProcessorOutputBuffer ensures that frames are never reinitialized
    //  to keep the processorInputs mapping valid between frames
    private Map<String, ProcessorOutputBuffer> processorOutputBuffers = new HashMap<>();
    // References to processor output frames, reorganized as inputs according to processorLinks
    private Map<String, ProcessorInputMap> processorInputBufferMap = new HashMap<>();

    public AudioEngine() {
        thread = new Thread(this);
    }

    protected void processFrame(long currentFrame) {
        for (String processorId : topologicalOrder) {
            AudioProcessor processor = processors.getOrDefault(processorId, null);
            assert processor != null;

            // Mutate the output buffers directly.
            // Due to this immediate mutation (as opposed to a cache), the processing order must be a valid
            //  topological ordering of the dependency graph.
            // This also fundamentally prohibits cyclical dependencies so delay buffers must be
            //  explicitly added to the processing graph for feedback.
            processor.process(currentFrame,
                    processorInputBufferMap.get(processorId),
                    processorOutputBuffers.get(processorId)
            );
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

    public void addProcessor(AudioProcessor processor) {
        processors.put(processor.getID(), processor);

        // Adding a new node doesn't need to rebuild the topological order since it has no connections by default
        // Therefore, since the ordering is invariant to its position, just queue it to process last.
        topologicalOrder.addLast(processor.getID());

        processorOutputBuffers.put(processor.getID(),
                new ProcessorOutputBuffer(processor.getOutputLabels().length, FRAME_SIZE)
        );

        // Add the new node to the processorInputBufferMap.
        // Since this operation doesn't affect the connections between preexisting nodes,
        //  we are safe to just add a new ProcessorInputMap without rebuilding the whole mapping for every node
        processorInputBufferMap.put(
                processor.getID(),
                new ProcessorInputMap(processor.getInputLabels().length, FRAME_SIZE)
        );
    }

    public void addLink(OutputPortID outputPortID, InputPortID inputPortID) {
        // TODO: Rebuild the topological order
        // Skipped for testing (assume nodes are always created in a topological order)

        processorInputBufferMap.get(inputPortID.processorID)
            .setFrame(inputPortID.inputPortIndex,
                processorOutputBuffers.get(outputPortID.processorID).getFrame(outputPortID.outputPortIndex)
            );
    }
}
