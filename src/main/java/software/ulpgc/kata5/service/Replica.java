package software.ulpgc.kata5.service;

public record Replica(String id, String version, int port) {
    public Replica {
        if (!version.equals("v1") && !version.equals("v2")) throw new IllegalArgumentException("la versión debe ser v1 o v2");
    }

    public static Replica from(String[] args) {
        if (args.length != 3) throw new IllegalArgumentException("uso: java -jar target/kata5.jar <id> <v1|v2> <puerto>");
        return new Replica(args[0], args[1], Integer.parseInt(args[2]));
    }

    public String serviceName() {
        return "temperature-" + version;
    }

    public boolean includesKelvin() {
        return version.equals("v2");
    }
}