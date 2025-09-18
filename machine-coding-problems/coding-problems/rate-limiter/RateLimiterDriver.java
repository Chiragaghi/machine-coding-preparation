import java.util.*;

/**
 * Driver class for the Rate Limiter System
 * Provides command-line interface for testing and demonstration
 */
public class RateLimiterDriver {
    private RateLimiterService rateLimiterService;
    private Scanner scanner;
    private int requestCounter;
    
    public RateLimiterDriver() {
        // Default configuration: 10 requests per minute
        RateLimiterConfig defaultConfig = new RateLimiterConfig.Builder()
            .maxRequests(10)
            .windowSizeSeconds(60)
            .build();
        
        this.rateLimiterService = new RateLimiterService(defaultConfig);
        this.scanner = new Scanner(System.in);
        this.requestCounter = 1;
    }
    
    public void run() {
        System.out.println("=== Rate Limiter System ===");
        System.out.println("Sliding Window Algorithm Implementation");
        System.out.println();
        showHelp();
        
        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) continue;
            
            String[] parts = input.split("\\s+");
            String command = parts[0].toLowerCase();
            
            try {
                switch (command) {
                    case "request":
                        handleRequest(parts);
                        break;
                    case "status":
                        handleStatus(parts);
                        break;
                    case "reset":
                        handleReset(parts);
                        break;
                    case "config":
                        handleConfig(parts);
                        break;
                    case "stats":
                        handleStats(parts);
                        break;
                    case "help":
                        showHelp();
                        break;
                    case "exit":
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Unknown command. Type 'help' for available commands.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
    }
    
    // Command handlers
    
    private void handleRequest(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: request <clientId> [customConfig]");
            System.out.println("Custom config format: maxRequests,windowSeconds");
            return;
        }
        
        String clientId = parts[1];
        String requestId = "req_" + requestCounter++;
        
        // Check for custom configuration
        if (parts.length > 2) {
            String[] configParts = parts[2].split(",");
            if (configParts.length == 2) {
                try {
                    int maxRequests = Integer.parseInt(configParts[0]);
                    long windowSeconds = Long.parseLong(configParts[1]);
                    
                    // Create custom rate limiter for this client
                    RateLimiterConfig customConfig = new RateLimiterConfig.Builder()
                        .maxRequests(maxRequests)
                        .windowSizeSeconds(windowSeconds)
                        .clientId(clientId)
                        .build();
                    
                    SlidingWindowRateLimiter customLimiter = new SlidingWindowRateLimiter(customConfig);
                    rateLimiterService.addRateLimiter(clientId, customLimiter);
                    
                    System.out.println("Custom rate limiter created: " + maxRequests + " requests per " + windowSeconds + " seconds");
                } catch (NumberFormatException e) {
                    System.out.println("Invalid configuration format. Use: maxRequests,windowSeconds");
                    return;
                }
            }
        }
        
        // Create and process request
        Request request = new Request(clientId, requestId);
        RateLimitResult result = rateLimiterService.isAllowed(request);
        
        System.out.println("Request: " + request);
        System.out.println("Result: " + result);
        
        if (result.isAllowed()) {
            System.out.println("✅ Request ALLOWED");
        } else {
            System.out.println("❌ Request DENIED - Rate limit exceeded");
            System.out.println("Reset time: " + new Date(result.getResetTime()));
        }
    }
    
    private void handleStatus(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: status <clientId>");
            return;
        }
        
        String clientId = parts[1];
        RateLimitResult status = rateLimiterService.getStatus(clientId);
        
        System.out.println("Status for client: " + clientId);
        System.out.println("Allowed: " + status.isAllowed());
        System.out.println("Remaining requests: " + status.getRemainingRequests());
        System.out.println("Reset time: " + new Date(status.getResetTime()));
        System.out.println("Message: " + status.getMessage());
    }
    
    private void handleReset(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: reset <clientId|all>");
            return;
        }
        
        String target = parts[1];
        
        if (target.equals("all")) {
            int resetCount = rateLimiterService.resetAll();
            System.out.println("Reset " + resetCount + " clients");
        } else {
            boolean reset = rateLimiterService.reset(target);
            if (reset) {
                System.out.println("Reset client: " + target);
            } else {
                System.out.println("Client not found: " + target);
            }
        }
    }
    
    private void handleConfig(String[] parts) {
        if (parts.length < 4) {
            System.out.println("Usage: config <clientId> <maxRequests> <windowSeconds>");
            return;
        }
        
        try {
            String clientId = parts[1];
            int maxRequests = Integer.parseInt(parts[2]);
            long windowSeconds = Long.parseLong(parts[3]);
            
            RateLimiterConfig config = new RateLimiterConfig.Builder()
                .maxRequests(maxRequests)
                .windowSizeSeconds(windowSeconds)
                .clientId(clientId)
                .build();
            
            SlidingWindowRateLimiter rateLimiter = new SlidingWindowRateLimiter(config);
            rateLimiterService.addRateLimiter(clientId, rateLimiter);
            
            System.out.println("Configuration updated for client: " + clientId);
            System.out.println("Max requests: " + maxRequests);
            System.out.println("Window size: " + windowSeconds + " seconds");
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format");
        }
    }
    
    private void handleStats(String[] parts) {
        String clientId = parts.length > 1 ? parts[1] : null;
        
        if (clientId != null) {
            // Show stats for specific client
            Map<String, Map<String, Object>> allStats = rateLimiterService.getAllStats();
            Map<String, Object> clientStats = allStats.get(clientId);
            
            if (clientStats != null) {
                System.out.println("Statistics for client: " + clientId);
                displayClientStats(clientStats);
            } else {
                System.out.println("Client not found: " + clientId);
            }
        } else {
            // Show overall service stats
            Map<String, Object> serviceStats = rateLimiterService.getServiceStats();
            System.out.println("=== Service Statistics ===");
            System.out.println("Total clients: " + serviceStats.get("totalClients"));
            System.out.println("Average requests per client: " + serviceStats.get("averageRequestsPerClient"));
            System.out.println("Active clients: " + serviceStats.get("activeClients"));
            
            System.out.println("\n=== Client Details ===");
            Map<String, Map<String, Object>> allStats = rateLimiterService.getAllStats();
            for (Map.Entry<String, Map<String, Object>> entry : allStats.entrySet()) {
                System.out.println("\nClient: " + entry.getKey());
                displayClientStats(entry.getValue());
            }
        }
    }
    
    private void displayClientStats(Map<String, Object> stats) {
        System.out.println("  Request count: " + stats.get("requestCount"));
        System.out.println("  Remaining requests: " + stats.get("remainingRequests"));
        System.out.println("  Max requests: " + stats.get("maxRequests"));
        System.out.println("  Window size: " + stats.get("windowSize") + " ms");
        
        if (stats.get("oldestRequest") != null) {
            System.out.println("  Oldest request: " + new Date((Long) stats.get("oldestRequest")));
        }
        if (stats.get("newestRequest") != null) {
            System.out.println("  Newest request: " + new Date((Long) stats.get("newestRequest")));
        }
    }
    
    private void showHelp() {
        System.out.println("=== Available Commands ===");
        System.out.println();
        System.out.println("Request Management:");
        System.out.println("  request <clientId> [config] - Make a request for a client");
        System.out.println("  status <clientId> - Check status for a client");
        System.out.println("  reset <clientId|all> - Reset rate limit for client(s)");
        System.out.println();
        System.out.println("Configuration:");
        System.out.println("  config <clientId> <maxRequests> <windowSeconds> - Set custom config");
        System.out.println();
        System.out.println("Statistics:");
        System.out.println("  stats [clientId] - Show statistics (all clients or specific client)");
        System.out.println();
        System.out.println("Other:");
        System.out.println("  help - Show this help");
        System.out.println("  exit - Exit program");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  request user1");
        System.out.println("  request user2 5,30  # 5 requests per 30 seconds");
        System.out.println("  status user1");
        System.out.println("  config user1 20 60  # 20 requests per 60 seconds");
        System.out.println("  stats user1");
        System.out.println("  reset user1");
    }
    
    public static void main(String[] args) {
        RateLimiterDriver driver = new RateLimiterDriver();
        driver.run();
    }
}
