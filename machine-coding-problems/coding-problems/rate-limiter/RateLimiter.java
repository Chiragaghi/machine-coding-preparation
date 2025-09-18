/**
 * Interface for rate limiting strategies
 */
public interface RateLimiter {
    /**
     * Check if a request is allowed based on rate limiting rules
     * @param request The request to check
     * @return RateLimitResult indicating if request is allowed
     */
    RateLimitResult isAllowed(Request request);
    
    /**
     * Get current status for a client
     * @param clientId The client ID
     * @return RateLimitResult with current status
     */
    RateLimitResult getStatus(String clientId);
    
    /**
     * Reset rate limit for a client
     * @param clientId The client ID
     * @return true if reset successful
     */
    boolean reset(String clientId);
    
    /**
     * Get configuration for this rate limiter
     * @return RateLimiterConfig
     */
    RateLimiterConfig getConfig();
}
