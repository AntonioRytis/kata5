package software.ulpgc.kata5.service;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.kata5.domain.InvalidTemperatureException;
import software.ulpgc.kata5.domain.TemperatureConverter;

import java.util.Map;

public class TemperatureEndPoint implements Handler {
    private final String node;
    private final TemperatureConverter converter;
    private final Gson gson = new Gson();

    public TemperatureEndPoint(String node, TemperatureConverter converter) {
        this.node = node;
        this.converter = converter;
    }

    @Override
    public void handle(Context context) {
        context.header("X-Node", node);
        String celsius = context.queryParam("celsius");
        try {
            if (celsius == null) throw new InvalidTemperatureException("falta el parámetro celsius");
            send(context, 200, converter.convert(Double.parseDouble(celsius)));
        } catch (NumberFormatException e) {
            send(context, 400, Map.of("error", "el parámetro celsius debe ser un número"));
        } catch (InvalidTemperatureException e) {
            send(context, 400, Map.of("error", e.getMessage()));
        }
    }

    private void send(Context context, int status, Object body) {
        context.status(status).contentType("application/json; charset=utf-8").result(gson.toJson(body));
    }
}