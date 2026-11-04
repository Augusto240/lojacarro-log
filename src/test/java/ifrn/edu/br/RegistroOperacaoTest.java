package ifrn.edu.br;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistroOperacaoTest {

    private static final String VENDA = """
            {"modulo":"VENDAS","operacao":"VENDA_CRIADA","dataHora":"2026-11-04T14:05:30","usuarioId":2,
             "usuarioNome":"Maria Oliveira","registroId":5,"descricao":"venda #5 do carro #1 para Ana por R$ 90000.00",
             "requestId":"web-abc123"}
            """;

    @TempDir
    Path pasta;

    @Test
    void operacaoDeQualquerModuloViraUmaLinhaLegivel() {
        RegistroOperacao registro = new RegistroOperacao(pasta.resolve("operacoes.log"));

        String linha = registro.montarLinha(VENDA);

        assertEquals("04/11/2026 14:05:30 | VENDAS | VENDA_CRIADA | Maria Oliveira (#2) | "
                + "venda #5 do carro #1 para Ana por R$ 90000.00 | req=web-abc123", linha);
    }

    @Test
    void mensagemQueNaoEhOperacaoTambemEhSalva() {
        RegistroOperacao registro = new RegistroOperacao(pasta.resolve("operacoes.log"));

        assertTrue(registro.montarLinha("augusto_erick").endsWith(" | MENSAGEM | augusto_erick"));
        assertTrue(registro.montarLinha("{\"qualquer\":1}").endsWith(" | MENSAGEM | {\"qualquer\":1}"));
    }

    @Test
    void reconhecePedidoDeLogsDoAdm() {
        RegistroOperacao registro = new RegistroOperacao(pasta.resolve("operacoes.log"));

        assertEquals(20, registro.quantidadePedida("{\"tipo\":\"CONSULTA_LOGS\",\"quantidade\":20}"));
        assertEquals(50, registro.quantidadePedida("{\"tipo\":\"CONSULTA_LOGS\"}"));
        assertNull(registro.quantidadePedida(VENDA));
        assertNull(registro.quantidadePedida("augusto_erick"));
    }

    @Test
    void devolveSoAsUltimasLinhasEmJson() {
        RegistroOperacao registro = new RegistroOperacao(pasta.resolve("operacoes.log"));
        registro.salvar(VENDA);
        registro.salvar(VENDA.replace("VENDA_CRIADA", "VENDA_ATUALIZADA"));
        registro.salvar(VENDA.replace("VENDA_CRIADA", "VENDA_EXCLUIDA"));

        String json = registro.ultimasEmJson(2);

        assertTrue(json.startsWith("[") && json.contains("VENDA_ATUALIZADA") && json.contains("VENDA_EXCLUIDA"));
        assertTrue(!json.contains("VENDA_CRIADA"));
    }

    @Test
    void semArquivoAindaDevolveListaVazia() {
        assertEquals("[]", new RegistroOperacao(pasta.resolve("nada.log")).ultimasEmJson(10));
    }

    @Test
    void cadaMensagemViraUmaLinhaNoArquivo() throws IOException {
        Path arquivo = pasta.resolve("operacoes.log");
        RegistroOperacao registro = new RegistroOperacao(arquivo);

        registro.salvar(VENDA);
        registro.salvar("augusto_erick");

        List<String> linhas = Files.readAllLines(arquivo);
        assertEquals(2, linhas.size());
    }

    @Test
    void pastaQueNaoExisteDaErro() {
        RegistroOperacao registro = new RegistroOperacao(pasta.resolve("nao/existe/operacoes.log"));

        assertThrows(RuntimeException.class, () -> registro.salvar("augusto_erick"));
    }
}
