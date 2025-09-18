import java.util.concurrent.TimeUnit;

/**
 * Driver class for the Distributed Queue System
 * Implements the specified test scenario
 */
public class DistributedQueueDriver {
    private final QueueSystem queueSystem;
    
    public DistributedQueueDriver() {
        this.queueSystem = new QueueSystem();
    }
    
    public void runTestScenario() throws InterruptedException {
        System.out.println("=== Distributed Queue System Test Scenario ===\n");
        
        // Create topics
        System.out.println("Creating topics...");
        queueSystem.createTopic("topic1");
        queueSystem.createTopic("topic2");
        System.out.println("Created topic1 and topic2\n");
        
        // Create producers
        System.out.println("Creating producers...");
        Producer producer1 = new Producer("producer1", queueSystem);
        Producer producer2 = new Producer("producer2", queueSystem);
        System.out.println("Created producer1 and producer2\n");
        
        // Create consumers (each in their own group for broadcast behavior)
        System.out.println("Creating consumers...");
        Consumer consumer1 = new Consumer("consumer1", "group1", queueSystem);
        Consumer consumer2 = new Consumer("consumer2", "group2", queueSystem);
        Consumer consumer3 = new Consumer("consumer3", "group3", queueSystem);
        Consumer consumer4 = new Consumer("consumer4", "group4", queueSystem);
        Consumer consumer5 = new Consumer("consumer5", "group5", queueSystem);
        System.out.println("Created consumer1, consumer2, consumer3, consumer4, consumer5\n");
        
        // Subscribe consumers to topics
        System.out.println("Setting up subscriptions...");
        
        // All 5 consumers subscribe to topic1
        consumer1.subscribe("topic1");
        consumer2.subscribe("topic1");
        consumer3.subscribe("topic1");
        consumer4.subscribe("topic1");
        consumer5.subscribe("topic1");
        
        // Consumers 1, 3, and 4 subscribe to topic2
        consumer1.subscribe("topic2");
        consumer3.subscribe("topic2");
        consumer4.subscribe("topic2");
        
        System.out.println("All consumers subscribed to topic1");
        System.out.println("Consumers 1, 3, 4 subscribed to topic2\n");
        
        // Wait a moment for subscriptions to be processed
        Thread.sleep(500);
        
        // Publish messages
        System.out.println("Publishing messages...\n");
        
        // Producer1 publishes to topic1
        producer1.publish("topic1", "Message 1");
        Thread.sleep(100);
        
        producer1.publish("topic1", "Message 2");
        Thread.sleep(100);
        
        // Producer2 publishes to topic1
        producer2.publish("topic1", "Message 3");
        Thread.sleep(100);
        
        // Producer1 publishes to topic2
        producer1.publish("topic2", "Message 4");
        Thread.sleep(100);
        
        // Producer2 publishes to topic2
        producer2.publish("topic2", "Message 5");
        Thread.sleep(100);
        
        System.out.println("\nAll messages published. Waiting for consumers to process...\n");
        
        // Wait for consumers to process messages
        Thread.sleep(2000);
        
        // Display statistics
        System.out.println(queueSystem.getStats());
        
        // Cleanup
        System.out.println("Shutting down...");
        producer1.shutdown();
        producer2.shutdown();
        consumer1.stop();
        consumer2.stop();
        consumer3.stop();
        consumer4.stop();
        consumer5.stop();
        
        System.out.println("Test completed!");
    }
    
    public static void main(String[] args) {
        try {
            DistributedQueueDriver driver = new DistributedQueueDriver();
            driver.runTestScenario();
        } catch (InterruptedException e) {
            System.err.println("Test interrupted: " + e.getMessage());
        }
    }
}
