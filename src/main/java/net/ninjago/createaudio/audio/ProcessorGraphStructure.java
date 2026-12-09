package net.ninjago.createaudio.audio;

import java.util.*;
import java.util.stream.Collectors;

public class ProcessorGraphStructure {
    public interface PortID {
        String processorID();
        int index();
    }
    public record OutputPortID(String processorID, int index) implements PortID { }
    public record InputPortID(String processorID, int index) implements PortID { }

    private volatile boolean dirty;

    private final Map<String, AudioProcessor> processors = new HashMap<>();

    // output -> input mapping between loaded processors
    private final Map<InputPortID, OutputPortID> processorLinks = new HashMap<>();

    // Topological ordering, rebuilt after each graph mutation.
    private List<String> topologicalOrder = new ArrayList<>();

    // --- These buffers are where the actual audio output of each processor will be stored eventually. ---
    // The appearance of audio buffers in this class is not obviously justifiable, however.

    // We can redefine the purpose of this class to also include allocating memory for the processors.
    // This would separate out the problem of redundant allocations which could potentially be dismissed as a root of
    //  premature optimization upon profiling the finished MVP.

    // Therefore, this works perfectly fine for an MVP since there is no experimental evidence which show
    //  performance issues stemming from these redundant memory allocations.
    private final Map<String, ProcessorOutputBuffer> processorOutputBuffers = new HashMap<>();
    private final Map<String, ProcessorInputMap> processorInputBufferMap = new HashMap<>();

    public ProcessorGraph build() {
        return new ProcessorGraph(
                Map.copyOf(processors),
                List.copyOf(topologicalOrder),
                Map.copyOf(processorOutputBuffers),
                Map.copyOf(processorInputBufferMap)
        );
    }

    public boolean isDirty() { return dirty; }
    public void unDirty() { dirty = false; }

    // -- Mutation operations --
    public void addProcessor(AudioProcessor processor) {
        processors.put(processor.getID(), processor);

        // Adding a new node doesn't need to rebuild the topological order since it has no connections by default
        // Therefore, since the ordering is invariant to its position, just queue it to process last.
        topologicalOrder.addLast(processor.getID());

        processorOutputBuffers.put(processor.getID(),
                // Here we allocate a new output buffer which is fine as explained in an above comment.
                new ProcessorOutputBuffer(processor.getOutputLabels().length, AudioEngine.FRAME_SIZE)
        );

        // Add the new node to the processorInputBufferMap.
        // Since this operation doesn't affect the connections between preexisting nodes,
        //  we are safe to just add a new ProcessorInputMap without rebuilding the whole mapping for every node
        processorInputBufferMap.put(
                processor.getID(),
                new ProcessorInputMap(processor.getInputLabels().length)
        );
        dirty = true;
    }

    public void removeProcessor(String processorId) {
        topologicalOrder.remove(processorId);
        processorOutputBuffers.remove(processorId);

        // remove all references to the removed processor's output buffer in the processorInputBufferMap
        processorLinks.entrySet().stream().filter(entry ->
                entry.getValue().processorID.equals(processorId)
        ).forEach((entry -> processorInputBufferMap
                .get(entry.getValue().processorID)
                .setFrame(entry.getValue().index, null)
        ));

        // remove the processor from the processorInputBufferMap
        processorInputBufferMap.remove(processorId);

        // remove all links which point to or from the removed processor
        processorLinks.entrySet().removeIf(link ->
                link.getKey().processorID.equals(processorId) || link.getValue().processorID.equals(processorId)
        );

        processors.remove(processorId);

        dirty = true;
    }

    public void addLink(OutputPortID fromOutputPortID, InputPortID toInputPortId) {
        // Since this adds dependencies, the topological ordering needs to be rebuilt.
        // For now, this means recomputing the ordering of every node.
        //  Therefore as the number of processors increases,
        //  a dynamic / online algorithm like Pearce-Kelly or Marchetti-Spaccamela would be preferred.

        processorInputBufferMap.get(toInputPortId.processorID)
                .setFrame(toInputPortId.index,
                        processorOutputBuffers.get(fromOutputPortID.processorID).getFrame(fromOutputPortID.index)
                );

        processorLinks.put(toInputPortId, fromOutputPortID);

        // Rebuild the topological order using Kahn's algorithm
        rebuildProcessingOrder();

        dirty = true;
    }

    public void removeLink(InputPortID toInputPortId) {
        // Since removing an edge from the DAG doesn't affect the validity of some already valid topological ordering
        //  we can just remove the link without rebuilding the topological order.
        processorInputBufferMap.get(toInputPortId.processorID).setFrame(toInputPortId.index, null);
        processorLinks.remove(toInputPortId);

        dirty = true;
    }

    private void rebuildProcessingOrder() {
        // Rebuild the processing order by topologically sorting the DAG using Kahn's algorithm.
        // Might need to be revisited in the future for sorting optimizations and multithreaded audio processing but
        //  is fine for an MVP.
        // Note: The current implementation doesn't produce a deterministic processing order because of the usage of
        //  HashSet and HashMap.

        List<String> order = new ArrayList<>();
        Map<InputPortID, OutputPortID> remainingLinks =
                new HashMap<>(processorLinks);

        // Start with processors that have no incoming edges.
        Deque<String> ready = processors.keySet().stream()
                .filter(id -> remainingLinks.keySet().stream()
                        .noneMatch(input -> input.processorID.equals(id)))
                .collect(Collectors.toCollection(ArrayDeque::new));

        while (!ready.isEmpty()) {
            String current = ready.removeFirst();
            order.add(current);

            // Remove outgoing edges from the current processor.
            Iterator<Map.Entry<InputPortID, OutputPortID>> iterator =
                    remainingLinks.entrySet().iterator();

            Set<String> affected = new HashSet<>();

            while (iterator.hasNext()) {
                var edge = iterator.next();

                if (edge.getValue().processorID.equals(current)) {
                    affected.add(edge.getKey().processorID);
                    iterator.remove();
                }
            }

            // Check which affected processors now have no incoming edges.
            for (String id : affected) {
                boolean hasIncoming = remainingLinks.keySet().stream()
                        .anyMatch(input -> input.processorID.equals(id));

                if (!hasIncoming) {
                    ready.addLast(id);
                }
            }
        }

        // Detect cycles before accepting the new order.
        if (order.size() != processors.size()) {
            throw new IllegalStateException(
                    "Processor graph contains a cycle"
            );
        }

        topologicalOrder = order;
    }
}
