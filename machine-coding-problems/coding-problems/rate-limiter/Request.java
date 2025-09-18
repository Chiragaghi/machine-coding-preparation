import java.util.Objects;

/**
 * Represents a request with timestamp for rate limiting
 */
public class Request {
    private final String clientId;
    private final long timestamp;
    private final String requestId;
    
    public Request(String clientId, long timestamp, String requestId) {
        this.clientId = clientId;
        this.timestamp = timestamp;
        this.requestId = requestId;
    }
    
    public Request(String clientId, String requestId) {
        this(clientId, System.currentTimeMillis(), requestId);
    }
    
    // Getters
    public String getClientId() { return clientId; }
    public long getTimestamp() { return timestamp; }
    public String getRequestId() { return requestId; }
    
    @Override
    public String toString() {
        return "Request{" +
                "clientId='" + clientId + '\'' +
                ", requestId='" + requestId + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Request request = (Request) obj;
        return Objects.equals(requestId, request.requestId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(requestId);
    }
}
