import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Represents a producer in the distributed queue system
 * Can publish messages to multiple topics
 */
public class Producer {
    private final String producerId;
    private final QueueSystem queueSystem;
    private final ExecutorService executor;
    
    public Producer(String producerId, QueueSystem queueSystem) {
        this.producerId = producerId;
        this.queueSystem = queueSystem;
        this.executor = Executors.newSingleThreadExecutor();
    }
    
    public String getProducerId() {
        return producerId;
    }
    
    /**
     * Publishes a message to a topic asynchronously
     */
    public void publish(String topic, String message) {
        executor.submit(() -> {
            try {
                queueSystem.publish(topic, message, producerId);
                System.out.println(producerId + " published '" + message + "' to " + topic);
            } catch (Exception e) {
                System.err.println("Error publishing message: " + e.getMessage());
            }
        });
    }
    
    /**
     * Shuts down the producer
     */
    public void shutdown() {
        executor.shutdown();
    }
}
