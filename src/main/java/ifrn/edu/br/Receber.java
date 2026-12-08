package ifrn.edu.br;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class Receber {

    static RegistroOperacao registro = new RegistroOperacao(
            Path.of(Configuracao.ler("ARQUIVO_OPERACOES", "operacoes.log")));

    public static void main(String[] args) {
        if (Enviar.SENHA.isBlank()) {
            System.out.println("Defina a variavel RABBITMQ_SENHA com a senha do RabbitMQ antes de rodar");
        }
        try {
            PaginaDeLogs.iniciar(registro, Integer.parseInt(Configuracao.ler("PORTA", "8081")));
            lerMensagem();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void lerMensagem() throws IOException {
        ConnectionFactory factory;
        Connection connection;
        Channel channel;

        String QUEUE_NAME1 = "augusto";
        String EXCHANGE_NAME1 = "augusto";
        try {
            factory = new ConnectionFactory();
            factory.setUri("amqp://" + Enviar.HOST + ":5672");
            factory.setUsername(Enviar.USUARIO);
            factory.setPassword(Enviar.SENHA);

            connection = factory.newConnection();
            channel = connection.createChannel();

            channel.exchangeDeclare(EXCHANGE_NAME1, "fanout", true, false, null);

            channel.queueDeclare(QUEUE_NAME1, true, false, false, null);

            channel.queueBind(QUEUE_NAME1, EXCHANGE_NAME1, "");

            DeliverCallback deliverCallbackQuestion = (consumerTag, delivery) -> {
                String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
                System.out.println("MENSAGEM RECEBIDA = '" + message + "'");

                String respostaPara = delivery.getProperties().getReplyTo();
                Integer quantidade = registro.quantidadePedida(message);
                if (respostaPara != null && quantidade != null) {
                    AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
                            .correlationId(delivery.getProperties().getCorrelationId())
                            .contentType("application/json")
                            .build();
                    channel.basicPublish("", respostaPara, props,
                            registro.ultimasEmJson(quantidade).getBytes(StandardCharsets.UTF_8));
                    System.out.println("RESPONDIDO = ultimas " + quantidade + " operacoes enviadas para o ADM");
                    return;
                }

                String linha = registro.salvar(message);
                System.out.println("SALVO = " + linha);
            };

            channel.basicConsume(QUEUE_NAME1, true, deliverCallbackQuestion, consumerTag -> {
            });

            System.out.println("Esperando mensagens na fila " + QUEUE_NAME1 + " em " + Enviar.HOST);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
