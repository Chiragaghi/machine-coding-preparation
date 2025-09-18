import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Collections;
import java.util.HashSet;

/**
 * Represents a topic in the distributed queue system
 * Manages message queue and consumer subscriptions
 */
public class Topic {
    private final String name;
    private final BlockingQueue<Message> messageQueue;
    private final Map<String, Set<String>> consumerGroups; // groupId -> Set of consumerIds
    private final Map<String, String> consumerToGroup; // consumerId -> groupId
    private final List<Message> publishedMessages; // Store all published messages for broadcast
    private final Map<String, Integer> groupConsumptionIndex; // groupId -> last consumed message index
    
    public Topic(String name) {
        this.name = name;
        this.messageQueue = new LinkedBlockingQueue<>();
        this.consumerGroups = new ConcurrentHashMap<>();
        this.consumerToGroup = new ConcurrentHashMap<>();
        this.publishedMessages = new CopyOnWriteArrayList<>();
        this.groupConsumptionIndex = new ConcurrentHashMap<>();
    }
    
    public String getName() {
        return name;
    }
    
    /**
     * Publishes a message to this topic
     */
    public void publish(Message message) {
        messageQueue.offer(message);
        publishedMessages.add(message);
    }
    
    /**
     * Subscribes a consumer to this topic
     */
    public void subscribe(String consumerId, String groupId) {
        consumerToGroup.put(consumerId, groupId);
        consumerGroups.computeIfAbsent(groupId, k -> Collections.synchronizedSet(new HashSet<String>())).add(consumerId);
    }
    
    /**
     * Unsubscribes a consumer from this topic
     */
    public void unsubscribe(String consumerId) {
        String groupId = consumerToGroup.remove(consumerId);
        if (groupId != null) {
            Set<String> consumers = consumerGroups.get(groupId);
            if (consumers != null) {
                consumers.remove(consumerId);
                if (consumers.isEmpty()) {
                    consumerGroups.remove(groupId);
                }
            }
        }
    }
    
    /**
     * Consumes a message from this topic for a specific consumer group
     * Returns null if no message is available
     * Implements broadcast behavior where each group gets all messages
     */
    public Message consume(String groupId) {
        int currentIndex = groupConsumptionIndex.getOrDefault(groupId, 0);
        
        if (currentIndex < publishedMessages.size()) {
            Message message = publishedMessages.get(currentIndex);
            groupConsumptionIndex.put(groupId, currentIndex + 1);
            return message;
        }
        
        return null;
    }
    
    /**
     * Gets the number of messages in the queue
     */
    public int getMessageCount() {
        return messageQueue.size();
    }
    
    /**
     * Gets the number of consumer groups subscribed to this topic
     */
    public int getConsumerGroupCount() {
        return consumerGroups.size();
    }
    
    /**
     * Gets all consumer groups for this topic
     */
    public Set<String> getConsumerGroups() {
        return consumerGroups.keySet();
    }
}
