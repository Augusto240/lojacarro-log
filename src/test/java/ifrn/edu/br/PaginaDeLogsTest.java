package ifrn.edu.br;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PaginaDeLogsTest {

    @TempDir
    Path pasta;

    @Test
    void mostraAsOperacoesSalvasNaPortaDoModulo() throws Exception {
        RegistroOperacao registro = new RegistroOperacao(pasta.resolve("operacoes.log"));
        registro.salvar("augusto");
        HttpServer servidor = PaginaDeLogs.iniciar(registro, 0);

        try {
            int porta = servidor.getAddress().getPort();
            HttpResponse<String> resposta = HttpClient.newHttpClient().send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + porta + "/logs")).build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(200, resposta.statusCode());
            assertTrue(resposta.body().contains("MENSAGEM | augusto"));
        } finally {
            servidor.stop(0);
        }
    }
}
