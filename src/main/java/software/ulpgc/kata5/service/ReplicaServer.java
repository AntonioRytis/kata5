package software.ulpgc.kata5.service;

import io.javalin.Javalin;
import software.ulpgc.kata5.domain.TemperatureConverter;

import java.net.URI;

public class ReplicaServer {
    private static final URI CONSUL = URI.create("http://localhost:8500");
    private static final String ADVERTISED_HOST = "host.docker.internal";

    public static void main(String[] args) throws Exception {
        Replica replica = Replica.from(args);
        Javalin server = Javalin.create(config -> {
            config.routes.get("/", new TemperatureEndPoint(replica.id(), new TemperatureConverter(replica.includesKelvin())));
            config.routes.get("/health", context -> context.result("OK"));
        }).start("0.0.0.0", replica.port());
        try {
            new ConsulRegistration(CONSUL, ADVERTISED_HOST).register(replica);
            System.out.println("Réplica " + replica.id() + " registrada en Consul como " + replica.serviceName() + " (puerto " + replica.port() + ")");
        } catch (Exception e) {
            server.stop();
            throw e;
        }
    }
}