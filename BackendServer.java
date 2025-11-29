import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class BackendServer {
    public static void main(String[] args) throws IOException {
        // We can pass the port number as a command line argument
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8081;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // Create a context that handles requests to "/"
        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if (port == 8083) {
                    System.out.println("Server 8083 received request... sleeping for 8 seconds...");
                    try {
                        Thread.sleep(8000); // Sleep 8 seconds
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                String response = "Hello from Backend Server running on Port: " + port;
                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                System.out.println("Handled request on port " + port);
            }
        });

        server.setExecutor(null); // creates a default executor
        System.out.println("Backend Server started on port " + port);
        server.start();
    }
}