/**
 * Configuration for rate limiting
 */
public class RateLimiterConfig {
    private final int maxRequests;
    private final long windowSizeMs;
    private final String clientId;
    
    public RateLimiterConfig(int maxRequests, long windowSizeMs, String clientId) {
        this.maxRequests = maxRequests;
        this.windowSizeMs = windowSizeMs;
        this.clientId = clientId;
    }
    
    // Getters
    public int getMaxRequests() { return maxRequests; }
    public long getWindowSizeMs() { return windowSizeMs; }
    public String getClientId() { return clientId; }
    
    // Builder pattern for easy configuration
    public static class Builder {
        private int maxRequests = 100;
        private long windowSizeMs = 60000; // 1 minute default
        private String clientId = "default";
        
        public Builder maxRequests(int maxRequests) {
            this.maxRequests = maxRequests;
            return this;
        }
        
        public Builder windowSizeMs(long windowSizeMs) {
            this.windowSizeMs = windowSizeMs;
            return this;
        }
        
        public Builder windowSizeSeconds(long windowSizeSeconds) {
            this.windowSizeMs = windowSizeSeconds * 1000;
            return this;
        }
        
        public Builder clientId(String clientId) {
            this.clientId = clientId;
            return this;
        }
        
        public RateLimiterConfig build() {
            return new RateLimiterConfig(maxRequests, windowSizeMs, clientId);
        }
    }
    
    @Override
    public String toString() {
        return "RateLimiterConfig{" +
                "maxRequests=" + maxRequests +
                ", windowSizeMs=" + windowSizeMs +
                ", clientId='" + clientId + '\'' +
                '}';
    }
}
