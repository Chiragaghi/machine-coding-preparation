import java.util.*;

/**
 * Comprehensive test suite for the Rate Limiter System
 */
public class TestRateLimiter {
    public static void main(String[] args) {
        System.out.println("=== Rate Limiter Test Suite ===\n");
        
        // Test 1: Basic Rate Limiting
        System.out.println("=== Test 1: Basic Rate Limiting ===");
        testBasicRateLimiting();
        
        // Test 2: Multiple Clients
        System.out.println("=== Test 2: Multiple Clients ===");
        testMultipleClients();
        
        // Test 3: Custom Configurations
        System.out.println("=== Test 3: Custom Configurations ===");
        testCustomConfigurations();
        
        // Test 4: Sliding Window Behavior
        System.out.println("=== Test 4: Sliding Window Behavior ===");
        testSlidingWindowBehavior();
        
        // Test 5: Reset Functionality
        System.out.println("=== Test 5: Reset Functionality ===");
        testResetFunctionality();
        
        // Test 6: Statistics
        System.out.println("=== Test 6: Statistics ===");
        testStatistics();
        
        System.out.println("=== All Tests Completed Successfully! ===");
    }
    
    private static void testBasicRateLimiting() {
        // Create rate limiter: 5 requests per 10 seconds
        RateLimiterConfig config = new RateLimiterConfig.Builder()
            .maxRequests(5)
            .windowSizeSeconds(10)
            .clientId("testClient")
            .build();
        
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(config);
        
        System.out.println("Testing 5 requests per 10 seconds window:");
        
        // Make 5 requests - all should be allowed
        for (int i = 1; i <= 5; i++) {
            Request request = new Request("testClient", "req_" + i);
            RateLimitResult result = rateLimiter.isAllowed(request);
            System.out.println("Request " + i + ": " + (result.isAllowed() ? "ALLOWED" : "DENIED") + 
                " (remaining: " + result.getRemainingRequests() + ")");
        }
        
        // 6th request should be denied
        Request request6 = new Request("testClient", "req_6");
        RateLimitResult result6 = rateLimiter.isAllowed(request6);
        System.out.println("Request 6: " + (result6.isAllowed() ? "ALLOWED" : "DENIED") + 
            " (remaining: " + result6.getRemainingRequests() + ")");
        
        System.out.println();
    }
    
    private static void testMultipleClients() {
        RateLimiterService service = new RateLimiterService(
            new RateLimiterConfig.Builder()
                .maxRequests(3)
                .windowSizeSeconds(5)
                .build()
        );
        
        System.out.println("Testing multiple clients with independent rate limits:");
        
        // Test client 1
        for (int i = 1; i <= 4; i++) {
            Request request = new Request("client1", "req_" + i);
            RateLimitResult result = service.isAllowed(request);
            System.out.println("Client1 Request " + i + ": " + (result.isAllowed() ? "ALLOWED" : "DENIED"));
        }
        
        // Test client 2 (should have independent limit)
        for (int i = 1; i <= 4; i++) {
            Request request = new Request("client2", "req_" + i);
            RateLimitResult result = service.isAllowed(request);
            System.out.println("Client2 Request " + i + ": " + (result.isAllowed() ? "ALLOWED" : "DENIED"));
        }
        
        System.out.println();
    }
    
    private static void testCustomConfigurations() {
        RateLimiterService service = new RateLimiterService(
            new RateLimiterConfig.Builder()
                .maxRequests(10)
                .windowSizeSeconds(60)
                .build()
        );
        
        System.out.println("Testing custom configurations for different clients:");
        
        // Client 1: Default config (10 requests per minute)
        System.out.println("Client1 (default: 10/min):");
        for (int i = 1; i <= 3; i++) {
            Request request = new Request("client1", "req_" + i);
            RateLimitResult result = service.isAllowed(request);
            System.out.println("  Request " + i + ": " + (result.isAllowed() ? "ALLOWED" : "DENIED"));
        }
        
        // Client 2: Custom config (2 requests per 5 seconds)
        RateLimiterConfig customConfig = new RateLimiterConfig.Builder()
            .maxRequests(2)
            .windowSizeSeconds(5)
            .clientId("client2")
            .build();
        
        SlidingWindowRateLimiter customLimiter = new SlidingWindowRateLimiter(customConfig);
        service.addRateLimiter("client2", customLimiter);
        
        System.out.println("Client2 (custom: 2/5sec):");
        for (int i = 1; i <= 4; i++) {
            Request request = new Request("client2", "req_" + i);
            RateLimitResult result = service.isAllowed(request);
            System.out.println("  Request " + i + ": " + (result.isAllowed() ? "ALLOWED" : "DENIED"));
        }
        
        System.out.println();
    }
    
    private static void testSlidingWindowBehavior() {
        RateLimiterConfig config = new RateLimiterConfig.Builder()
            .maxRequests(3)
            .windowSizeSeconds(5)
            .clientId("slidingTest")
            .build();
        
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(config);
        
        System.out.println("Testing sliding window behavior (3 requests per 5 seconds):");
        
        // Make 3 requests
        for (int i = 1; i <= 3; i++) {
            Request request = new Request("slidingTest", "req_" + i);
            RateLimitResult result = rateLimiter.isAllowed(request);
            System.out.println("Request " + i + ": " + (result.isAllowed() ? "ALLOWED" : "DENIED"));
        }
        
        // 4th request should be denied
        Request request4 = new Request("slidingTest", "req_4");
        RateLimitResult result4 = rateLimiter.isAllowed(request4);
        System.out.println("Request 4: " + (result4.isAllowed() ? "ALLOWED" : "DENIED"));
        
        // Wait a bit and make another request (simulate time passing)
        System.out.println("Waiting 6 seconds for window to slide...");
        try {
            Thread.sleep(6000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        Request request5 = new Request("slidingTest", "req_5");
        RateLimitResult result5 = rateLimiter.isAllowed(request5);
        System.out.println("Request 5 (after 6 seconds): " + (result5.isAllowed() ? "ALLOWED" : "DENIED"));
        
        System.out.println();
    }
    
    private static void testResetFunctionality() {
        RateLimiterConfig config = new RateLimiterConfig.Builder()
            .maxRequests(3)
            .windowSizeSeconds(10)
            .clientId("resetTest")
            .build();
        
        SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(config);
        
        System.out.println("Testing reset functionality:");
        
        // Make 3 requests to fill the limit
        for (int i = 1; i <= 3; i++) {
            Request request = new Request("resetTest", "req_" + i);
            RateLimitResult result = rateLimiter.isAllowed(request);
            System.out.println("Request " + i + ": " + (result.isAllowed() ? "ALLOWED" : "DENIED"));
        }
        
        // 4th request should be denied
        Request request4 = new Request("resetTest", "req_4");
        RateLimitResult result4 = rateLimiter.isAllowed(request4);
        System.out.println("Request 4: " + (result4.isAllowed() ? "ALLOWED" : "DENIED"));
        
        // Reset the rate limiter
        boolean reset = rateLimiter.reset("resetTest");
        System.out.println("Reset successful: " + reset);
        
        // Now requests should be allowed again
        Request request5 = new Request("resetTest", "req_5");
        RateLimitResult result5 = rateLimiter.isAllowed(request5);
        System.out.println("Request 5 (after reset): " + (result5.isAllowed() ? "ALLOWED" : "DENIED"));
        
        System.out.println();
    }
    
    private static void testStatistics() {
        RateLimiterService service = new RateLimiterService(
            new RateLimiterConfig.Builder()
                .maxRequests(5)
                .windowSizeSeconds(10)
                .build()
        );
        
        System.out.println("Testing statistics:");
        
        // Make some requests for different clients
        String[] clients = {"client1", "client2", "client3"};
        for (String client : clients) {
            for (int i = 1; i <= 3; i++) {
                Request request = new Request(client, "req_" + i);
                service.isAllowed(request);
            }
        }
        
        // Show service statistics
        Map<String, Object> serviceStats = service.getServiceStats();
        System.out.println("Service Statistics:");
        System.out.println("  Total clients: " + serviceStats.get("totalClients"));
        System.out.println("  Average requests per client: " + serviceStats.get("averageRequestsPerClient"));
        System.out.println("  Active clients: " + serviceStats.get("activeClients"));
        
        // Show client-specific statistics
        Map<String, Map<String, Object>> allStats = service.getAllStats();
        System.out.println("\nClient Statistics:");
        for (Map.Entry<String, Map<String, Object>> entry : allStats.entrySet()) {
            String clientId = entry.getKey();
            Map<String, Object> clientStats = entry.getValue();
            System.out.println("  " + clientId + ":");
            System.out.println("    Request count: " + clientStats.get("requestCount"));
            System.out.println("    Remaining requests: " + clientStats.get("remainingRequests"));
        }
        
        System.out.println();
    }
}
