package sentimentServer;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class sentimentServer {
    private static final String[] POSITIVE = {"good", "great", "hello", "happy", "love", "excellent"};
    private static final String[] NEGATIVE = {"bad", "hate", "sad", "terrible"};

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/sentiment", new SentimentHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("Server started on port 8080");
    }

    static class SentimentHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                String text = parseQuery(query).getOrDefault("text", "");
                String sentiment = analyze(text.toLowerCase());
                String json = "{\"sentiment\": \"" + sentiment + "\"}";
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, json.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(json.getBytes());
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }

        private Map<String, String> parseQuery(String query) throws UnsupportedEncodingException {
            Map<String, String> params = new HashMap<>();
            if (query != null) {
                String[] pairs = query.split("&");
                for (String pair : pairs) {
                    String[] keyValue = pair.split("=", 2);
                    if (keyValue.length == 2) {
                        params.put(URLDecoder.decode(keyValue[0], "UTF-8"), URLDecoder.decode(keyValue[1], "UTF-8"));
                    }
                }
            }
            return params;
        }

        private String analyze(String text) {
            boolean pos = containsAny(text, POSITIVE), neg = containsAny(text, NEGATIVE);
            if (pos && !neg) return "positive";
            if (neg && !pos) return "negative";
            return "neutral";
        }

        private boolean containsAny(String text, String[] words) {
            for (String word : words) {
                if (text.contains(word)) return true;
            }
            return false;
        }
    }
}
