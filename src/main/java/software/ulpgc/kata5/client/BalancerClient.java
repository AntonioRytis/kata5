package software.ulpgc.kata5.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class BalancerClient {
    private static final String BALANCER = "http://localhost:8080";
    private static final List<String> ROUTES = List.of("/api/v1/temperature?celsius=25", "/api/v2/temperature?celsius=25");
    private static final int REQUESTS_PER_ROUTE = 6;

    public static void main(String[] args) throws InterruptedException {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()) {
            while (true) {
                for (String route : ROUTES) showRound(client, route);
                System.out.println();
                Thread.sleep(3000);
            }
        }
    }

    private static void showRound(HttpClient client, String route) throws InterruptedException {
        Map<String, Integer> nodes = new TreeMap<>();
        String body = "";
        for (int i = 0; i < REQUESTS_PER_ROUTE; i++) {
            try {
                HttpResponse<String> response = client.send(request(route), HttpResponse.BodyHandlers.ofString());
                nodes.merge(response.headers().firstValue("X-Node").orElse("HTTP " + response.statusCode()), 1, Integer::sum);
                body = response.body();
            } catch (IOException e) {
                nodes.merge("sin respuesta", 1, Integer::sum);
            }
        }
        System.out.println(route + " -> " + nodes + " | " + body);
    }

    private static HttpRequest request(String route) {
        return HttpRequest.newBuilder(URI.create(BALANCER + route)).timeout(Duration.ofSeconds(5)).GET().build();
    }
}