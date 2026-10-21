package net.ninjago.createaudio.audio;

import net.ninjago.createaudio.CreateAudio;

import java.util.*;
import java.util.stream.Collectors;

public class AudioEngine implements Runnable {
    private final Thread thread;
    private volatile boolean running = true;

    public static final int SAMPLE_RATE = 48_000;
    public static final int FRAME_SIZE = 960;
    public static final long FRAME_TIME_NS = (long)(1000_000_000 * (long)FRAME_SIZE / 48_000.0);

    public enum PortType { INPUT, OUTPUT }
    public record PortID(String processorID, int portIndex, PortType direction) { }


    long uid = 0;

    final Map<String, AudioProcessor> processors = new HashMap<>();     // processorID: AudioProcessor object

    final Map<String, Map<Integer, PortID>> outboundLinksMap = new HashMap<>();     // processorID: outbound links
    final Map<String, Map<Integer, PortID>> inboundLinksMap = new HashMap<>();      // processorID: inbound links

    ArrayList<String> workingProcessingOrder = new ArrayList<>();
    ArrayList<String> buildingProcessingOrder = new ArrayList<>();

    // Switch from Map<Integer, Float[]> to ArrayList<Float[]>
    Map<String, ArrayList<Float[]>> processedLinkFrames = new HashMap<>();

    public AudioEngine() {
        thread = new Thread(this);
    }

    protected void processFrame(long currentFrame) {
        workingProcessingOrder.forEach(processorID -> {
            var processor = processors.get(processorID);
            processedLinkFrames.put(processorID, processor.process(currentFrame, processedLinkFrames.get()))
        });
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
        uid++;
        return uid - 1;
    }

    public void rebuildProcessTree() {
        buildingProcessingOrder.clear();
        buildingProcessingOrder.ensureCapacity(processors.size());
        // L ← Empty list that will contain the sorted elements

        final Map<String, Map<Integer, PortID>> tmpOutboundLinksMap = new HashMap<>(outboundLinksMap);
        final Map<String, Map<Integer, PortID>> tmpInboundLinksMap = new HashMap<>(inboundLinksMap);

        // S ← Set of all nodes with no incoming edge
        Set<String> S = tmpInboundLinksMap.keySet().stream().filter(id -> tmpInboundLinksMap.get(id).isEmpty()).collect(Collectors.toSet());


        // while S is not empty do
        while (!S.isEmpty()) {
            // remove a node n from S
            String removedNode = S.iterator().next();
            S.remove(removedNode);
            // add n to L
            buildingProcessingOrder.add(removedNode);
            // for each node m with an edge e from n to m do
            var outboundLinks = tmpOutboundLinksMap.get(removedNode);
            tmpOutboundLinksMap.get(removedNode).forEach((nOutputPort, mAbsolutePort) -> {
                // remove edge e from the graph
                outboundLinks.remove(nOutputPort);
                var mInboundLinks = tmpInboundLinksMap.get(mAbsolutePort.processorID);
                mInboundLinks.remove(mAbsolutePort.portIndex);

                // if m has no other incoming edges then
                if (mInboundLinks.isEmpty()) {
                    // insert m into S
                    S.add(mAbsolutePort.processorID);
                }
            });
        }
        // if graph has edges then
        if (!tmpInboundLinksMap.values().stream().allMatch(Map::isEmpty)) {
            CreateAudio.LOGGER.warn("Cyclic graph!");
        }
        workingProcessingOrder.clear();
        var tmp = buildingProcessingOrder;
        buildingProcessingOrder = workingProcessingOrder;
        workingProcessingOrder = tmp;
    }

    public void addProcessor(AudioProcessor processor) {
        processors.put(processor.getID(), processor);
        outboundLinksMap.put(processor.getID(), new HashMap<>());
    }

    public void createLink(String sourceProcessorID, int sourcePortIndex, String destinationProcessorID, int destinationPortIndex) {
        var numSourceOutputPorts = processors.get(sourceProcessorID).getOutputLabels().length;
        var numDestinationInputPorts = processors.get(sourceProcessorID).getOutputLabels().length;
        if (numSourceOutputPorts <= sourcePortIndex) {
            CreateAudio.LOGGER.warn("Attempted to create link at output port: {} on {} ({} valid outbound ports)!", sourcePortIndex, sourceProcessorID, numSourceOutputPorts);
            return;
        }
        if (numDestinationInputPorts <= destinationPortIndex) {
            CreateAudio.LOGGER.warn("Attempted to create link at input port: {} on {} ({} valid inbound ports)!", destinationPortIndex, destinationProcessorID, numDestinationInputPorts);
            return;
        }
        outboundLinksMap.get(sourceProcessorID).put(sourcePortIndex, new PortID(destinationProcessorID, destinationPortIndex, PortType.INPUT));
        inboundLinksMap.get(destinationProcessorID).put(destinationPortIndex, new PortID(sourceProcessorID, sourcePortIndex, PortType.OUTPUT));

        rebuildProcessTree();
    }

    public void removeOutboundLink(String processorID, int portIndex) {
        var numOutputPorts = processors.get(processorID).getOutputLabels().length;
        if (numOutputPorts <= portIndex) {
            CreateAudio.LOGGER.warn("Attempted to remove link at output port: {} on {} ({} valid outbound ports)!", portIndex, processorID, numOutputPorts);
            return;
        }
        outboundLinksMap.get(processorID).remove(portIndex);

        rebuildProcessTree();
    }

    public void removeInboundLink(String processorID, int portIndex) {
        var numInputPorts = processors.get(processorID).getOutputLabels().length;
        if (numInputPorts <= portIndex) {
            CreateAudio.LOGGER.warn("Attempted to remove link at input port: {} on {} ({} valid inbound ports)!", portIndex, processorID, numInputPorts);
            return;
        }
        inboundLinksMap.get(processorID).remove(portIndex);

        rebuildProcessTree();
    }

    public Map<Integer, PortID> getInboundLinks(String processorID) {
        return Map.copyOf(inboundLinksMap.get(processorID));
    }

    public Map<Integer, PortID> getOutboundLinks(String processorID) {
        return Map.copyOf(outboundLinksMap.get(processorID));
    }
}
