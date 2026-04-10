package com.example.ratelimiter;

public class App {

    public static void main(String[] args) {
        // Config: 5 requests per minute
        RateLimitConfig config = new RateLimitConfig(5, 60_000);

        System.out.println("=== Fixed Window Counter ===");
        runDemo(new FixedWindowCounter(config));

        System.out.println();
        System.out.println("=== Sliding Window Counter ===");
        runDemo(new SlidingWindowCounter(config));
    }

    private static void runDemo(RateLimiter limiter) {
        ExternalResourceService service = new ExternalResourceService(limiter);

        // Requests that don't need external calls — no rate limiting
        System.out.println(service.handleRequest("T1", false));
        System.out.println(service.handleRequest("T1", false));

        // 7 requests that need external calls — last 2 should be rejected
        for (int i = 1; i <= 7; i++) {
            String result = service.handleRequest("T1", true);
            System.out.println("Request " + i + ": " + result);
        }

        // Different key — should have its own quota
        System.out.println(service.handleRequest("T2", true));
    }
}
