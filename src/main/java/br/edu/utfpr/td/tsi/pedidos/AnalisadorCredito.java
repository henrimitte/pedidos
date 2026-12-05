package br.edu.utfpr.td.tsi.pedidos;

import br.edu.utfpr.td.tsi.pedidos.model.Pedido;
import br.edu.utfpr.td.tsi.pedidos.sqs.ClienteSqs;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.exception.SdkServiceException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.List;

public class AnalisadorCredito {
    private static final Logger logger = LoggerFactory.getLogger(AnalisadorCredito.class);
    private static final Gson gson = new Gson();

    private static final String nomeFilaPedidosNovos = "pedidos-novos";
    private static final String nomeFilaPedidosAprovados = "pedidos-aprovados";
    private static final SqsClient sqsClient = ClienteSqs.getSqsClient();

    public static void main(String[] args) {
        logger.info("Iniciando Analisador de Crédito");

        while (true) {
            try {
                ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                        .queueUrl(nomeFilaPedidosNovos)
                        .waitTimeSeconds(20)
                        .build();

                ReceiveMessageResponse response = sqsClient.receiveMessage(request);
                List<Message> messages = response.messages();

                if (messages.isEmpty()) {
                    logger.info("Não existem mensagens na fila \"{}\"", nomeFilaPedidosNovos);
                } else {
                    for (Message msg : messages) {
                        Pedido pedido = gson.fromJson(msg.body(), Pedido.class);
                        pedido.setStatusPedido("APROVADO");

                        SendMessageRequest sendMessageRequest = SendMessageRequest.builder()
                                .queueUrl(nomeFilaPedidosAprovados)
                                .messageBody(gson.toJson(pedido))
                                .build();

                        SendMessageResponse sendMessageResponse = sqsClient.sendMessage(sendMessageRequest);

                        if (sendMessageResponse.messageId() != null) {
                            logger.info("Pedido aprovado enviado com sucesso. Message ID: {}", sendMessageResponse.messageId());
                            deleteMessage(msg);
                        }
                    }
                }
            } catch (SdkClientException e) {
                logger.error("Erro no cliente. Motivo: {}", e.getMessage());
            } catch (SdkServiceException e) {
                logger.error("Erro no servidor. Motivo: {}", e.getMessage());
            }
        }
    }

    private static void deleteMessage(Message message) {
        String receiptHandle = message.receiptHandle();
        DeleteMessageRequest request = DeleteMessageRequest.builder()
                .queueUrl(nomeFilaPedidosNovos)
                .receiptHandle(receiptHandle)
                .build();
        try {
            sqsClient.deleteMessage(request);
            logger.info("Mensagem apagada com sucesso da fila " + nomeFilaPedidosNovos);
        } catch (SqsException e) {
            logger.error("Nao foi possivel deletar a mensagem da fila. Motivo: {}", e.awsErrorDetails().errorMessage());
        }
    }
}
