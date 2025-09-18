import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a message in the distributed queue system
 */
public class Message {
    private final String id;
    private final String content;
    private final String topic;
    private final String producerId;
    private final LocalDateTime timestamp;
    
    public Message(String content, String topic, String producerId) {
        this.id = UUID.randomUUID().toString();
        this.content = content;
        this.topic = topic;
        this.producerId = producerId;
        this.timestamp = LocalDateTime.now();
    }
    
    public String getId() {
        return id;
    }
    
    public String getContent() {
        return content;
    }
    
    public String getTopic() {
        return topic;
    }
    
    public String getProducerId() {
        return producerId;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    @Override
    public String toString() {
        return String.format("Message{id='%s', content='%s', topic='%s', producer='%s', time='%s'}", 
                id, content, topic, producerId, timestamp);
    }
}
