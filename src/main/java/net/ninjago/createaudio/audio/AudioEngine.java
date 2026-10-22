package net.ninjago.createaudio.audio;

import java.util.*;
import java.util.stream.Collectors;

public class AudioEngine implements Runnable {
    private final Thread thread;
    private volatile boolean running = true;

    public static final int SAMPLE_RATE = 48_000;
    public static final int FRAME_SIZE = 960;
    public static final long FRAME_TIME_NS = (long)(1000_000_000 * (long)FRAME_SIZE / 48_000.0);

    public record OutputPortID(String processorID, int outputPortIndex) { }
    public record InputPortID(String processorID, int inputPortIndex) { }
    long uidCounter = 0;

    private final Map<String, AudioProcessor> processors = new HashMap<>();

    // output -> input mapping between loaded processors
    private final Map<InputPortID, OutputPortID> processorLinks = new HashMap<>();

    // Topological ordering, rebuilt after each graph mutation.
    private List<String> topologicalOrder = new ArrayList<>();

    // ProcessorOutputBuffer ensures that frames are never reinitialized
    //  to keep the processorInputs mapping valid between frames
    private final Map<String, ProcessorOutputBuffer> processorOutputBuffers = new HashMap<>();
    // References to processor output frames, reorganized as inputs according to processorLinks
    private final Map<String, ProcessorInputMap> processorInputBufferMap = new HashMap<>();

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

    // TODO: Perform graph mutation in separate worker thread and sync make the audio loop swap the graphs when it's safe to do so.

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
            new ProcessorInputMap(processor.getInputLabels().length)
        );
    }

    public void removeProcessor(String processorId) {
        topologicalOrder.remove(processorId);
        processorOutputBuffers.remove(processorId);

        // remove all references to the removed processor's output buffer in the processorInputBufferMap
        processorLinks.entrySet().stream().filter(entry ->
            entry.getValue().processorID.equals(processorId)
        ).forEach((entry -> processorInputBufferMap
                .get(entry.getValue().processorID)
                .setFrame(entry.getValue().outputPortIndex, null)
        ));

        // remove the processor from the processorInputBufferMap
        processorInputBufferMap.remove(processorId);

        // remove all links which point to or from the removed processor
        processorLinks.entrySet().removeIf(link ->
            link.getKey().processorID.equals(processorId) || link.getValue().processorID.equals(processorId)
        );

        processors.remove(processorId);
    }

    public void rebuildProcessingOrder() {
        // Rebuild the processing order by topologically sorting the nodes using Kahn's algorithm
        // Might need to be revisited in the future for optimizations
        List<String> order = new ArrayList<>();
        Map<InputPortID, OutputPortID> newProcessorLinks = new HashMap<>(processorLinks);

        Set<String> s = processors.keySet().stream().filter(processorId ->
            newProcessorLinks.keySet().stream()
            .anyMatch(inputPortID -> !inputPortID.processorID.equals(processorId))
        ).collect(Collectors.toSet());

        s.iterator().forEachRemaining(removedProcessorId -> {
            s.remove(removedProcessorId);

            order.addLast(removedProcessorId);

            newProcessorLinks.entrySet().stream()
                .filter(edge -> edge.getValue().processorID.equals(removedProcessorId))
                .forEach(edge -> {
                    String m = edge.getKey().processorID;
                    newProcessorLinks.remove(edge.getKey());
                    if (newProcessorLinks.keySet().stream()
                            .anyMatch(inputPortID -> !inputPortID.processorID.equals(m))
                    ) { s.add(m); }
                }
            );
        });
        topologicalOrder = order;
    }

    public void addLink(OutputPortID fromOutputPortID, InputPortID toInputPortId) {
        // Since this adds dependencies, the topological ordering needs to be rebuilt.
        // For now, this means recomputing the ordering of every node.
        //  Therefore as the number of processors increases,
        //  a dynamic / online algorithm like Pearce-Kelly or Marchetti-Spaccamela would be preferred.

        // Rebuild the topological order using Kahn's algorithm
        processorInputBufferMap.get(toInputPortId.processorID)
            .setFrame(toInputPortId.inputPortIndex,
                processorOutputBuffers.get(fromOutputPortID.processorID).getFrame(fromOutputPortID.outputPortIndex)
            );

        processorLinks.put(toInputPortId, fromOutputPortID);

        rebuildProcessingOrder();
    }

    public void removeLink(InputPortID toInputPortId) {
        // Since removing an edge from the DAG doesn't affect the validity of some already valid topological ordering
        //  we can just remove the link without rebuilding the topological order.
        processorInputBufferMap.get(toInputPortId.processorID).setFrame(toInputPortId.inputPortIndex, null);
        processorLinks.remove(toInputPortId);
    }
}
