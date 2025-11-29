import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;

public class LoadBalancer {
    // We now use a list of Backend objects, not just strings
    private static final List<Backend> servers = new ArrayList<>();
    private static int currentServerIndex = 0;

   private static final SimpleCache cache = new SimpleCache(10); 

    public static void main(String[] args) throws IOException {
        // ... (Server setup code remains exactly the same) ...
        servers.add(new Backend("http://localhost:8081"));
        servers.add(new Backend("http://localhost:8082"));
        servers.add(new Backend("http://localhost:8083")); // The Slow Server

        startHealthCheck();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.setExecutor(Executors.newFixedThreadPool(10));

        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if (exchange.getRequestURI().getPath().equals("/favicon.ico")) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }

                String requestPath = exchange.getRequestURI().toString();
                String response;

                // --- NEW: CACHE LOGIC STARTS HERE ---
                System.out.println("Request for: " + requestPath);
                
                if (cache.contains(requestPath)) {
                    // CACHE HIT!
                    System.out.println("   -> Cache HIT! Serving from memory.");
                    response = cache.get(requestPath);
                } else {
                    // CACHE MISS - Go to Backend
                    System.out.println("   -> Cache MISS. Forwarding to backend...");
                    try {
                        String backendUrl = getNextAliveServer();
                        response = forwardRequest(backendUrl);
                        
                        // Save to cache for next time
                        cache.put(requestPath, response);
                    } catch (Exception e) {
                        response = "503 Service Unavailable";
                    }
                }
                // --- CACHE LOGIC ENDS HERE ---

                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        System.out.println("Load Balancer with Caching running on 8080...");
        server.start();
    }

    
    // 3. The Smart Round Robin Logic
    private static synchronized String getNextAliveServer() throws Exception {
        int startIndex = currentServerIndex; 
        
        // Loop through the list ONCE starting from where we left off
        for (int i = 0; i < servers.size(); i++) {
            // Calculate index: (start + i) wrapping around the list size
            int idx = (startIndex + i) % servers.size();
            Backend server = servers.get(idx);
            
            if (server.isUp) {
                // We found a live one! 
                // Set the starting point for the NEXT request to be the one after this.
                currentServerIndex = (idx + 1) % servers.size();
                return server.url;
            }
        }
        throw new Exception("No servers available");
    }

    // 4. The Health Check "Heartbeat" (Background Thread)
    private static void startHealthCheck() {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2)) // Fast timeout
                .build();

        // Run this code every 5 seconds
        scheduler.scheduleAtFixedRate(() -> {
            System.out.println("--- Health Check Running ---");
            for (Backend server : servers) {
                try {
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(server.url))
                            .GET() // Simple ping
                            .build();
                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    
                    if (response.statusCode() == 200) {
                        if (!server.isUp) System.out.println(server.url + " is back ONLINE!");
                        server.isUp = true;
                    } else {
                        server.isUp = false;
                    }
                } catch (Exception e) {
                    if (server.isUp) System.out.println(server.url + " has DIED.");
                    server.isUp = false;
                }
            }
        }, 0, 5, TimeUnit.SECONDS);
    }

    private static String forwardRequest(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }
}

// 1. A class to represent a server and its health status
class Backend {
    String url;
    boolean isUp;

    public Backend(String url) {
        this.url = url;
        this.isUp = true; // Assume up initially
    }
}