import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sliding Window Rate Limiter Implementation
 * Uses a sliding window algorithm to track requests over time
 */
public class SlidingWindowRateLimiter implements RateLimiter {
    private final RateLimiterConfig config;
    private final Map<String, Queue<Long>> clientWindows;
    private final Map<String, Long> clientLastReset;
    
    public SlidingWindowRateLimiter(RateLimiterConfig config) {
        this.config = config;
        this.clientWindows = new ConcurrentHashMap<>();
        this.clientLastReset = new ConcurrentHashMap<>();
    }
    
    @Override
    public RateLimitResult isAllowed(Request request) {
        String clientId = request.getClientId();
        long currentTime = request.getTimestamp();
        
        // Get or create window for this client
        Queue<Long> window = clientWindows.computeIfAbsent(clientId, k -> new LinkedList<>());
        
        // Clean old requests outside the window
        cleanOldRequests(window, currentTime);
        
        // Check if we can add this request
        if (window.size() < config.getMaxRequests()) {
            window.offer(currentTime);
            int remaining = config.getMaxRequests() - window.size();
            long resetTime = currentTime + config.getWindowSizeMs();
            return RateLimitResult.allowed(remaining, resetTime);
        } else {
            // Rate limit exceeded
            int remaining = 0;
            long resetTime = window.peek() + config.getWindowSizeMs();
            return RateLimitResult.denied(remaining, resetTime);
        }
    }
    
    @Override
    public RateLimitResult getStatus(String clientId) {
        Queue<Long> window = clientWindows.get(clientId);
        if (window == null) {
            return RateLimitResult.allowed(config.getMaxRequests(), System.currentTimeMillis() + config.getWindowSizeMs());
        }
        
        long currentTime = System.currentTimeMillis();
        cleanOldRequests(window, currentTime);
        
        int remaining = config.getMaxRequests() - window.size();
        long resetTime = window.isEmpty() ? currentTime + config.getWindowSizeMs() : window.peek() + config.getWindowSizeMs();
        
        return new RateLimitResult(
            remaining > 0,
            remaining,
            resetTime,
            remaining > 0 ? "Request allowed" : "Rate limit exceeded"
        );
    }
    
    @Override
    public boolean reset(String clientId) {
        Queue<Long> window = clientWindows.get(clientId);
        if (window != null) {
            window.clear();
            clientLastReset.put(clientId, System.currentTimeMillis());
            return true;
        }
        return false;
    }
    
    @Override
    public RateLimiterConfig getConfig() {
        return config;
    }
    
    // Private helper methods
    
    private void cleanOldRequests(Queue<Long> window, long currentTime) {
        long windowStart = currentTime - config.getWindowSizeMs();
        
        // Remove requests older than the window
        while (!window.isEmpty() && window.peek() < windowStart) {
            window.poll();
        }
    }
    
    /**
     * Get statistics for a specific client
     * @param clientId The client ID
     * @return Map containing client statistics
     */
    public Map<String, Object> getClientStats(String clientId) {
        Queue<Long> window = clientWindows.get(clientId);
        Map<String, Object> stats = new HashMap<>();
        
        if (window == null) {
            stats.put("requestCount", 0);
            stats.put("remainingRequests", config.getMaxRequests());
            stats.put("windowSize", config.getWindowSizeMs());
            stats.put("maxRequests", config.getMaxRequests());
        } else {
            long currentTime = System.currentTimeMillis();
            cleanOldRequests(window, currentTime);
            
            stats.put("requestCount", window.size());
            stats.put("remainingRequests", config.getMaxRequests() - window.size());
            stats.put("windowSize", config.getWindowSizeMs());
            stats.put("maxRequests", config.getMaxRequests());
            stats.put("oldestRequest", window.isEmpty() ? null : window.peek());
            stats.put("newestRequest", window.isEmpty() ? null : getLastElement(window));
        }
        
        return stats;
    }
    
    /**
     * Get all clients and their statistics
     * @return Map of client ID to statistics
     */
    public Map<String, Map<String, Object>> getAllClientStats() {
        Map<String, Map<String, Object>> allStats = new HashMap<>();
        for (String clientId : clientWindows.keySet()) {
            allStats.put(clientId, getClientStats(clientId));
        }
        return allStats;
    }
    
    private Long getLastElement(Queue<Long> queue) {
        if (queue.isEmpty()) return null;
        
        // Convert to array to get last element
        Long[] array = queue.toArray(new Long[0]);
        return array[array.length - 1];
    }
}
