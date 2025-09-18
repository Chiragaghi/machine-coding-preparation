import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Main distributed queue system that manages topics, producers, and consumers
 * Implements the core publish-subscribe functionality
 */
public class QueueSystem {
    private final Map<String, Topic> topics;
    private final AtomicInteger messageCounter;
    
    public QueueSystem() {
        this.topics = new ConcurrentHashMap<>();
        this.messageCounter = new AtomicInteger(0);
    }
    
    /**
     * Creates a new topic
     */
    public Topic createTopic(String topicName) {
        return topics.computeIfAbsent(topicName, Topic::new);
    }
    
    /**
     * Gets an existing topic
     */
    public Topic getTopic(String topicName) {
        return topics.get(topicName);
    }
    
    /**
     * Publishes a message to a topic
     */
    public void publish(String topicName, String message, String producerId) {
        Topic topic = topics.get(topicName);
        if (topic == null) {
            throw new IllegalArgumentException("Topic '" + topicName + "' does not exist");
        }
        
        Message msg = new Message(message, topicName, producerId);
        topic.publish(msg);
    }
    
    /**
     * Subscribes a consumer to a topic
     */
    public void subscribe(String topicName, String consumerId, String groupId) {
        Topic topic = topics.get(topicName);
        if (topic == null) {
            throw new IllegalArgumentException("Topic '" + topicName + "' does not exist");
        }
        
        topic.subscribe(consumerId, groupId);
    }
    
    /**
     * Unsubscribes a consumer from a topic
     */
    public void unsubscribe(String topicName, String consumerId) {
        Topic topic = topics.get(topicName);
        if (topic != null) {
            topic.unsubscribe(consumerId);
        }
    }
    
    /**
     * Consumes a message from a topic for a specific consumer group
     */
    public Message consume(String topicName, String groupId) {
        Topic topic = topics.get(topicName);
        if (topic == null) {
            return null;
        }
        
        return topic.consume(groupId);
    }
    
    /**
     * Gets all topic names
     */
    public java.util.Set<String> getTopicNames() {
        return topics.keySet();
    }
    
    /**
     * Gets the number of topics
     */
    public int getTopicCount() {
        return topics.size();
    }
    
    /**
     * Gets statistics about the queue system
     */
    public String getStats() {
        StringBuilder stats = new StringBuilder();
        stats.append("Queue System Statistics:\n");
        stats.append("Topics: ").append(topics.size()).append("\n");
        
        for (Map.Entry<String, Topic> entry : topics.entrySet()) {
            Topic topic = entry.getValue();
            stats.append("  ").append(entry.getKey())
                 .append(" - Messages: ").append(topic.getMessageCount())
                 .append(", Consumer Groups: ").append(topic.getConsumerGroupCount())
                 .append("\n");
        }
        
        return stats.toString();
    }
}
