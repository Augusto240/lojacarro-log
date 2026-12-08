package ifrn.edu.br;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Configuracao {

    private static final Properties ARQUIVO = carregar();

    public static String ler(String nome, String padrao) {
        String doAmbiente = System.getenv(nome);
        if (doAmbiente != null && !doAmbiente.isBlank()) {
            return doAmbiente;
        }
        return ARQUIVO.getProperty(nome, padrao);
    }

    private static Properties carregar() {
        Properties propriedades = new Properties();
        try (InputStream entrada = Configuracao.class.getResourceAsStream("/entrega.properties")) {
            if (entrada != null) {
                propriedades.load(entrada);
            }
        } catch (IOException e) {
            System.out.println("Nao consegui ler o entrega.properties: " + e.getMessage());
        }
        return propriedades;
    }
}
