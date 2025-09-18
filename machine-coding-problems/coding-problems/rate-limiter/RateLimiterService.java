import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate Limiter Service that manages multiple rate limiters
 * Uses Strategy Pattern to support different rate limiting algorithms
 */
public class RateLimiterService {
    private final Map<String, RateLimiter> clientRateLimiters;
    private final RateLimiterConfig defaultConfig;
    
    public RateLimiterService(RateLimiterConfig defaultConfig) {
        this.clientRateLimiters = new ConcurrentHashMap<>();
        this.defaultConfig = defaultConfig;
    }
    
    /**
     * Check if a request is allowed for a client
     * @param request The request to check
     * @return RateLimitResult indicating if request is allowed
     */
    public RateLimitResult isAllowed(Request request) {
        String clientId = request.getClientId();
        RateLimiter rateLimiter = getOrCreateRateLimiter(clientId);
        return rateLimiter.isAllowed(request);
    }
    
    /**
     * Get status for a specific client
     * @param clientId The client ID
     * @return RateLimitResult with current status
     */
    public RateLimitResult getStatus(String clientId) {
        RateLimiter rateLimiter = clientRateLimiters.get(clientId);
        if (rateLimiter == null) {
            return RateLimitResult.allowed(defaultConfig.getMaxRequests(), 
                System.currentTimeMillis() + defaultConfig.getWindowSizeMs());
        }
        return rateLimiter.getStatus(clientId);
    }
    
    /**
     * Reset rate limit for a specific client
     * @param clientId The client ID
     * @return true if reset successful
     */
    public boolean reset(String clientId) {
        RateLimiter rateLimiter = clientRateLimiters.get(clientId);
        if (rateLimiter != null) {
            return rateLimiter.reset(clientId);
        }
        return false;
    }
    
    /**
     * Reset rate limits for all clients
     * @return Number of clients reset
     */
    public int resetAll() {
        int resetCount = 0;
        for (RateLimiter rateLimiter : clientRateLimiters.values()) {
            if (rateLimiter.reset(rateLimiter.getConfig().getClientId())) {
                resetCount++;
            }
        }
        return resetCount;
    }
    
    /**
     * Add a custom rate limiter for a specific client
     * @param clientId The client ID
     * @param rateLimiter The custom rate limiter
     */
    public void addRateLimiter(String clientId, RateLimiter rateLimiter) {
        clientRateLimiters.put(clientId, rateLimiter);
    }
    
    /**
     * Remove rate limiter for a specific client
     * @param clientId The client ID
     * @return true if removed
     */
    public boolean removeRateLimiter(String clientId) {
        return clientRateLimiters.remove(clientId) != null;
    }
    
    /**
     * Get all active clients
     * @return Set of client IDs
     */
    public Set<String> getActiveClients() {
        return new HashSet<>(clientRateLimiters.keySet());
    }
    
    /**
     * Get statistics for all clients
     * @return Map of client ID to statistics
     */
    public Map<String, Map<String, Object>> getAllStats() {
        Map<String, Map<String, Object>> allStats = new HashMap<>();
        
        for (Map.Entry<String, RateLimiter> entry : clientRateLimiters.entrySet()) {
            String clientId = entry.getKey();
            RateLimiter rateLimiter = entry.getValue();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("config", rateLimiter.getConfig());
            stats.put("status", rateLimiter.getStatus(clientId));
            
            // Add specific stats if it's a sliding window rate limiter
            if (rateLimiter instanceof SlidingWindowRateLimiter) {
                SlidingWindowRateLimiter swrl = (SlidingWindowRateLimiter) rateLimiter;
                stats.putAll(swrl.getClientStats(clientId));
            }
            
            allStats.put(clientId, stats);
        }
        
        return allStats;
    }
    
    /**
     * Get service statistics
     * @return Map containing service-level statistics
     */
    public Map<String, Object> getServiceStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalClients", clientRateLimiters.size());
        stats.put("defaultConfig", defaultConfig);
        stats.put("activeClients", getActiveClients());
        
        // Calculate average requests per client
        int totalRequests = 0;
        for (RateLimiter rateLimiter : clientRateLimiters.values()) {
            RateLimitResult status = rateLimiter.getStatus(rateLimiter.getConfig().getClientId());
            totalRequests += (rateLimiter.getConfig().getMaxRequests() - status.getRemainingRequests());
        }
        
        double avgRequests = clientRateLimiters.isEmpty() ? 0 : (double) totalRequests / clientRateLimiters.size();
        stats.put("averageRequestsPerClient", avgRequests);
        
        return stats;
    }
    
    // Private helper methods
    
    private RateLimiter getOrCreateRateLimiter(String clientId) {
        return clientRateLimiters.computeIfAbsent(clientId, k -> {
            // Create a new rate limiter with client-specific config
            RateLimiterConfig clientConfig = new RateLimiterConfig(
                defaultConfig.getMaxRequests(),
                defaultConfig.getWindowSizeMs(),
                clientId
            );
            return new SlidingWindowRateLimiter(clientConfig);
        });
    }
}
