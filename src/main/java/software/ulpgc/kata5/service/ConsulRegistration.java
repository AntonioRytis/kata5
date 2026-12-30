package software.ulpgc.kata5.service;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class ConsulRegistration {
    private final URI consul;
    private final String advertisedHost;

    public ConsulRegistration(URI consul, String advertisedHost) {
        this.consul = consul;
        this.advertisedHost = advertisedHost;
    }

    public void register(Replica replica) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()) {
            HttpResponse<String> response = client.send(request(replica), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) throw new IOException("Consul rechazó el registro (HTTP " + response.statusCode() + ")");
        }
    }

    private HttpRequest request(Replica replica) {
        return HttpRequest.newBuilder(consul.resolve("/v1/agent/service/register"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json(replica)))
                .build();
    }

    private String json(Replica replica) {
        return new Gson().toJson(Map.of(
                "ID", replica.id(),
                "Name", replica.serviceName(),
                "Address", advertisedHost,
                "Port", replica.port(),
                "Check", Map.of(
                        "HTTP", "http://" + advertisedHost + ":" + replica.port() + "/health",
                        "Interval", "2s",
                        "Timeout", "1s",
                        "DeregisterCriticalServiceAfter", "1m")));
    }
}