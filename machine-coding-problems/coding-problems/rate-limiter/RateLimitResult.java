/**
 * Represents the result of a rate limit check
 */
public class RateLimitResult {
    private final boolean allowed;
    private final int remainingRequests;
    private final long resetTime;
    private final String message;
    
    public RateLimitResult(boolean allowed, int remainingRequests, long resetTime, String message) {
        this.allowed = allowed;
        this.remainingRequests = remainingRequests;
        this.resetTime = resetTime;
        this.message = message;
    }
    
    // Getters
    public boolean isAllowed() { return allowed; }
    public int getRemainingRequests() { return remainingRequests; }
    public long getResetTime() { return resetTime; }
    public String getMessage() { return message; }
    
    // Factory methods for common results
    public static RateLimitResult allowed(int remaining, long resetTime) {
        return new RateLimitResult(true, remaining, resetTime, "Request allowed");
    }
    
    public static RateLimitResult denied(int remaining, long resetTime) {
        return new RateLimitResult(false, remaining, resetTime, "Rate limit exceeded");
    }
    
    @Override
    public String toString() {
        return "RateLimitResult{" +
                "allowed=" + allowed +
                ", remaining=" + remainingRequests +
                ", resetTime=" + resetTime +
                ", message='" + message + '\'' +
                '}';
    }
}
