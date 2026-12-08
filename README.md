# lojacarro-log

Modulo de log da LojaCarro. Ele fica escutando a fila `augusto` no RabbitMQ e salva num arquivo cada operacao
feita em qualquer modulo (carros, vendas, test drive, contabilidade, ADM e usuarios).

Autor: Jose Augusto

Fiz em cima do `Enviar.java` e do `Receber.java` que o professor passou.

## Mensagens

Os modulos mandam um `LogOperacaoDTO` em JSON, por exemplo:

```json
{
  "modulo": "TEST_DRIVE",
  "operacao": "TEST_DRIVE_CRIADO",
  "dataHora": "2026-11-04T14:08:41",
  "usuarioId": 2,
  "usuarioNome": "Maria Oliveira",
  "registroId": 1,
  "descricao": "test drive #1 do carro #1 com Bruno Lima em 2026-11-10T15:30",
  "requestId": "3a1ab01a"
}
```

O `RegistroOperacao` transforma o JSON de volta no DTO e escreve uma linha no `operacoes.log`:

```
04/11/2026 14:08:41 | TEST_DRIVE | TEST_DRIVE_CRIADO | Maria Oliveira (#2) | test drive #1 do carro #1 com Bruno Lima em 2026-11-10T15:30 | req=3a1ab01a
```

## O ADM vai e volta

O ADM e o unico que espera resposta. Ele manda `{"tipo":"CONSULTA_LOGS","quantidade":50}` com o `replyTo` preenchido,
e o `Receber` responde nessa fila com as ultimas linhas do `operacoes.log` em JSON. Igual a ideia do `Receber`
original, que devolvia `"true"` para a fila que vinha na mensagem.

## Rodando

```
./mvnw clean package
java -jar target/lojacarro-log.jar
```

Por padrao conecta no RabbitMQ do professor (localhost, usuario `aluno`). A senha nao fica no codigo, entao
precisa passar ela na variavel `RABBITMQ_SENHA`:

```
RABBITMQ_SENHA=senha_do_professor java -jar target/lojacarro-log.jar
```

Para usar outro RabbitMQ e so trocar `RABBITMQ_HOST` (e o usuario com `RABBITMQ_USUARIO`). O arquivo `operacoes.log` e
criado na pasta onde o programa rodou (ou onde a variavel `ARQUIVO_OPERACOES` mandar).

Para mandar uma mensagem de teste para a fila:

```
RABBITMQ_SENHA=senha_do_professor java -cp target/lojacarro-log.jar ifrn.edu.br.Enviar
```

## Porta

O modulo roda na porta **8081** (muda com a variavel `PORTA`). Em `http://localhost:8081/logs` ele mostra as ultimas
50 operacoes salvas, em JSON.

As configuracoes vem das variaveis de ambiente (`RABBITMQ_HOST`, `RABBITMQ_USUARIO`, `RABBITMQ_SENHA`, `PORTA`). Na
entrega elas ficam no `src/main/resources/entrega.properties`, que esta no `.gitignore` e so entra no `.jar`.

