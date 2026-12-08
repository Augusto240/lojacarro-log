package ifrn.edu.br;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class PaginaDeLogs {

    public static HttpServer iniciar(RegistroOperacao registro, int porta) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress(porta), 0);

        servidor.createContext("/logs", troca -> {
            byte[] resposta = registro.ultimasEmJson(50).getBytes(StandardCharsets.UTF_8);
            troca.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            troca.sendResponseHeaders(200, resposta.length);
            try (OutputStream saida = troca.getResponseBody()) {
                saida.write(resposta);
            }
        });

        servidor.start();
        System.out.println("Modulo de log na porta " + servidor.getAddress().getPort() + " (GET /logs)");
        return servidor;
    }
}
