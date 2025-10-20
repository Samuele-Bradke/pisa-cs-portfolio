import java.util.concurrent.*;
import java.util.*;

public class simmulazione_uffico_postale {
    // Configuration parameters
    private static final int NUM_COUNTERS = 4; // Number of counters in the post office
    private static final int SECOND_ROOM_SIZE = 4; // Size of the second waiting room
    private static final int TOTAL_CUSTOMERS = 50; // Total number of customers

    public static void main(String[] args) {
        // Create the post office
        PostOffice postOffice = new PostOffice(NUM_COUNTERS, SECOND_ROOM_SIZE);
        
        // Set the total number of customers
        postOffice.setTotalCustomers(TOTAL_CUSTOMERS);
        
        // Create and add all customers at the beginning
        System.out.println("Adding " + TOTAL_CUSTOMERS + " customers to the post office...");
        for (int i = 1; i <= TOTAL_CUSTOMERS; i++) {
            postOffice.addCustomer(new Customer(i));
        }
        
        // Wait for all customers to be served
        postOffice.waitUntilAllCustomersAreServed();
        
        // Shutdown the post office
        postOffice.close();
        
        System.out.println("All customers have been served. Post office is now closed.");
    }
    
    // Class representing the post office
    static class PostOffice {
        // First waiting room (unlimited capacity)
        private BlockingQueue<Customer> waitingRoom;
        // Thread pool for handling customers (counters)
        private ThreadPoolExecutor counterThreadPool;
        // CountDownLatch to track when all customers have been served
        private CountDownLatch customersServedLatch;
        
        public PostOffice(int numCounters, int secondRoomSize) {
            // Initialize the waiting room as an unbounded queue
            waitingRoom = new LinkedBlockingQueue<>();
            
            // Initialize the thread pool with fixed number of counters and limited queue (second room)
            counterThreadPool = new ThreadPoolExecutor(
                numCounters, numCounters,  // Core and max pool size
                60, TimeUnit.SECONDS,      // Keep-alive time
                new ArrayBlockingQueue<>(secondRoomSize),  // Second waiting room
                new ThreadPoolExecutor.AbortPolicy()       // Reject policy
            );
            
            // Start a customer processing thread
            new Thread(this::processCustomers).start();
            
            System.out.println("Post office opened with " + numCounters + " counters.");
            System.out.println("Second room capacity: " + secondRoomSize);
        }
        
        // Add a customer to the post office
        public void addCustomer(Customer customer) {
            try {
                waitingRoom.put(customer);
                System.out.println("Customer " + customer.getId() + " entered the waiting room.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Process customers from the waiting room
        private void processCustomers() {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // Get the next customer from the waiting room
                    Customer customer = waitingRoom.take();
                    System.out.println("Customer " + customer.getId() + " moves to the second room.");
                    
                    // Try to submit the customer to a counter
                    boolean submitted = false;
                    while (!submitted) {
                        try {
                            counterThreadPool.execute(() -> serveCustomer(customer));
                            submitted = true;
                        } catch (RejectedExecutionException e) {
                            // Second room is full, wait a bit before trying again
                            System.out.println("Second room is full. Customer " + customer.getId() + " waits.");
                            Thread.sleep(500);
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        // Set the latch when we know the total number of customers
        public void setTotalCustomers(int count) {
            customersServedLatch = new CountDownLatch(count);
        }
        
        // Serve a customer at a counter
        private void serveCustomer(Customer customer) {
            String counterName = Thread.currentThread().getName();
            System.out.println("Customer " + customer.getId() + " is being served at " + counterName);
            
            try {
                // Simulate service time
                Thread.sleep(customer.getServiceTime());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            System.out.println("Customer " + customer.getId() + " finished service at " + counterName + " and leaves.");
            
            // Count down the latch if we're tracking completions
            if (customersServedLatch != null) {
                customersServedLatch.countDown();
            }
        }
        
        // Wait until all customers have been served
        public void waitUntilAllCustomersAreServed() {
            if (customersServedLatch != null) {
                try {
                    // Set a maximum wait time of 5 minutes
                    boolean allServed = customersServedLatch.await(5, TimeUnit.MINUTES);
                    if (!allServed) {
                        System.out.println("Timeout waiting for all customers to be served.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        
        // Close the post office
        public void close() {
            counterThreadPool.shutdown();
            try {
                // Give the counters some time to finish current tasks
                if (!counterThreadPool.awaitTermination(30, TimeUnit.SECONDS)) {
                    counterThreadPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                counterThreadPool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
    
    // Class representing a customer
    static class Customer implements Runnable {
        private int id;
        private long serviceTime;
        
        public Customer(int id) {
            this.id = id;
            // Random service time between 1-10 seconds
            this.serviceTime = ThreadLocalRandom.current().nextLong(1000, 10000);
        }
        
        public int getId() {
            return id;
        }
        
        public long getServiceTime() {
            return serviceTime;
        }
        
        @Override
        public void run() {
            // This method is required by Runnable interface but not used directly
        }
    }
}