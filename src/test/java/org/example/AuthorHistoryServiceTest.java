package org.example;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * JUnit 5 test for AuthorHistoryService utilizing a local HTTP stub server
 * serving sample JSON files ('src/test/users-olalonde.json' and 'src/test/articles-olalonde.json').
 */
public class AuthorHistoryServiceTest {

    private HttpServer server;
    private AuthorHistoryService service;
    private int serverPort;

    @BeforeEach
    void setUp() throws IOException {
        // Start a local HTTP server on a random available port
        server = HttpServer.create(new InetSocketAddress(0), 0);
        serverPort = server.getAddress().getPort();

        // Register HTTP context handler for /api/article_users (returns user data from articles-olalonde.json)
        server.createContext("/api/article_users", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String jsonContent = Files.readString(Path.of("src/test/articles-olalonde.json"));
                byte[] responseBytes = jsonContent.getBytes();
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, responseBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(responseBytes);
                }
            }
        });

        // Register HTTP context handler for /api/articles (returns articles list from users-olalonde.json)
        server.createContext("/api/articles", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String jsonContent = Files.readString(Path.of("src/test/users-olalonde.json"));
                byte[] responseBytes = jsonContent.getBytes();
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, responseBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(responseBytes);
                }
            }
        });

        server.setExecutor(null); // creates a default executor
        server.start();

        // Initialize AuthorHistoryService pointing to the local stub server base URL
        String baseUrl = "http://localhost:" + serverPort + "/api";
        service = new AuthorHistoryService(baseUrl);
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void testGetAuthorHistoryForOlalonde() {
        // Expected output from src/test/output
        List<String> expectedOutput = List.of(
                "olalonde@gmail.com<p>http://www.github.com/olalonde<p>CTO/Co-Founder @ https://binded.com",
                "Show HN: This up votes itself",
                "Guacamole – A clientless remote desktop gateway"
        );

        List<String> actualHistory = service.getAuthorHistory("olalonde");

        assertEquals(expectedOutput, actualHistory, "The author history should match the expected output exactly.");
    }
}
