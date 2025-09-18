import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Set;
import java.util.HashSet;

/**
 * Represents a consumer in the distributed queue system
 * Can subscribe to multiple topics and consume messages
 */
public class Consumer {
    private final String consumerId;
    private final String groupId;
    private final QueueSystem queueSystem;
    private final ExecutorService executor;
    private final AtomicBoolean running;
    private final Set<String> subscribedTopics;
    
    public Consumer(String consumerId, String groupId, QueueSystem queueSystem) {
        this.consumerId = consumerId;
        this.groupId = groupId;
        this.queueSystem = queueSystem;
        this.executor = Executors.newSingleThreadExecutor();
        this.running = new AtomicBoolean(false);
        this.subscribedTopics = new HashSet<>();
    }
    
    public String getConsumerId() {
        return consumerId;
    }
    
    public String getGroupId() {
        return groupId;
    }
    
    /**
     * Subscribes to a topic
     */
    public void subscribe(String topic) {
        queueSystem.subscribe(topic, consumerId, groupId);
        subscribedTopics.add(topic);
        
        if (!running.get()) {
            startConsuming();
        }
    }
    
    /**
     * Unsubscribes from a topic
     */
    public void unsubscribe(String topic) {
        queueSystem.unsubscribe(topic, consumerId);
        subscribedTopics.remove(topic);
    }
    
    /**
     * Starts consuming messages from subscribed topics
     */
    private void startConsuming() {
        running.set(true);
        executor.submit(() -> {
            while (running.get()) {
                try {
                    for (String topic : subscribedTopics) {
                        Message message = queueSystem.consume(topic, groupId);
                        if (message != null) {
                            System.out.println(consumerId + " received " + message.getContent());
                        }
                    }
                    Thread.sleep(100); // Small delay to prevent busy waiting
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("Error consuming message: " + e.getMessage());
                }
            }
        });
    }
    
    /**
     * Stops consuming messages
     */
    public void stop() {
        running.set(false);
        executor.shutdown();
    }
    
    /**
     * Gets the topics this consumer is subscribed to
     */
    public Set<String> getSubscribedTopics() {
        return new HashSet<>(subscribedTopics);
    }
}
