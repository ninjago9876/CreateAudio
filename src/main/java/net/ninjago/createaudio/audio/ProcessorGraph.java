package net.ninjago.createaudio.audio;

import java.util.List;
import java.util.Map;

/**
 * @param topologicalOrder        Topological ordering, rebuilt after each graph mutation.
 * @param processorOutputBuffers  ProcessorOutputBuffer ensures that frames are never reinitialized  to keep the processorInputs mapping valid between frames
 * @param processorInputBufferMap References to processor output frames, reorganized as inputs according to processorLinks
 */
public record ProcessorGraph(
        Map<String, AudioProcessor> processors,
        List<String> topologicalOrder,
        Map<String, ProcessorOutputBuffer> processorOutputBuffers,
        Map<String, ProcessorInputMap> processorInputBufferMap
) {
    public void processFrame(long currentFrame) {
        for (String processorId : topologicalOrder) {
            AudioProcessor processor = processors.getOrDefault(processorId, null);
            assert processor != null;

            // Mutate the output buffers directly.
            // Due to this immediate mutation (as opposed caching outputs), the processing must be done in a valid
            //  topological order of the processor DAG. This added complexity allows signals to propagate through
            //  the entire graph in one frame, as opposed to each link adding a one frame delay (20 ms).
            // This also fundamentally prohibits cyclical dependencies so delay processors must be
            //  explicitly added to the processing graph for feedback since their inputs and outputs are decoupled.
            processor.process(currentFrame,
                    processorInputBufferMap.get(processorId),
                    processorOutputBuffers.get(processorId)
            );
        }
    }
}
