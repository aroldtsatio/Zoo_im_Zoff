package client;

public class ClientConfig {
    public final String hostname;
    public final int port = 1234;

    public ClientConfig(String[] args) {
        if (args.length > 0 && (args[0].equals("-l") || args[0].equals("--localhost"))) {
            this.hostname = "localhost";
        } else {
            this.hostname = "scilab-0047.informatik.uni-kl.de";
        }
    }
}
