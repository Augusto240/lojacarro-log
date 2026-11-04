package ifrn.edu.br;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RegistroOperacao {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final ObjectMapper JSON = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private final Path arquivo;

    public RegistroOperacao(Path arquivo) {
        this.arquivo = arquivo;
    }

    public synchronized String salvar(String mensagem) {
        String linha = montarLinha(mensagem);
        try {
            Files.writeString(arquivo, linha + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Nao consegui salvar no arquivo " + arquivo, e);
        }
        return linha;
    }

    public Integer quantidadePedida(String mensagem) {
        try {
            JsonNode no = JSON.readTree(mensagem);
            if (no != null && "CONSULTA_LOGS".equals(no.path("tipo").asText())) {
                return Math.max(1, no.path("quantidade").asInt(50));
            }
        } catch (JsonProcessingException e) {
            return null;
        }
        return null;
    }

    public synchronized String ultimasEmJson(int quantidade) {
        try {
            List<String> linhas = Files.exists(arquivo) ? Files.readAllLines(arquivo, StandardCharsets.UTF_8) : List.of();
            List<String> ultimas = linhas.subList(Math.max(0, linhas.size() - quantidade), linhas.size());
            return JSON.writeValueAsString(ultimas);
        } catch (IOException e) {
            throw new UncheckedIOException("Nao consegui ler o arquivo " + arquivo, e);
        }
    }

    String montarLinha(String mensagem) {
        LogOperacaoDTO operacao;
        try {
            operacao = JSON.readValue(mensagem, LogOperacaoDTO.class);
        } catch (JsonProcessingException e) {
            return LocalDateTime.now().format(FORMATO) + " | MENSAGEM | " + mensagem;
        }
        if (operacao.operacao() == null) {
            return LocalDateTime.now().format(FORMATO) + " | MENSAGEM | " + mensagem;
        }

        LocalDateTime quando = operacao.dataHora() == null ? LocalDateTime.now() : operacao.dataHora();
        String usuario = operacao.usuarioNome() + " (#" + operacao.usuarioId() + ")";

        return quando.format(FORMATO) + " | " + operacao.modulo() + " | " + operacao.operacao() + " | " + usuario
                + " | " + operacao.descricao() + " | req=" + operacao.requestId();
    }
}
